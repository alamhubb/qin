import http from 'node:http';
import { Duplex } from 'node:stream';
import { createInterface } from 'node:readline';
import { registerHooks } from 'node:module';
import { pathToFileURL, fileURLToPath } from 'node:url';
import { existsSync, readFileSync, readdirSync, statSync } from 'node:fs';
import path from 'node:path';
import { format } from 'node:util';
import { createServer, build, loadConfigFromFile, createLogger } from 'vite';
import vue from '@vitejs/plugin-vue';
import WebSocket from 'ws';
import { parse as parseVue } from '@vue/compiler-sfc';
import MagicString from 'magic-string';

// stdout is the framed parent/worker protocol, including while user plugins log.
const protocolWrite = process.stdout.write.bind(process.stdout);
const send = message => protocolWrite('\n@qin-vite ' + JSON.stringify(message) + '\n');
process.stdout.write = (...args) => process.stderr.write(...args);
for (const method of ['log', 'info', 'warn', 'error', 'debug']) {
    console[method] = (...args) => process.stderr.write(format(...args) + '\n');
}
const toolRoot = fileURLToPath(new URL('.', import.meta.url));
const compiles = new Map();
const sockets = new Map();
let compileId = 0;
let vite;
let configuration;
let transport;
const httpAgent = new http.Agent({ keepAlive: false });
httpAgent.createConnection = connectInMemory;
let closing = false;
let hooksRegistered = false;
let replacement = Promise.resolve();

function compile(source, id) {
    const requestId = ++compileId;
    return new Promise((resolve, reject) => {
        compiles.set(requestId, { resolve, reject });
        send({ event: 'compile', id: requestId, source, file: id });
    });
}

// Native Node HTTP and WebSocket parsers operate on paired in-memory streams.
// The external HTTP/WebSocket listener belongs to Tomcat.
function connectInMemory() {
    let client;
    const server = new Duplex({
        read() {},
        write(chunk, encoding, done) { client.push(chunk); done(); },
        final(done) { client.push(null); done(); }
    });
    client = new Duplex({
        read() {},
        write(chunk, encoding, done) { server.push(chunk); done(); },
        final(done) { server.push(null); done(); }
    });
    for (const socket of [client, server]) {
        socket.setTimeout = () => socket;
        socket.setNoDelay = () => socket;
        socket.setKeepAlive = () => socket;
        socket.remoteAddress = '127.0.0.1';
    }
    server.on('error', () => client.destroy());
    client.on('error', () => server.destroy());
    transport.emit('connection', server);
    return client;
}

function forwardHttp(message) {
    return new Promise((resolve, reject) => {
        const request = http.request({
            hostname: 'localhost',
            port: configuration.port || 8080,
            method: message.method,
            path: message.url,
            headers: message.headers,
            agent: httpAgent
        }, response => {
            const chunks = [];
            response.on('data', chunk => chunks.push(chunk));
            response.on('error', reject);
            response.on('end', () => resolve({
                status: response.statusCode,
                headers: response.headers,
                body: Buffer.concat(chunks).toString('base64')
            }));
        });
        request.on('error', reject);
        request.end(Buffer.from(message.body || '', 'base64'));
    });
}

const SCAN_DECORATED_TARGETS = new Set(['export', 'view', 'const', 'let', 'var', 'function', 'async', 'class']);
const SCAN_IGNORED_DIRS = new Set(['node_modules', 'dist', 'build', 'target', '.git', '.qin', '.idea', '__tests__']);

