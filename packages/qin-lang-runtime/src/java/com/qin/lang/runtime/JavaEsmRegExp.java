package com.qin.lang.runtime;

import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Phase-1 RegExp runtime backed by java.util.regex.
 */
public final class JavaEsmRegExp {
    private static final HexFormat HEX = HexFormat.of();
    private final String source;
    private final String flags;
    private final Pattern pattern;
    private int lastIndex;

    JavaEsmRegExp(Object source, Object flags) {
        this(source, flags, false);
    }

    private JavaEsmRegExp(Object source, Object flags, boolean javaPatternSource) {
        this.source = normalizeSource(source);
        this.flags = flags == null ? "" : String.valueOf(flags);
        this.pattern = compilePattern(this.source, this.flags, javaPatternSource);
    }

    static JavaEsmRegExp fromJavaPattern(Object source, Object flags) {
        return new JavaEsmRegExp(source, flags, true);
    }

    /** Checks a static source literal using the same rules as runtime construction. */
    public static void validateLiteral(String pattern, String flags) {
        compilePattern(pattern, flags, false);
    }

    public static String escape(Object input) {
        if (!(input instanceof String text)) {
            throw new IllegalArgumentException("RegExp.escape requires a string");
        }
        StringBuilder escaped = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); index++) {
            char ch = text.charAt(index);
            if (index == 0 && isAsciiLetterOrDigit(ch)) {
                // A leading hex escape cannot extend a preceding backreference or escape.
                appendHexEscape(escaped, ch);
            } else if ("^$\\.*+?()[]{}|/".indexOf(ch) >= 0) {
                escaped.append('\\').append(ch);
            } else if (",- =<>#&!%:;@~'\"".indexOf(ch) >= 0 || ch == 0x60) {
                appendHexEscape(escaped, ch);
            } else {
                switch (ch) {
                    case '\t' -> escaped.append("\\t");
                    case '\n' -> escaped.append("\\n");
                    case '\r' -> escaped.append("\\r");
                    case '\f' -> escaped.append("\\f");
                    case 0x0b -> escaped.append("\\v");
                    default -> {
                        if (Character.isHighSurrogate(ch) && index + 1 < text.length()
                                && Character.isLowSurrogate(text.charAt(index + 1))) {
                            escaped.append(ch).append(text.charAt(++index));
                        } else if (Character.isSurrogate(ch) || Character.getType(ch) == Character.SPACE_SEPARATOR
                                || ch == 0x2028 || ch == 0x2029 || ch == 0xfeff) {
                            escaped.append("\\u").append(HEX.toHexDigits(ch));
                        } else {
                            escaped.append(ch);
                        }
                    }
                }
            }
        }
        return escaped.toString();
    }

    private static boolean isAsciiLetterOrDigit(char ch) {
        return ch >= 'A' && ch <= 'Z' || ch >= 'a' && ch <= 'z' || ch >= '0' && ch <= '9';
    }

    private static void appendHexEscape(StringBuilder escaped, char ch) {
        escaped.append("\\x").append(HEX.toHexDigits((byte) ch));
    }

    Object memberGet(Object property) {
        return switch (String.valueOf(property)) {
            case "source" -> source;
            case "flags" -> flags;
            case "global" -> flags.indexOf('g') >= 0;
            case "ignoreCase" -> flags.indexOf('i') >= 0;
            case "multiline" -> flags.indexOf('m') >= 0;
            case "dotAll" -> flags.indexOf('s') >= 0;
            case "unicode" -> flags.indexOf('u') >= 0;
            case "sticky" -> flags.indexOf('y') >= 0;
            case "lastIndex" -> lastIndex;
            default -> null;
        };
    }

    Object memberSet(Object property, Object value) {
        if ("lastIndex".equals(String.valueOf(property))) {
            lastIndex = Math.max(toIndex(value), 0);
        }
        return value;
    }

    boolean supports(String methodName) {
        return switch (methodName) {
            case "test", "exec", "toString" -> true;
            default -> false;
        };
    }

    Object invoke(String methodName, Object[] args) {
        return switch (methodName) {
            case "test" -> test(args);
            case "exec" -> exec(args);
            case "toString" -> "/" + source + "/" + flags;
            default -> throw new IllegalArgumentException("Unsupported RegExp method: " + methodName);
        };
    }

    Object match(String text) {
        if (flags.indexOf('g') < 0) {
            Matcher matcher = find(text);
            return matcher == null ? null : new MatchArray(matcher, text);
        }
        lastIndex = 0;
        Matcher matcher = pattern.matcher(text);
        List<Object> result = new ArrayList<>();
        boolean sticky = flags.indexOf('y') >= 0;
        for (int start = 0; findMatch(matcher, start, text.length(), sticky);) {
            result.add(matcher.group());
            start = nextMatchStart(matcher, text);
        }
        return result.isEmpty() ? null : result;
    }

    int searchIndex(String text) {
        Matcher matcher = pattern.matcher(text);
        boolean found = flags.indexOf('y') >= 0 ? lookingAt(matcher, 0, text.length()) : matcher.find();
        return found ? matcher.start() : -1;
    }

    String replace(String text, Object replacement) {
        boolean global = flags.indexOf('g') >= 0;
        boolean sticky = flags.indexOf('y') >= 0;
        if (global) lastIndex = 0;
        int searchFrom = sticky ? lastIndex : 0;
        Matcher matcher = pattern.matcher(text);
        if (!findMatch(matcher, searchFrom, text.length(), sticky)) {
            if (sticky) lastIndex = 0;
            return text;
        }
        boolean callable = isCallable(replacement);
        String replacementText = callable || replacement == null ? "" : String.valueOf(replacement);
        Map<String, Integer> namedGroups = callable ? Map.of() : pattern.namedGroups();
        StringBuilder result = new StringBuilder(text.length());
        int copiedThrough = 0;
        do {
            if (sticky && !global) lastIndex = matcher.end();
            result.append(text, copiedThrough, matcher.start());
            result.append(callable ? callReplacement(replacement, matcher, text)
                    : expandReplacement(replacementText, matcher, namedGroups, text));
            copiedThrough = matcher.end();
            searchFrom = nextMatchStart(matcher, text);
        } while (global && findMatch(matcher, searchFrom, text.length(), sticky));
        return result.append(text, copiedThrough, text.length()).toString();
    }

    private static boolean findMatch(Matcher matcher, int start, int length, boolean sticky) {
        return start <= length && (sticky ? lookingAt(matcher, start, length) : matcher.find(start));
    }

    private int nextMatchStart(Matcher matcher, String text) {
        int end = matcher.end();
        return matcher.start() == end ? nextIndex(text, end) : end;
    }

    private int nextIndex(String text, int index) {
        return index < text.length() && flags.indexOf('u') >= 0
                ? index + Character.charCount(text.codePointAt(index)) : index + 1;
    }

    private static String expandReplacement(String replacementText, Matcher matcher,
            Map<String, Integer> namedGroups, String input) {
        StringBuilder out = new StringBuilder(replacementText.length());
        for (int i = 0; i < replacementText.length(); i++) {
            char ch = replacementText.charAt(i);
            if (ch != '$' || i + 1 >= replacementText.length()) {
                out.append(ch);
                continue;
            }
            char next = replacementText.charAt(i + 1);
            if (next == '$') {
                out.append('$');
                i++;
                continue;
            }
            if (next == '&') {
                out.append(matcher.group());
                i++;
                continue;
            }
            if (next == 0x60 || next == '\'') {
                if (next == 0x60) {
                    out.append(input, 0, matcher.start());
                } else {
                    out.append(input, matcher.end(), input.length());
                }
                i++;
                continue;
            }
            if (next == '<' && !namedGroups.isEmpty()) {
                int end = replacementText.indexOf('>', i + 2);
                if (end >= 0) {
                    Integer groupIndex = namedGroups.get(replacementText.substring(i + 2, end));
                    if (groupIndex != null) {
                        String group = matcher.group(groupIndex);
                        if (group != null) {
                            out.append(group);
                        }
                    }
                    i = end;
                    continue;
                }
            }
            if (Character.isDigit(next)) {
                int groupIndex = next - '0';
                int consumed = 1;
                if (i + 2 < replacementText.length() && Character.isDigit(replacementText.charAt(i + 2))) {
                    int twoDigitGroup = groupIndex * 10 + (replacementText.charAt(i + 2) - '0');
                    if (twoDigitGroup <= matcher.groupCount()) {
                        groupIndex = twoDigitGroup;
                        consumed = 2;
                    }
                }
                if (groupIndex > 0 && groupIndex <= matcher.groupCount()) {
                    String group = matcher.group(groupIndex);
                    if (group != null) {
                        out.append(group);
                    }
                    i += consumed;
                    continue;
                }
            }
            out.append(ch);
        }
        return out.toString();
    }

    String[] split(String text, int limit) {
        if (limit == 0) {
            return new String[0];
        }
        List<String> result = new ArrayList<>();
        Matcher matcher = pattern.matcher(text);
        if (text.isEmpty()) {
            return matcher.find() ? new String[0] : new String[] {""};
        }
        int partStart = 0;
        for (int searchFrom = 0; searchFrom < text.length() && matcher.find(searchFrom);) {
            if (matcher.start() == text.length()) break;
            int end = matcher.end();
            if (end == partStart) {
                searchFrom = nextIndex(text, end);
                continue;
            }
            result.add(text.substring(partStart, matcher.start()));
            for (int group = 1; group <= matcher.groupCount() && result.size() < limit; group++) {
                result.add(matcher.group(group));
            }
            if (result.size() == limit) break;
            partStart = end;
            searchFrom = end;
        }
        if (result.size() < limit) result.add(text.substring(partStart));
        return result.toArray(String[]::new);
    }

    private Object test(Object[] args) {
        requireArgRange("RegExp.test", args, 1, 1);
        return find(String.valueOf(args[0])) != null;
    }

    private Object exec(Object[] args) {
        requireArgRange("RegExp.exec", args, 1, 1);
        String text = String.valueOf(args[0]);
        Matcher matcher = find(text);
        return matcher == null ? null : new MatchArray(matcher, text);
    }

    private Matcher find(String text) {
        boolean globalOrSticky = flags.indexOf('g') >= 0 || flags.indexOf('y') >= 0;
        int start = globalOrSticky ? lastIndex : 0;
        if (start < 0 || start > text.length()) {
            if (globalOrSticky) {
                lastIndex = 0;
            }
            return null;
        }
        Matcher matcher = pattern.matcher(text);
        boolean found = flags.indexOf('y') >= 0
                ? lookingAt(matcher, start, text.length())
                : matcher.find(start);
        if (!found) {
            if (globalOrSticky) {
                lastIndex = 0;
            }
            return null;
        }
        if (globalOrSticky) {
            lastIndex = matcher.end();
        }
        return matcher;
    }

    private static boolean lookingAt(Matcher matcher, int start, int end) {
        return matcher.region(start, end).useAnchoringBounds(false).useTransparentBounds(true).lookingAt();
    }

    static final class MatchArray extends ArrayList<Object> {
        final int index;
        final String input;
        final Map<String, Object> groups;

        MatchArray(Matcher matcher, String input) {
            super(matcher.groupCount() + 1);
            for (int index = 0; index <= matcher.groupCount(); index++) {
                add(matcher.group(index));
            }
            this.index = matcher.start();
            this.input = input;
            this.groups = namedCaptures(matcher);
        }
    }

    private static Map<String, Object> namedCaptures(Matcher matcher) {
        Map<String, Integer> names = matcher.namedGroups();
        if (names.isEmpty()) {
            return null;
        }
        Map<String, Object> groups = new LinkedHashMap<>();
        names.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .forEach(entry -> groups.put(entry.getKey(), matcher.group(entry.getValue())));
        return groups;
    }

    private static boolean isCallable(Object value) {
        return JavaEsmGlobal.isRuntimeCallable(value);
    }

    private static String callReplacement(Object replacement, Matcher matcher, String text) {
        MatchArray args = new MatchArray(matcher, text);
        args.add(args.index);
        args.add(args.input);
        if (args.groups != null) {
            args.add(args.groups);
        }
        Object result = JavaEsmGlobal.callRuntimeCallable(replacement, args.toArray());
        return result == null ? "" : String.valueOf(result);
    }

    private static String normalizeSource(Object value) {
        if (value instanceof JavaEsmRegExp regexp) {
            return regexp.source;
        }
        return value == null ? "(?:)" : String.valueOf(value);
    }

    private static int toIndex(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text) {
            try {
                return (int) Double.parseDouble(text.trim());
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    private static Pattern compilePattern(String source, String flags) {
        return compilePattern(source, flags, false);
    }

    private static Pattern compilePattern(String source, String flags, boolean javaPatternSource) {
        if (!javaPatternSource) {
            validateFlags(flags);
        }
        int javaFlags = 0;
        if (flags.indexOf('i') >= 0) {
            javaFlags |= Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
        }
        if (flags.indexOf('m') >= 0) {
            javaFlags |= Pattern.MULTILINE;
        }
        if (flags.indexOf('s') >= 0) {
            javaFlags |= Pattern.DOTALL;
        }
        String javaPattern = javaPatternSource ? source : translateJsPatternToJava(source);
        try {
            return Pattern.compile(javaPattern, javaFlags);
        } catch (PatternSyntaxException error) {
            if (javaPatternSource) {
                String collapsed = collapseDoubledRegexBackslashes(javaPattern);
                if (!collapsed.equals(javaPattern)) {
                    try {
                        return Pattern.compile(collapsed, javaFlags);
                    } catch (PatternSyntaxException ignored) {
                        // Report the original Java pattern source below.
                    }
                }
            }
            throw new IllegalArgumentException("Invalid RegExp pattern: " + error.getDescription(), error);
        }
    }

    private static void validateFlags(String flags) {
        for (int i = 0; i < flags.length(); i++) {
            char flag = flags.charAt(i);
            if ("gimsuy".indexOf(flag) < 0) {
                throw new IllegalArgumentException("Unsupported Qin JVM RegExp flag '" + flag + "'");
            }
            if (flags.indexOf(flag) != i) {
                throw new IllegalArgumentException("Duplicate RegExp flag '" + flag + "'");
            }
        }
    }

    private static String collapseDoubledRegexBackslashes(String source) {
        StringBuilder out = new StringBuilder(source.length());
        for (int i = 0; i < source.length(); i++) {
            char ch = source.charAt(i);
            if (ch == '\\' && i + 1 < source.length() && source.charAt(i + 1) == '\\') {
                out.append('\\');
                i++;
                continue;
            }
            out.append(ch);
        }
        return out.toString();
    }

    private static String translateJsPatternToJava(String source) {
        StringBuilder out = new StringBuilder(source.length());
        boolean inClass = false;
        boolean escaped = false;
        for (int i = 0; i < source.length(); i++) {
            char ch = source.charAt(i);
            if (escaped) {
                String unicodeProperty = readJsUnicodeProperty(source, i);
                if (unicodeProperty != null) {
                    out.append(translateJsUnicodeProperty(unicodeProperty));
                    i += unicodeProperty.length() + 2;
                    escaped = false;
                    continue;
                }
                if (ch == 'v') {
                    out.append("\\x0b");
                } else if (ch == '/' || (inClass && ch == ']')) {
                    out.append(ch);
                } else {
                    out.append('\\').append(ch);
                }
                escaped = false;
                continue;
            }
            if (ch == '\\') {
                escaped = true;
                continue;
            }
            if (ch == '[' && !inClass && i + 2 < source.length()
                    && source.charAt(i + 1) == '^'
                    && source.charAt(i + 2) == ']') {
                out.append("[\\s\\S]");
                i += 2;
                continue;
            }
            if (ch == '[' && !inClass) {
                inClass = true;
                out.append(ch);
                continue;
            }
            if (ch == ']' && inClass) {
                inClass = false;
                out.append(ch);
                continue;
            }
            if (ch == '[' && inClass) {
                // JS treats a raw "[" inside a character class as a literal.
                // Java Pattern treats it as a nested class opener, so escape it.
                out.append("\\[");
                continue;
            }
            if (inClass && (ch == '{' || ch == '}')) {
                // In JS character classes these are literals. Java Pattern can
                // still treat them as repetition syntax in edge cases.
                out.append('\\').append(ch);
                continue;
            }
            out.append(ch);
        }
        if (escaped) {
            out.append('\\');
        }
        return out.toString();
    }

    private static String readJsUnicodeProperty(String source, int index) {
        if (index >= source.length() || source.charAt(index) != 'p') {
            return null;
        }
        int open = index + 1;
        if (open >= source.length() || source.charAt(open) != '{') {
            return null;
        }
        int close = source.indexOf('}', open + 1);
        if (close < 0) {
            return null;
        }
        return source.substring(open + 1, close);
    }

    private static String translateJsUnicodeProperty(String propertyName) {
        return switch (propertyName) {
            case "ID_Start" -> "\\p{javaJavaIdentifierStart}";
            case "ID_Continue" -> "\\p{javaJavaIdentifierPart}";
            default -> "\\p{" + propertyName + "}";
        };
    }

    private static void requireArgRange(String methodName, Object[] args, int min, int max) {
        if (args.length < min || args.length > max) {
            if (min == max) {
                throw new IllegalArgumentException(methodName + " expects exactly " + min + " argument(s)");
            }
            throw new IllegalArgumentException(
                    methodName + " expects between " + min + " and " + max + " argument(s)");
        }
    }
}
