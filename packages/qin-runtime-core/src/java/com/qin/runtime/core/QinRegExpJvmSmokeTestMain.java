package com.qin.runtime.core;

import com.qin.lang.runtime.JavaEsmRegExp;
import com.qin.lang.sema.esm.QinEsmSemanticException;
import com.slime.generator.SlimeGenerator;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class QinRegExpJvmSmokeTestMain {
    private QinRegExpJvmSmokeTestMain() {}

    public static void main(String[] args) throws Exception {
        checkEscapes();
        Path root = Files.createTempDirectory("qin-regexp-jvm-");
        Path entry = Files.writeString(root.resolve("main.qin"), """
                const input = 'a.b';
                const literal = new RegExp('^' + RegExp.escape(input) + '$');
                const global = /a/g;
                const first = global.test('aa') && global.lastIndex === 1;
                const second = global.exec('aa')[0] === 'a' && global.lastIndex === 2;
                const reset = global.exec('aa') === null && global.lastIndex === 0;
                const sticky = /a/y;
                sticky.lastIndex = 1;
                const stickyMatch = sticky.test('ba') && sticky.lastIndex === 2;
                const stickyMiss = !sticky.test('ba') && sticky.lastIndex === 0;
                const anchored = /^a/y;
                anchored.lastIndex = 1;
                const lookbehind = /(?<=b)a/y;
                lookbehind.lastIndex = 1;
                const replaced = 'abc'.replace(/(b)/, '<$1>');
                const named = /(?<word>a)(?<tail>b)?/.exec('za');
                const namedMatch = 'za'.match(/(?<word>a)/);
                const plainMatch = /a/.exec('za');
                const globalMatch = 'za'.match(/(?<word>a)/g);
                const stickyReplace = /a/y;
                stickyReplace.lastIndex = 1;
                const stickyHit = 'ba'.replace(stickyReplace, 'x') === 'bx' && stickyReplace.lastIndex === 2;
                const stickyMissReplace = 'ba'.replace(stickyReplace, 'x') === 'ba' && stickyReplace.lastIndex === 0;
                const globalSticky = /a/gy;
                globalSticky.lastIndex = 3;
                const stickyGlobalReplace = 'aaba'.replace(globalSticky, 'x') === 'xxba' && globalSticky.lastIndex === 0;
                const stickySearch = /a/y;
                stickySearch.lastIndex = 1;
                const searchResult = 'ba'.search(stickySearch) === -1 && 'ab'.search(stickySearch) === 0
                    && stickySearch.lastIndex === 1;
                const splitCapture = 'ab'.split(/a(x)?/);
                const namedReplace = 'za'.replace(/(?<word>a)(?<tail>b)?/, '<$<word>:$<tail>:$<unknown>>');
                const callbackReplace = 'za'.replace(/(?<word>a)(?<tail>b)?/,
                    (whole, word, tail, offset, text, groups) =>
                        whole === word && tail === null && offset === 1 && text === 'za' &&
                            groups.word === 'a' && groups.tail === null ? 'ok' : 'bad');
                const plainCallback = 'za'.replace(/(a)/,
                    (whole, word, offset, text) => whole === word && offset === 1 && text === 'za' ? 'ok' : 'bad');
                function localNamedMatch() {
                    const local = /(?<value>a)/.exec('ba');
                    return local.groups.value === 'a' && local.index === 1 && local.input === 'ba';
                }
                function invalidEscape() {
                    try { RegExp.escape(null); return false; }
                    catch (error) { return error.message.includes('RegExp.escape'); }
                }
                function dynamicFlags(flags) {
                    try { new RegExp('a', flags); return false; }
                    catch (error) { return error.message.includes("flag 'd'"); }
                }
                export const result = [
                    RegExp.escape(input) === String.fromCharCode(92) + 'x61' + String.fromCharCode(92) + '.b',
                    literal.test('a.b'), !literal.test('axb'),
                    RegExp.escape('') === '', invalidEscape(),
                    first, second, reset, stickyMatch, stickyMiss,
                    !anchored.test('ba') && anchored.lastIndex === 0,
                    lookbehind.test('ba') && lookbehind.lastIndex === 2,
                    /(?i:a)b/.test('Ab') && !/(?i:a)b/.test('AB'),
                    /^b/m.test('a\\nb'), /a.b/s.test('a\\nb'),
                    /a(b)?/.exec('a')[1] === null,
                    'x'.match(/a/) === null, 'aab'.match(/(a)/g).length === 2,
                    'aab'.match(/(a)/g)[1] === 'a',
                    'aa'.match(/a/gy).length === 2, 'ab'.match(/(?:)/gy).length === 3,
                    replaced === 'a<b>c', 'aba'.replace(/a/g, 'x') === 'xbx',
                    named.length === 3 && named[0] === 'a' && named[1] === 'a' && named[2] === null,
                    named.index === 1 && named.input === 'za',
                    named.groups.word === 'a' && named.groups.tail === null,
                    namedMatch[0] === 'a' && namedMatch.groups.word === 'a' && namedMatch.index === 1,
                    plainMatch.groups === null && plainMatch.index === 1 && plainMatch.input === 'za',
                    globalMatch[0] === 'a' && globalMatch.groups === null && globalMatch.index === null,
                    namedReplace === 'z<a::>', 'a'.replace(/(a)/, '$<word>') === '$<word>',
                    callbackReplace === 'zok', plainCallback === 'zok', localNamedMatch(), dynamicFlags('d'),
                    stickyHit, stickyMissReplace, stickyGlobalReplace, searchResult,
                    'ab'.replace(/(?:)/g, 'x') === 'xaxbx',
                    '😀'.match(/(?:)/gu).length === 2, '😀'.match(/(?:)/g).length === 3,
                    '😀'.replace(/(?:)/gu, 'x') === 'x😀x',
                    /\\p{ASCII}/u.test('a') && !/\\p{ASCII}/u.test('张'),
                    'ab'.replace(/b/, String.fromCharCode(36, 96) + '+') === 'aa+',
                    'ab'.replace(/a/, String.fromCharCode(36, 39) + '+') === 'b+b',
                    ''.split(/(?:)/).length === 0, ''.split(/a/).length === 1,
                    'abc'.split(/(?:)/).join(',') === 'a,b,c',
                    'abc'.split(/$/).join(',') === 'abc',
                    'a,b,c'.split(/,/, 2).join(':') === 'a:b',
                    splitCapture.length === 3 && splitCapture[0] === '' && splitCapture[1] === null && splitCapture[2] === 'b',
                    new RegExp(RegExp.escape('\\u000b')).test('\\u000b'),
                    !new RegExp(RegExp.escape('\\u000b')).test('\\n')
                ];
                """);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinRegExp", root.resolve("classes"), root.resolve("app.js"), false);
        QinBuildResult build = new QinBuildCoordinator().build(request);
        require(Files.isRegularFile(build.classFile()), "Expected class output");
        try (URLClassLoader loader = new URLClassLoader(new URL[] {request.classOutputDir().toUri().toURL()},
                QinRegExpJvmSmokeTestMain.class.getClassLoader())) {
            Object result = Class.forName(request.className(), true, loader).getMethod("run").invoke(null);
            require(result instanceof List<?> && ((List<?>) result).size() == 54, "Unexpected result " + result);
            List<?> assertions = (List<?>) result;
            for (int index = 0; index < assertions.size(); index++) {
                require(Boolean.TRUE.equals(assertions.get(index)), "RegExp case " + (index + 1) + " failed: " + assertions);
            }
        }
        rejectLiteral(root, "/(?<word>a)|(?<word>b)/", "already defined");
        rejectLiteral(root, "/a/d", "flag 'd'");
        rejectLiteral(root, "/[a]/v", "flag 'v'");
        rejectLiteral(root, "/a/gg", "Duplicate RegExp flag");
        rejectLiteral(root, "/(/", "Unclosed group");
        rejectSource(root, "export default /a/d;\n", 1, 16, "flag 'd'");
        rejectSource(root, "export const result = new RegExp('a', 'd');\n", 1, 23,
                "QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR", "flag 'd'");
        rejectSource(root, "export function value() {\n    return new RegExp('(');\n}\n", 2, 12,
                "QIN_JS_UNSUPPORTED_REGEXP_CONSTRUCTOR", "Unclosed group");
        require(QinViteCompiler.compileQinModule(root, entry, "export const matcher = new RegExp('a', 'd');",
                SlimeGenerator.OutputLanguage.JAVASCRIPT).code().code().contains("new RegExp("),
                "The browser target must retain its RegExp constructor");
        require(QinViteCompiler.compileQinModule(root, entry, "export const matcher = /a/d;",
                SlimeGenerator.OutputLanguage.JAVASCRIPT).code().code().contains("/a/d"),
                "The browser target must retain its RegExp flag");
        System.out.println("QinRegExpJvmSmokeTestMain passed 54 execution, 9 escape, and 8 compile rejection checks.");
    }

    private static void rejectLiteral(Path root, String literal, String messagePart) throws Exception {
        rejectSource(root, "export function value() {\n    return " + literal + ";\n}\n", 2, 12, messagePart);
    }

    private static void rejectSource(Path root, String source, int line, int column, String messagePart)
            throws Exception {
        rejectSource(root, source, line, column, "QIN_JS_UNSUPPORTED_REGEXP_LITERAL", messagePart);
    }

    private static void rejectSource(Path root, String source, int line, int column, String code, String messagePart)
            throws Exception {
        Path entry = Files.writeString(root.resolve("rejected.qin"), source);
        QinBuildRequest request = new QinBuildRequest(root, entry, QinBuildTarget.JVM,
                "probe.QinInvalidRegExp", root.resolve("rejected-classes"), root.resolve("bad.js"), false);
        try {
            new QinBuildCoordinator().build(request);
        } catch (QinEsmSemanticException error) {
            require(error.diagnostics().stream().anyMatch(diagnostic ->
                            diagnostic.code().equals(code)
                                    && diagnostic.line() == line && diagnostic.column() == column
                                    && diagnostic.message().contains(messagePart)),
                    "Unexpected diagnostic for " + source + ": " + error.getMessage());
            return;
        }
        throw new IllegalStateException("Expected rejection for " + source);
    }

    private static void checkEscapes() {
        require(JavaEsmRegExp.escape("abc").equals("\\x61bc"), "Leading letter");
        require(JavaEsmRegExp.escape("0x").equals("\\x30x"), "Leading digit");
        require(JavaEsmRegExp.escape("^a/[b]\\").equals("\\^a\\/\\[b\\]\\\\"), "Regex metacharacters");
        require(JavaEsmRegExp.escape("- ;" + (char) 96).equals("\\x2d\\x20\\x3b\\x60"), "Punctuation and space");
        require(JavaEsmRegExp.escape("\t\n\r\f" + (char) 11).equals("\\t\\n\\r\\f\\v"), "Control whitespace");
        require(JavaEsmRegExp.escape("\u00a0\u2028\u2029\ufeff").equals("\\u00a0\\u2028\\u2029\\ufeff"),
                "Unicode whitespace");
        require(JavaEsmRegExp.escape(String.valueOf((char) 0xd800)).equals("\\ud800"), "Lone surrogate");
        require(JavaEsmRegExp.escape("😀").equals("😀"), "Supplementary character");
        try {
            JavaEsmRegExp.escape(null);
        } catch (IllegalArgumentException failure) {
            require(failure.getMessage().contains("requires a string"), "Non-string diagnostic");
            return;
        }
        throw new IllegalStateException("Expected non-string RegExp.escape input to fail");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