function isScanIdentStart(ch) {
    return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z') || ch === '_' || ch === '$';
}
function isScanIdentPart(ch) {
    return isScanIdentStart(ch) || (ch >= '0' && ch <= '9');
}
function skipScanWsAndComments(source, index) {
    let i = index;
    while (i < source.length) {
        const ch = source[i], next = source[i + 1] || '';
        if (ch === ' ' || ch === '\t' || ch === '\r' || ch === '\n') { i++; continue; }
        if (ch === '/' && next === '/') { i += 2; while (i < source.length && source[i] !== '\n') i++; continue; }
        if (ch === '/' && next === '*') {
            i += 2;
            while (i + 1 < source.length && !(source[i] === '*' && source[i + 1] === '/')) i++;
            i = Math.min(source.length, i + 2);
            continue;
        }
        break;
    }
    return i;
}
function skipScanString(source, start) {
    const quote = source[start];
    let i = start + 1;
    while (i < source.length) {
        if (source[i] === '\\') { i += 2; continue; }
        if (source[i] === quote) return i + 1;
        i++;
    }
    return source.length;
}
function skipScanParens(source, start) {
    let depth = 0, i = start;
    while (i < source.length) {
        const ch = source[i], next = source[i + 1] || '';
        if (ch === "'" || ch === '"' || ch === '`') { i = skipScanString(source, i); continue; }
        if (ch === '/' && next === '/') { i += 2; while (i < source.length && source[i] !== '\n') i++; continue; }
        if (ch === '/' && next === '*') {
            i += 2;
            while (i + 1 < source.length && !(source[i] === '*' && source[i + 1] === '/')) i++;
            i = Math.min(source.length, i + 2);
            continue;
        }
        if (ch === '(') depth++;
        else if (ch === ')') { depth--; if (depth === 0) return i + 1; }
        i++;
    }
    return -1;
}
function hasTopLevelExportDecorator(source) {
    if (!source.includes('@')) return false;
    let depth = 0, i = 0;
    while (i < source.length) {
        i = skipScanWsAndComments(source, i);
        if (i >= source.length) break;
        const ch = source[i];
        if (ch === "'" || ch === '"' || ch === '`') { i = skipScanString(source, i); continue; }
        if (ch === '{' || ch === '(' || ch === '[') { depth++; i++; continue; }
        if (ch === '}' || ch === ')' || ch === ']') { depth = Math.max(0, depth - 1); i++; continue; }
        if (depth === 0 && ch === '@') {
            let cursor = i;
            while (cursor < source.length && source[cursor] === '@') {
                cursor = skipScanWsAndComments(source, cursor + 1);
                if (cursor < source.length && source[cursor] === '(') {
                    cursor = skipScanParens(source, cursor);
                    if (cursor < 0) return false;
                } else if (cursor < source.length && isScanIdentStart(source[cursor])) {
                    while (cursor < source.length && (isScanIdentPart(source[cursor]) || source[cursor] === '.')) cursor++;
                    cursor = skipScanWsAndComments(source, cursor);
                    if (cursor < source.length && source[cursor] === '(') {
                        cursor = skipScanParens(source, cursor);
                        if (cursor < 0) return false;
                    }
                } else break;
                cursor = skipScanWsAndComments(source, cursor);
            }
            if (cursor > i && cursor < source.length && isScanIdentStart(source[cursor])) {
                let end = cursor;
                while (end < source.length && isScanIdentPart(source[end])) end++;
                if (SCAN_DECORATED_TARGETS.has(source.slice(cursor, end))) return true;
            }
            i = Math.max(i + 1, cursor);
            continue;
        }
        i++;
    }
    return false;
}
function scanDecoratedFiles(roots, extensions, excludeFile) {
    const discovered = [];
    const seen = new Set();
    const normalizedExclude = excludeFile ? path.resolve(excludeFile).replaceAll('\\', '/') : '';
    const walk = dir => {
        if (!existsSync(dir)) return;
        let entries;
        try { entries = readdirSync(dir); } catch { return; }
        for (const name of entries) {
            if (SCAN_IGNORED_DIRS.has(name) || name.startsWith('.')) continue;
            const full = path.join(dir, name);
            let st;
            try { st = statSync(full); } catch { continue; }
            if (st.isDirectory()) { walk(full); continue; }
            if (!st.isFile() || name.endsWith('.d.ts') || name.endsWith('.spec.ts') || name.endsWith('.test.ts')) continue;
            if (!extensions.has(path.extname(name))) continue;
            const normalized = path.resolve(full).replaceAll('\\', '/');
            if (normalized === normalizedExclude || seen.has(normalized)) continue;
            try {
                if (hasTopLevelExportDecorator(readFileSync(full, 'utf8'))) {
                    seen.add(normalized);
                    discovered.push(normalized);
                }
            } catch {}
        }
    };
    for (const r of roots) walk(r);
    return discovered.sort();
}

