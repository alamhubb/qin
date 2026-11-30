package com.qin.runtime.core;

import com.slime.generator.SlimeGenerator.OutputLanguage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

/** Checks the frontend compiler before bundling and executes its lowered JS with a controlled transport. */
public final class QinFrontendSuspensionSmokeTestMain {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("qin-frontend-suspension-");
        try {
            verify(root);
        } finally {
            try (var paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }

    private static void verify(Path root) throws Exception {
        Path backend = Files.createDirectories(root.resolve("main")).resolve("Api.qin");
        Path frontend = Files.createDirectories(root.resolve("app"));
        Path wrapper = frontend.resolve("wrapper.qin");
        Path barrel = frontend.resolve("barrel.qin");
        Path entry = frontend.resolve("entry.qin");
        Files.writeString(backend, """
                import { RestController as Rest, GetMapping as Read, RequestMapping } from 'java:org.springframework.web.bind.annotation';
                @Rest @RequestMapping('/api')
                export class Api {
                    @Read('/read')
                    read(n: number): number { return n; }
                    helper(): number { return 99; }
                }
                """);
        String wrapperSource = """
                import * as backend from '../main/Api.qin';
                const request = backend.Api.read;
                export function value(n: number): number { return request(n).value; }
                """;
        Files.writeString(wrapper, wrapperSource);
        Files.writeString(barrel, "export { value as read } from './wrapper.qin';");
        String entrySource = """
                import { read as remote } from './barrel.qin';
                import { Api as Controller } from '../main/Api.qin';
                function local(Controller) { return Controller.read(8); }
                const shadow = local({ read: x => x + 1 });
                function checkHoisting() {
                    let result = remote();
                    if (false) { var remote = () => 0; }
                    return result;
                }
                const explicit = async () => await Controller.read(6);
                const promise = explicit();
                if (!(promise instanceof Promise)) throw Error('explicit async boundary lost');
                await promise;
                const steps = [];
                function run() {
                    try {
                        const one = remote(1);
                        steps.push(one);
                        const two = remote(2);
                        steps.push(two + one);
                        remote(3);
                    } catch (error) {
                        steps.push(error.message);
                    } finally {
                        steps.push('done');
                    }
                }
                run();
                if (shadow !== 9 || steps.join(',') !== '1,3,rejected,done') throw Error(steps.join(','));
                if (globalThis.requests.join(',') !== '6,1,2,3') throw Error('request order');
                """;
        Files.writeString(entry, entrySource);
        var typescript = QinViteCompiler.compileQinModule(root, wrapper, wrapperSource, OutputLanguage.TYPESCRIPT);
        require(typescript.code().code().contains("async function value(n: number): Promise<number>"), typescript.code().code());
        require(typescript.code().code().contains("(await request(n)).value"), typescript.code().code());
        String entryJs = emit(root, entry, entrySource);
        require(entryJs.contains("async function run()"), entryJs);
        require(entryJs.contains("await run()"), entryJs);
        require(entryJs.contains("function local(Controller)"), entryJs);
        require(entryJs.contains("let result = remote();"), entryJs);
        require(entryJs.contains("await Controller.read(6)") && !entryJs.contains("await (await Controller.read(6))"), entryJs);
        String helperJs = emit(root, entry, "import { Api } from '../main/Api.qin'; export const helper = () => typeof Api.helper;");
        require(!helperJs.contains("await"), helperJs);
        try {
            emit(root, entry, "import { Api } from '../main/Api.qin'; Api.helper();");
            throw new AssertionError("Unannotated controller method was accepted as an HTTP call");
        } catch (IllegalArgumentException expected) {
            require(expected.getMessage().contains("No statically mapped browser endpoint for Api.helper"), expected.getMessage());
        }
        try {
            emit(root, entry, "import { Api } from '../main/Api.qin'; [1, 2].sort((a, b) => Api.read(a));");
            throw new AssertionError("Suspending sort comparator was accepted");
        } catch (IllegalArgumentException expected) {
            require(expected.getMessage().contains("synchronous sort callback"), expected.getMessage());
        }
        try {
            emit(root, entry, """
                    import { computed as derive } from 'vue';
                    import { Api } from '../main/Api.qin';
                    const read = () => Api.read(1);
                    derive(read);
                    """);
            throw new AssertionError("Suspending Vue computed getter was accepted");
        } catch (IllegalArgumentException expected) {
            require(expected.getMessage().contains("synchronous computed callback"), expected.getMessage());
        }
        String hostInterop = emit(root, entry, """
                import { Api } from '../main/Api.qin';
                const taskSink = { map(fn) { return Promise.resolve().then(fn); } };
                taskSink.map(() => Api.read(1));
                """);
        require(hostInterop.contains("=> (await Api.read(1))"), hostInterop);

        Files.writeString(backend.resolveSibling("Api.mjs"), """
                globalThis.requests = [];
                let pending = false;
                export const Api = { async read(n) {
                    if (pending) throw Error('requests overlapped');
                    pending = true;
                    await new Promise(resolve => setTimeout(resolve, 5));
                    pending = false;
                    globalThis.requests.push(n);
                    if (n === 3) throw Error('rejected');
                    return { value: n };
                } };
                """);
        Files.writeString(frontend.resolve("wrapper.mjs"), emit(root, wrapper, wrapperSource).replace(".qin", ".mjs"));
        Files.writeString(frontend.resolve("barrel.mjs"), emit(root, barrel, Files.readString(barrel)).replace(".qin", ".mjs"));
        Path executable = frontend.resolve("entry.mjs");
        Files.writeString(executable, entryJs.replace(".qin", ".mjs"));
        int result = new ProcessBuilder(System.getenv().getOrDefault("QIN_NODE", "node"), executable.toString())
                .inheritIO().start().waitFor();
        require(result == 0, "Lowered JavaScript failed with exit code " + result);
        System.out.println("Qin frontend suspension smoke passed");
    }

    private static String emit(Path root, Path file, String source) throws Exception {
        return QinViteCompiler.compileQinModule(root, file, source, OutputLanguage.JAVASCRIPT).code().code();
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