function compilerPlugin(entry, options) {
    const compiled = new Map();
    const styleSuffix = '?qin-style.css';
    const atomSuffix = '?qin-atoms.js';
    const bootstrapId = '\0qin:entry';
    const browserRuntimeId = '\0qin:browser-runtime';
    const virtualScanId = 'virtual:pluginx-scan';
    const resolvedVirtualScanId = '\0virtual:pluginx-scan';
    const scanConfig = options.manifest?.componentScan;
    const scanEnabled = scanConfig !== false;
    const scanExts = new Set(scanConfig?.extensions || ['.ovs', '.qin', '.ts', '.tsx', '.js', '.mjs']);
    const computeScanRoots = () => {
        const roots = [path.dirname(entry)];
        for (const dir of scanConfig?.dirs || []) {
            roots.push(path.isAbsolute(dir) ? dir : path.resolve(options.projectRoot, dir));
        }
        for (const pkg of scanConfig?.packages || []) {
            const overrideRel = options.manifest?.packageOverrides?.[pkg];
            if (overrideRel) roots.push(path.resolve(options.projectRoot, overrideRel));
            else roots.push(path.isAbsolute(pkg) ? pkg : path.resolve(options.projectRoot, pkg));
        }
        return roots;
    };
    const relativeEntry = path.relative(options.staticRoot, entry).replaceAll('\\', '/');
    const entryUrl = relativeEntry.startsWith('../') ? '/@fs/' + entry.replaceAll('\\', '/') : '/' + relativeEntry;
    async function transformVue(source, id) {
        const { descriptor, errors } = parseVue(source, { filename: id });
        if (errors.length) return;
        const output = new MagicString(source);
        let changed = false;
        for (const [index, block] of [descriptor.script, descriptor.scriptSetup].entries()) {
            if (!block || block.lang !== 'cssts') continue;
            const key = id + '.script' + index + '.cssts';
            const result = await compile(block.content, key);
            compiled.set(key, result);
            output.overwrite(block.loc.start.offset, block.loc.end.offset, result.code);
            const start = source.lastIndexOf('<script', block.loc.start.offset);
            output.overwrite(start, block.loc.start.offset,
                source.slice(start, block.loc.start.offset).replace(/\blang\s*=\s*(["'])cssts\1/, 'lang="js"'));
            changed = true;
        }
        if (changed) return { code: output.toString(), map: output.generateMap({ hires: true, source: id, includeContent: true }) };
    }
    return [{
        name: 'qin:java-compiler',
        enforce: 'pre',
        transformIndexHtml: {
            order: 'pre',
            handler(html) {
                // Older Qin index pages load the generated bootstrap as a classic script.
                return html.replace(/<script\b([^>]*?)>/gi, (tag, attributes) => {
                    const bootstrap = /(?:^|\s)src\s*=\s*(?:["']\/app\.js["']|\/app\.js(?=\s|$))/i;
                    const hasType = /(?:^|\s)type\s*=/i;
                    return bootstrap.test(attributes) && !hasType.test(attributes)
                        ? `<script type="module"${attributes}>` : tag;
                });
            }
        },
        resolveId(id, importer) {
            if (id === '/app.js') return bootstrapId;
            if (id === 'qin') return browserRuntimeId;
            if (id === virtualScanId) return resolvedVirtualScanId;
            if (id.startsWith('js:')) return this.resolve(id.slice(3), importer, { skipSelf: true });
            if (id === 'virtual:cssts.css') return '\0' + importer.split('?')[0] + styleSuffix;
            if (id === 'virtual:csstsAtom') return '\0' + importer.split('?')[0] + atomSuffix;
            if (id.endsWith(styleSuffix) || id.endsWith(atomSuffix)) return '\0' + id;
        },
        load(id) {
            if (id === browserRuntimeId) return options.browserRuntime;
            if (id === resolvedVirtualScanId) {
                if (!scanEnabled) return 'export const scannedModules = [];\n';
                const files = scanDecoratedFiles(computeScanRoots(), scanExts, entry);
                const imports = files.map(f => `import ${JSON.stringify(f)};`).join('\n');
                return `${imports}${imports ? '\n' : ''}export const scannedModules = ${JSON.stringify(files)};\n`;
            }
            if (id === bootstrapId) {
                const scanPrelude = scanEnabled ? `import ${JSON.stringify(virtualScanId)};\n` : '';
                if (/\.(vue|ovs)$/.test(entry)) {
                    return `${scanPrelude}import { createApp } from 'vue';\nimport App from ${JSON.stringify(entryUrl)};\n`
                        + `createApp(App).mount(document.querySelector('[data-qin-component]') || document.querySelector('#app') || document.querySelector('#ovs-demo'));`;
                }
                return `${scanPrelude}import ${JSON.stringify(entryUrl)};`;
            }
            if (!id.startsWith('\0')) return;
            for (const suffix of [styleSuffix, atomSuffix]) {
                if (!id.endsWith(suffix)) continue;
                const file = id.slice(1, -suffix.length);
                const result = compiled.get(file);
                if (!result) throw new Error(`Qin compiler result is unavailable for ${file}`);
                return suffix === styleSuffix ? result.css : result.atoms;
            }
        },
        async transform(source, id) {
            if (id.endsWith('.vue')) return transformVue(source, id);
            if (!/\.(qin|ovs|cssts)$/.test(id)) return;
            const result = await compile(source, id);
            compiled.set(id, result);
            for (const dependency of result.qinDependencies ?? []) this.addWatchFile(dependency);
            return { code: result.code, map: result.map };
        },
        async handleHotUpdate(context) {
            if (context.file.endsWith('.vue')) {
                const result = await transformVue(await context.read(), context.file);
                if (result) context.read = async () => result.code;
                for (const key of compiled.keys()) {
                    if (!key.startsWith(context.file + '.script')) continue;
                    for (const suffix of [styleSuffix, atomSuffix]) {
                        const module = context.server.moduleGraph.getModuleById('\0' + key + suffix);
                        if (module) context.server.moduleGraph.invalidateModule(module);
                    }
                }
                return;
            }
            if (scanEnabled && scanExts.has(path.extname(context.file))) {
                const scanModule = context.server.moduleGraph.getModuleById(resolvedVirtualScanId);
                if (scanModule) context.server.moduleGraph.invalidateModule(scanModule);
            }
            if (!/\.(qin|ovs|cssts)$/.test(context.file)) return;
            // Compile errors travel through Vite's standard error overlay.
            compiled.set(context.file, await compile(await context.read(), context.file));
            for (const suffix of [styleSuffix, atomSuffix]) {
                const module = context.server.moduleGraph.getModuleById('\0' + context.file + suffix);
                if (module) context.server.moduleGraph.invalidateModule(module);
            }
        }
    }, {
        name: 'qin:style-hmr',
        enforce: 'post',
        handleHotUpdate(context) {
            const modules = new Set(context.modules);
            const graph = context.server.moduleGraph;
            for (const [key, result] of compiled) {
                if (result.qinDependencies?.includes(context.file)) {
                    for (const importer of graph.getModulesByFile(key) ?? []) {
                        // An imported Qin function can gain or lose its implicit await contract.
                        graph.invalidateModule(importer);
                        modules.add(importer);
                    }
                }
                if (key !== context.file && !key.startsWith(context.file + '.script')) continue;
                for (const suffix of [styleSuffix, atomSuffix]) {
                    const module = graph.getModuleById('\0' + key + suffix);
                    if (module) modules.add(module);
                }
            }
            return [...modules];
        }
    }];
}

async function initialize(message) {
    // Qin's application manifest stays qin.config.js. Node resolves tool plugins
    // from the installed toolchain and application packages from Qin's npm store.
    const configPath = path.join(message.projectRoot, 'qin.config.js');
    if (!hooksRegistered) registerHooks({
        load(url, context, next) {
            if (url.split('?')[0] === pathToFileURL(configPath).href) {
                return next(url, { ...context, format: 'module' });
            }
            return next(url, context);
        },
        resolve(specifier, context, next) {
            try { return next(specifier, context); }
            catch (error) {
                if (!['ERR_MODULE_NOT_FOUND', 'MODULE_NOT_FOUND'].includes(error.code)
                    || specifier.startsWith('.') || specifier.startsWith('/') || specifier.includes(':')) throw error;
                const packageRoot = path.join(message.projectRoot, '.qin/npm-host/node_modules', specifier);
                if (existsSync(packageRoot)) {
                    return next(specifier, { ...context, parentURL: pathToFileURL(path.join(message.projectRoot, '.qin/npm-host/package.json')).href });
                }
                return next(specifier, { ...context, parentURL: pathToFileURL(path.join(toolRoot, 'package.json')).href });
            }
        }
    });
    hooksRegistered = true;
    const logger = createLogger('info', { allowClearScreen: false });
    const loaded = existsSync(configPath)
        ? await loadConfigFromFile({ command: message.dev ? 'serve' : 'build', mode: message.dev ? 'development' : 'production' },
            configPath, message.projectRoot, 'info', logger, 'native')
        : null;
    const manifest = loaded?.config || {};
    const user = { ...manifest, ...manifest.vite };
    const owningPlugins = new Set(['vite-plugin-ovs', 'vite-plugin-cssts']);
    const plugins = [compilerPlugin(message.entry, { ...message, manifest }), ...(user.plugins || [])].flat(Infinity)
        .filter(plugin => !owningPlugins.has(plugin?.name));
    if (!plugins.some(plugin => plugin?.name === 'vite:vue')) plugins.push(vue());
    const aliases = Array.isArray(user.resolve?.alias) ? [...user.resolve.alias]
        : Object.entries(user.resolve?.alias || {}).map(([find, replacement]) => ({ find, replacement }));
    const hasAlias = name => aliases.some(alias => alias.find instanceof RegExp ? alias.find.test(name) : alias.find === name);
    for (const [name, relative] of Object.entries(manifest.packageOverrides || {})) {
        const directory = path.resolve(message.projectRoot, relative);
        const packageJson = JSON.parse(readFileSync(path.join(directory, 'package.json'), 'utf8'));
        aliases.unshift({ find: name, replacement: path.resolve(directory, packageJson.module || packageJson.main || 'index.js') });
    }
    if (!hasAlias('ovsjs')) aliases.push({ find: 'ovsjs', replacement: path.join(toolRoot, 'ovs-runtime.mjs') });
    for (const name of ['vue', 'cssts-ts']) {
        if (hasAlias(name)) continue;
        const packageRoot = [path.join(message.projectRoot, 'node_modules', name),
            path.join(message.projectRoot, '.qin/npm-host/node_modules', name),
            path.join(toolRoot, 'node_modules', name)].find(directory => existsSync(path.join(directory, 'package.json')));
        const descriptor = JSON.parse(readFileSync(path.join(packageRoot, 'package.json'), 'utf8'));
        aliases.push({ find: name, replacement: name === 'vue' ? path.join(packageRoot, 'dist/vue.runtime.esm-bundler.js')
            : path.resolve(packageRoot, descriptor.module || descriptor.main) });
    }
    const config = {
        ...user,
        configFile: false,
        root: message.staticRoot,
        envDir: message.projectRoot,
        publicDir: existsSync(path.join(message.projectRoot, 'public')) ? path.join(message.projectRoot, 'public') : 'public',
        customLogger: logger,
        clearScreen: false,
        plugins,
        resolve: {
            ...user.resolve, alias: aliases, dedupe: ['vue', ...(user.resolve?.dedupe || [])],
            extensions: [...(user.resolve?.extensions || ['.mjs', '.js', '.mts', '.ts', '.jsx', '.tsx', '.json']), '.qin', '.ovs', '.cssts']
        },
        cacheDir: path.join(message.projectRoot, '.qin/vite'),
        server: {
            ...user.server,
            middlewareMode: true,
            fs: { ...user.server?.fs, allow: [message.projectRoot, toolRoot, ...Object.values(manifest.packageOverrides || {}).map(value => path.resolve(message.projectRoot, value))] }
        },
        build: message.dev ? user.build : { ...user.build, outDir: message.outputRoot, emptyOutDir: true }
    };
    if (!message.dev) {
        const withinOutput = source => {
            const relative = path.relative(message.outputRoot, source);
            return !relative || (!relative.startsWith('..' + path.sep) && relative !== '..' && !path.isAbsolute(relative));
        };
        if (withinOutput(message.staticRoot) || withinOutput(message.entry)) {
            throw new Error('Vite production output must have a dedicated directory outside its input root');
        }
        await build(config);
        return { version: JSON.parse(readFileSync(path.join(toolRoot, 'node_modules/vite/package.json'), 'utf8')).version };
    }
    let nextVite;
    const nextTransport = http.createServer((request, response) => {
        nextVite.middlewares(request, response, error => {
            response.statusCode = error ? 500 : 404;
            response.end(error ? error.stack || error.message : 'Not found');
        });
    });
    nextTransport.listen = () => { throw new Error('Qin Vite plugins must use the Tomcat HTTP listener'); };
    const basePath = new URL(user.base || '/', 'http://localhost').pathname;
    config.server.ws = { ...user.server?.ws, server: nextTransport, path: path.posix.relative(basePath, '/@qin/hmr') };
    nextVite = await createServer(config);
    if (nextTransport.listening || nextVite.httpServer) throw new Error('The Vite worker must use the Tomcat listener');
    nextVite.restart = () => replaceServer({ ...message });
    transport = nextTransport;
    vite = nextVite;
    configuration = message;
    return {
        version: JSON.parse(readFileSync(path.join(toolRoot, 'node_modules/vite/package.json'), 'utf8')).version,
        token: vite.config.webSocketToken,
        hmrPath: '/@qin/hmr'
    };
}

function replaceServer(message) {
    const operation = replacement.then(async () => {
        const previous = vite;
        const previousTransport = transport;
        const previousSockets = [...sockets.values()];
        const result = await initialize({ ...configuration, ...message, action: 'init' });
        previous.ws.send({ type: 'full-reload', path: '*' });
        for (const socket of previousSockets) socket.terminate();
        await previous.close();
        previousTransport.close();
        return result;
    });
    replacement = operation.catch(() => {});
    return operation;
}

function openWebSocket(message) {
    const url = `ws://localhost:${configuration.port || 8080}/@qin/hmr?token=${encodeURIComponent(message.token)}`;
    const socket = new WebSocket(url, 'vite-hmr', { createConnection: connectInMemory });
    sockets.set(message.session, socket);
    socket.on('message', (data, binary) => send({ event: 'ws-message', session: message.session, data: binary ? data.toString('base64') : data.toString(), binary }));
    socket.on('close', (code, reason) => { sockets.delete(message.session); send({ event: 'ws-close', session: message.session, code, reason: reason.toString() }); });
    socket.on('error', error => send({ event: 'ws-error', session: message.session, error: error.message }));
    return new Promise((resolve, reject) => { socket.once('open', () => resolve({})); socket.once('error', reject); });
}

async function dispatch(message) {
    if (message.action === 'init') return initialize(message);
    if (message.action === 'http') return forwardHttp(message);
    if (message.action === 'ws-open') return openWebSocket(message);
    if (message.action === 'ws-message') {
        const socket = sockets.get(message.session);
        if (socket?.readyState === WebSocket.OPEN) socket.send(message.data);
        return {};
    }
    if (message.action === 'ws-close') { sockets.get(message.session)?.close(); return {}; }
    if (message.action === 'backend-updated') { vite.ws.send({ type: 'full-reload', path: '*' }); return {}; }
    if (message.action === 'reconfigure') {
        return replaceServer(message);
    }
    if (message.action === 'close') {
        closing = true;
        for (const socket of sockets.values()) socket.terminate();
        await vite?.close();
        httpAgent.destroy();
        transport?.close();
        return {};
    }
    throw new Error(`Unknown Vite worker action ${message.action}`);
}

const input = createInterface({ input: process.stdin });
input.on('line', async line => {
    let message;
    try {
        message = JSON.parse(line);
        if (message.action === 'compiled') {
            const pending = compiles.get(message.id);
            compiles.delete(message.id);
            if (message.error) pending?.reject(new Error(message.error));
            else pending?.resolve(message.result);
            return;
        }
        const result = await dispatch(message);
        send({ id: message.id, result });
        if (closing) { input.close(); process.exit(0); }
    } catch (error) {
        send({ id: message?.id, error: error.stack || error.message });
    }
});
input.on('close', async () => {
    for (const socket of sockets.values()) socket.terminate();
    await vite?.close();
    process.exit(0);
});
