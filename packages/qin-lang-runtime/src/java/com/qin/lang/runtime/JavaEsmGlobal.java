package com.qin.lang.runtime;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.AbstractSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Objects;
import java.util.HexFormat;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Minimal JS-like global runtime used by JVM-emitted Qin programs.
 */
public final class JavaEsmGlobal {
    private static final String SUBHUTI_ALTERNATIVE_CLASS_NAME = "com.subhuti.parser.Alternative";
    private static final String SUBHUTI_MATCH_TOKEN_CLASS_NAME = "com.subhuti.struct.SubhutiMatchToken";
    private static final String GENERATED_SUBHUTI_MATCH_TOKEN_CLASS_NAME = "com_subhuti_struct_SubhutiMatchToken";
    private static final Set<String> SLIME_PARSER_PARAM_BOUNDARY_KEYS =
            Set.of("In", "Yield", "Await", "Return", "Default");
    static final String RUNTIME_HIDDEN_KEY_PREFIX = "__qin_runtime_";
    private static final String PROTOTYPE_PARENT_KEY = RUNTIME_HIDDEN_KEY_PREFIX + "prototype_parent__";
    private static final Map<String, Object> GLOBAL_BINDINGS = new NullFriendlyConcurrentMap();
    private static final Map<String, Object> GLOBAL_OBJECT = new NullFriendlyConcurrentMap();
    private static final Set<String> HOST_GLOBAL_OBJECT_BUILTINS = Set.of(
            "__qin_builtin_constructor__",
            "__qin_java_pattern_regexp__",
            "__qin_java_regex_pattern_exec__",
            "__qin_java_new_array__",
            "__qin_binary__",
            "__qin_logical__",
            "__qin_conditional__",
            "__qin_init_enum_value",
            "__qin_instanceof__",
            "__qin_cst_name_of__",
            "__qin_cst_value_of__",
            "__qin_cst_children_of__",
            "__qin_cst_loc_of__",
            "__qin_ast_type_of__",
            "__qin_ast_body_of__",
            "__qin_ast_expression_of__",
            "__qin_ast_name_of__");
    private static final Map<Class<?>, Map<String, Object>> CLASS_EXPANDO_PROPERTIES = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Map<String, Object>> CLASS_PROTOTYPE_PROPERTIES = new ConcurrentHashMap<>();
    private static final Map<Object, Map<String, Object>> INSTANCE_EXPANDO_PROPERTIES =
            Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<Object, Integer> SUBHUTI_RULE_CACHE_IDENTITY_IDS =
            Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<String, List<SubhutiRuleCacheValueEntry>> SUBHUTI_RULE_CACHE_VALUE_BUCKETS =
            new ConcurrentHashMap<>();
    private static int subhutiNextRuleCacheId = 1;
    private static final Map<Object, GeneratedEnumMetadata> GENERATED_ENUM_METADATA =
            Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<Class<?>, Map<String, Object>> GENERATED_ENUM_VALUE_CANONICALS = new ConcurrentHashMap<>();
    private static final Object FIELD_LOOKUP_MISS = new Object();
    private static final Object CONSTRUCT_MISS = new Object();
    private static final Map<FieldLookupKey, Object> FIELD_LOOKUP_CACHE = new ConcurrentHashMap<>();
    private static final Object METHOD_LOOKUP_MISS = new Object();
    private static final Map<Class<?>, List<Method>> METHOD_CANDIDATE_CACHE = new ConcurrentHashMap<>();
    private static final Map<MethodCandidateKey, List<Method>> METHOD_CANDIDATE_BY_NAME_CACHE = new ConcurrentHashMap<>();
    private static final Map<MethodLookupKey, Object> METHOD_LOOKUP_CACHE = new ConcurrentHashMap<>();
    private static final Map<TypedMethodLookupKey, Object> TYPED_METHOD_LOOKUP_CACHE = new ConcurrentHashMap<>();
    private static final Map<Method, MethodHandle> PROTOTYPE_SPECIAL_HANDLE_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, JavaRecordInfo> JAVA_RECORD_INFO_CACHE = new ConcurrentHashMap<>();
    private static final Object UNRESOLVED_MODULE_REF = new Object();
    private static final String GENERATED_REGEX_COMPILED_PATTERN_KEY =
            RUNTIME_HIDDEN_KEY_PREFIX + "java_regex_pattern__";
    private static final Set<String> ERROR_CONSTRUCTORS =
            Set.of("Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError");
    private static final Map<String, List<ModuleFieldRef>> MODULE_REFS = new ConcurrentHashMap<>();
    private static final Map<ModuleFieldKey, List<ModuleFieldRef>> MODULE_REFS_BY_FIELD = new ConcurrentHashMap<>();
    private static final Map<SerializedModuleFieldKey, List<ModuleFieldRef>> MODULE_REFS_BY_SERIALIZED_FIELD =
            new ConcurrentHashMap<>();
    private static final StackWalker CALLER_CLASS_WALKER =
            StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private static final ThreadLocal<List<String>> CONSTRUCT_STACK =
            ThreadLocal.withInitial(ArrayList::new);
    private static final ThreadLocal<List<String>> INTERPRETED_CALL_STACK =
            ThreadLocal.withInitial(ArrayList::new);
    private static final ThreadLocal<List<Object>> INTERPRETED_THIS_STACK =
            ThreadLocal.withInitial(ArrayList::new);
    private static final ThreadLocal<Long> INTERPRETED_CALL_COUNT =
            ThreadLocal.withInitial(() -> 0L);
    private static final Map<Map<String, Object>, InterpretedFunction> INTERPRETED_FUNCTION_CACHE =
            Collections.synchronizedMap(new IdentityHashMap<>());
    private static volatile long interpretedCallCountLimit;
    private static final int MAX_INTERPRETED_CALL_DEPTH =
            Integer.getInteger("qin.runtime.maxInterpretedCallDepth", 2048);

    static {
        installGlobalObjectBuiltins();
    }

    private JavaEsmGlobal() {
    }

    private static void installGlobalObjectBuiltins() {
        GLOBAL_OBJECT.put("__qin_builtin_constructor__",
                methodHandle(JavaEsmGlobal.class, "__qin_builtin_constructor__", Object.class));
        GLOBAL_OBJECT.put("__qin_java_pattern_regexp__",
                methodHandle(JavaEsmGlobal.class, "__qin_java_pattern_regexp__", Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_java_regex_pattern_exec__",
                methodHandle(JavaEsmGlobal.class, "__qin_java_regex_pattern_exec__", Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_java_new_array__",
                methodHandle(JavaEsmGlobal.class, "__qin_java_new_array__", Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_java_utf8_decode__",
                methodHandle(JavaEsmGlobal.class, "__qin_java_utf8_decode__", Object.class));
        GLOBAL_OBJECT.put("__qin_java_time_now__",
                methodHandle(JavaEsmGlobal.class, "__qin_java_time_now__"));
        GLOBAL_OBJECT.put("__qin_java_time_from__",
                methodHandle(JavaEsmGlobal.class, "__qin_java_time_from__", Object.class));
        GLOBAL_OBJECT.put("__qin_java_time_format__",
                methodHandle(JavaEsmGlobal.class, "__qin_java_time_format__", Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_binary__",
                methodHandle(JavaEsmGlobal.class, "__qin_binary__", Object.class, Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_logical__",
                methodHandle(JavaEsmGlobal.class, "__qin_logical__", Object.class, Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_conditional__",
                methodHandle(JavaEsmGlobal.class, "__qin_conditional__", Object.class, Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_init_enum_value",
                methodHandle(JavaEsmGlobal.class, "__qin_init_enum_value", Object.class, Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_instanceof__",
                methodHandle(JavaEsmGlobal.class, "__qin_instanceof__", Object.class, Object.class));
        GLOBAL_OBJECT.put("__qin_structural_object__",
                methodHandle(JavaEsmGlobal.class, "__qin_structural_object__", Object.class));
        for (String constructor : List.of(
                "Array", "Object", "Map", "Set", "WeakMap", "WeakSet", "Proxy", "Promise", "Symbol",
                "Date", "String", "Boolean", "Number",
                "Uint8Array", "Uint16Array", "Uint32Array", "TextDecoder", "URLSearchParams",
                "RegExp", "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError")) {
            GLOBAL_OBJECT.put(constructor, constructor);
        }
    }

    public static void setInterpretedCallCountLimit(long maxCalls) {
        interpretedCallCountLimit = Math.max(0L, maxCalls);
        INTERPRETED_CALL_COUNT.set(0L);
    }

    public static void clearInterpretedCallCountLimit() {
        interpretedCallCountLimit = 0L;
        INTERPRETED_CALL_COUNT.remove();
    }

    public static Object parseInt(Object value) {
        return parseInt(value, 10);
    }

    public static Object parseInt(Object value, Object radix) {
        String text = String.valueOf(value).trim();
        int base = radix instanceof Number number ? number.intValue() : 10;
        if (text.isEmpty()) {
            return Double.NaN;
        }
        try {
            return (double) Integer.parseInt(text, base);
        } catch (NumberFormatException error) {
            return Double.NaN;
        }
    }

    public static Object parseFloat(Object value) {
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return Double.NaN;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException error) {
            return Double.NaN;
        }
    }

    public static Object isNaN(Object value) {
        Double number = asNumber(value);
        return number == null || number.isNaN();
    }

    public static Object isFinite(Object value) {
        Double number = asNumber(value);
        return number != null && Double.isFinite(number);
    }

    public static Object __qin_make_function__(Object definition) {
        return makeFunction(definition, CALLER_CLASS_WALKER.getCallerClass().getClassLoader());
    }

    private static Object makeFunction(Object definition, ClassLoader moduleLoader) {
        if (definition instanceof QinCallable callable) {
            return callable;
        }
        if (definition instanceof Map<?, ?> definitionMap) {
            return interpretedFunction(castMap(definitionMap), moduleLoader);
        }
        throw new IllegalArgumentException("Unsupported function definition: " + simpleName(definition));
    }

    public static Object __qin_make_function_bound__(Object definition, Object thisArg) {
        return bindRuntimeCallableThis(makeFunction(definition, CALLER_CLASS_WALKER.getCallerClass().getClassLoader()), thisArg);
    }

    public static Object __qin_make_function_with_lexical_this__(Object definition, Object thisArg) {
        ClassLoader moduleLoader = CALLER_CLASS_WALKER.getCallerClass().getClassLoader();
        if (definition instanceof Map<?, ?> definitionMap
                && isArrowFunctionDefinition(castMap(definitionMap), moduleLoader)) {
            LinkedHashMap<String, Object> rebound = new LinkedHashMap<>(castMap(definitionMap));
            rebound.put("thisValue", thisArg);
            rebound.put("__qin_arrow_lexical_this", true);
            return interpretedFunction(rebound, moduleLoader);
        }
        return makeFunction(definition, moduleLoader);
    }

    public static Object __qin_call_function_definition__(Object definition, Object thisArg, Object[] args) {
        Object function = bindRuntimeCallableThis(
                makeFunction(definition, CALLER_CLASS_WALKER.getCallerClass().getClassLoader()), thisArg);
        return callAny(function, args == null ? new Object[0] : args);
    }

    private static InterpretedFunction interpretedFunction(Map<String, Object> definition) {
        return interpretedFunction(definition, Thread.currentThread().getContextClassLoader());
    }

    private static InterpretedFunction interpretedFunction(Map<String, Object> definition, ClassLoader moduleLoader) {
        synchronized (INTERPRETED_FUNCTION_CACHE) {
            InterpretedFunction cached = INTERPRETED_FUNCTION_CACHE.get(definition);
            if (cached != null) {
                return cached;
            }
            InterpretedFunction function = new InterpretedFunction(definition, new LinkedHashMap<>(), moduleLoader);
            INTERPRETED_FUNCTION_CACHE.put(definition, function);
            return function;
        }
    }

    private static boolean isArrowFunctionDefinition(Map<String, Object> definition, ClassLoader moduleLoader) {
        if (Boolean.TRUE.equals(definition.get("__qin_arrow_lexical_this"))) {
            return true;
        }
        Object ast = definition.get("ast");
        if (ast instanceof Map<?, ?> rawAst) {
            return "ArrowFunctionExpression".equals(String.valueOf(castMap(rawAst).get("type")));
        }
        Object astRef = definition.get("astRef");
        if (astRef != null) {
            return "ArrowFunctionExpression".equals(
                    String.valueOf(QinFunctionModelRegistry.resolve(moduleLoader, astRef).get("type")));
        }
        return false;
    }

    public static Object __qin_bound_method__(Object receiver, Object methodName) {
        String name = String.valueOf(methodName);
        return new NativeFunction(name, args ->
                __qin_call_method_array__(receiver, name, args == null ? new Object[0] : args));
    }

    public static Object __qin_bound_optional_member__(Object target, Object property) {
        Object receiver = unwrapExportSlotValue(target);
        if (receiver == null) return null;
        Object value = __qin_member_get__(receiver, property);
        if (value instanceof Method || value instanceof PrototypeMethodCallable) {
            return __qin_bound_method__(receiver, property);
        }
        if (value != null) return bindRuntimeCallableThis(value, receiver);
        if (receiver instanceof Map<?, ?> || !hasCallableMember(receiver, property)) return null;
        return __qin_bound_method__(receiver, property);
    }

    public static Object __qin_constant_return_function__(Object value) {
        return new NativeFunction("constant", args -> value);
    }

    public static Object __qin_builtin_constructor__(Object name) {
        String builtinName = String.valueOf(name);
        if (isBuiltinConstructorName(builtinName)) {
            return builtinName;
        }
        throw new IllegalArgumentException("Unsupported JS builtin constructor: " + builtinName);
    }

    private static boolean isBuiltinConstructorName(String name) {
        return switch (name) {
            case "Array", "Object", "Map", "Set", "WeakMap", "WeakSet", "Proxy", "Promise", "Symbol",
                    "Date", "String", "Boolean", "Number",
                    "Uint8Array", "Uint16Array", "Uint32Array", "TextDecoder", "URLSearchParams",
                    "RegExp", "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError" -> true;
            default -> false;
        };
    }

    public static Object __qin_java_pattern_regexp__(Object source, Object flags) {
        return JavaEsmRegExp.fromJavaPattern(source, flags);
    }

    public static Object __qin_java_regex_pattern_compile__(Object source, Object flags) {
        return Pattern.compile(String.valueOf(source), qinJavaRegexFlags(flags));
    }

    public static Object __qin_java_regex_pattern_exec__(Object pattern, Object input) {
        Object value = unwrapExportSlotValue(pattern);
        if (value instanceof JavaEsmRegExp regexp) {
            return regexp.invoke("exec", new Object[]{input});
        }
        Matcher matcher;
        if (value instanceof Pattern compiledPattern) {
            matcher = compiledPattern.matcher(String.valueOf(input));
        } else if (value instanceof InterpretedInstance interpretedInstance
                && isGeneratedJavaUtilRegexPatternShape(interpretedInstance)) {
            matcher = generatedJavaUtilRegexCompiledPattern(interpretedInstance).matcher(String.valueOf(input));
        } else {
            return null;
        }
        if (!matcher.find()) {
            return null;
        }
        return javaUtilRegexMatchResult(matcher);
    }

    public static Object __qin_java_regex_matcher__(Object pattern, Object input) {
        Object value = unwrapExportSlotValue(pattern);
        if (value instanceof Pattern compiledPattern) {
            return new JavaUtilRegexMatcherObject(compiledPattern, String.valueOf(input));
        }
        if (value instanceof InterpretedInstance interpretedInstance
                && isGeneratedJavaUtilRegexPatternShape(interpretedInstance)) {
            return new JavaUtilRegexMatcherObject(
                    generatedJavaUtilRegexCompiledPattern(interpretedInstance),
                    String.valueOf(input));
        }
        return null;
    }

    public static Object __qin_java_regex_matcher_region__(Object matcher, Object start, Object end) {
        return requireJavaUtilRegexMatcher(matcher).region(new Object[]{start, end});
    }

    public static Object __qin_java_regex_matcher_reset__(Object matcher, Object input) {
        return requireJavaUtilRegexMatcher(matcher).reset(new Object[]{input});
    }

    public static Object __qin_java_regex_matcher_looking_at__(Object matcher) {
        return requireJavaUtilRegexMatcher(matcher).matchAtRegionStart(false);
    }

    public static Object __qin_java_regex_matcher_matches__(Object matcher) {
        return requireJavaUtilRegexMatcher(matcher).matchAtRegionStart(true);
    }

    public static Object __qin_java_regex_matcher_find__(Object matcher, Object start) {
        int from = toInt32(start);
        return requireJavaUtilRegexMatcher(matcher).find(from < 0 ? new Object[0] : new Object[]{start});
    }

    public static Object __qin_java_regex_matcher_group__(Object matcher, Object index) {
        return requireJavaUtilRegexMatcher(matcher).group(new Object[]{index});
    }

    public static Object __qin_java_regex_matcher_group_count__(Object matcher) {
        return requireJavaUtilRegexMatcher(matcher).groupCount();
    }

    public static Object __qin_java_regex_matcher_start__(Object matcher) {
        return (double) requireJavaUtilRegexMatcher(matcher).requireLastMatch().start();
    }

    public static Object __qin_java_regex_matcher_end__(Object matcher) {
        return (double) requireJavaUtilRegexMatcher(matcher).requireLastMatch().end();
    }

    public static Object __qin_java_regex_matcher_replace_all__(Object matcher, Object replacement) {
        return requireJavaUtilRegexMatcher(matcher).invoke("replaceAll", new Object[]{replacement});
    }

    public static Object __qin_java_regex_matcher_append_replacement__(Object matcher, Object buffer, Object replacement) {
        return requireJavaUtilRegexMatcher(matcher).appendReplacement(new Object[]{buffer, replacement});
    }

    public static Object __qin_java_regex_matcher_append_tail__(Object matcher, Object buffer) {
        return requireJavaUtilRegexMatcher(matcher).appendTail(new Object[]{buffer});
    }

    private static List<Object> javaUtilRegexMatchResult(Matcher matcher) {
        List<Object> result = new ArrayList<>();
        result.add(matcher.group());
        for (int i = 1; i <= matcher.groupCount(); i++) {
            result.add(matcher.group(i));
        }
        return result;
    }

    private static JavaUtilRegexMatcherObject requireJavaUtilRegexMatcher(Object matcher) {
        Object value = unwrapExportSlotValue(matcher);
        if (value instanceof JavaUtilRegexMatcherObject regexMatcher) {
            return regexMatcher;
        }
        throw new IllegalArgumentException("Expected Qin Java regex matcher, got: " + simpleName(value));
    }

    public static Object __qin_java_string_hash_code__(Object value) {
        return javaStringHashCode(String.valueOf(value));
    }

    public static Object __qin_java_identity_hash_code__(Object value) {
        return System.identityHashCode(value);
    }

    public static Object __qin_java_value_hash_code__(Object value) {
        return javaValueHashCode(value);
    }

    public static Object __qin_java_long_hash_code__(Object value) {
        long longValue;
        if (value instanceof Number number) {
            longValue = number.longValue();
        } else if (value instanceof CharSequence text) {
            longValue = Long.parseLong(text.toString());
        } else {
            throw new IllegalArgumentException("Long.hashCode expects a numeric value, got: " + simpleName(value));
        }
        return (double) (int) (longValue ^ (longValue >>> 32));
    }

    public static Object __qin_java_values_equal__(Object left, Object right) {
        return javaValuesEqual(left, right);
    }

    public static Object __qin_java_hash_key__(Object key) {
        return generatedJavaHashSetKey(key);
    }

    public static Object __qin_java_hash_key_equals__(Object left, Object right) {
        return generatedJavaHashSetKeyEquals(left, right);
    }

    public static Object __qin_subhuti_identity_rule_cache_id(Object value) {
        return (double) subhutiIdentityRuleCacheId(value);
    }

    public static Object __qin_subhuti_value_rule_cache_id(Object value) {
        return (double) subhutiValueRuleCacheId(value);
    }

    public static Object __qin_subhuti_rule_cache_key(Object args) {
        List<Object> values = subhutiRuleCacheArgumentValues(args);
        if (values.isEmpty()) {
            return "";
        }
        List<String> parts = new ArrayList<>(values.size());
        for (Object value : values) {
            parts.add(formatSubhutiRuleCacheValue(value));
        }
        return "[" + String.join(", ", parts) + "]";
    }

    public static Object __qin_direct_method_function__(Object target, Object methodName, Object boundArguments) {
        return new DirectMethodFunction(
                target,
                String.valueOf(methodName),
                directMethodBoundArguments(boundArguments));
    }

    public static Object __qin_java_functional(Object value) {
        Object callable = unwrapExportSlotValue(value);
        if (callable == null
                || callable instanceof DirectMethodFunction
                || callable instanceof JavaFunctionalAdapter) {
            return callable;
        }
        Object marker = __qin_member_get__(callable, "__qinJavaFunctional");
        if (truthy(marker)) {
            return callable;
        }
        return new JavaFunctionalAdapter(callable);
    }

    public static Object __qin_token_name_of__(Object token) {
        return generatedTokenTextHelper(token, "getTokenName", "tokenName", "name");
    }

    public static Object __qin_token_value_of__(Object token) {
        return generatedTokenTextHelper(token, "getTokenValue", "tokenValue", "value");
    }

    public static Object __qin_token_has_line_break_before__(Object token) {
        if (token == null) {
            return false;
        }
        Object methodValue = tryCallJavaLikeMethod(token, "hasLineBreakBefore");
        if (methodValue != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return truthy(methodValue);
        }
        return truthy(__qin_member_get__(token, "lineBreakBefore"));
    }

    public static Object __qin_token_index_of__(Object token) {
        if (token == null) {
            return "";
        }
        Object methodValue = tryCallJavaLikeMethod(token, "getIndex");
        if (methodValue != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return String.valueOf(methodValue);
        }
        Object propertyValue = __qin_member_get__(token, "index");
        return propertyValue == null ? "" : String.valueOf(propertyValue);
    }

    public static Object __qin_cst_name_of__(Object cst) {
        Object value = resolveGeneratedAccessorValue(generatedCstFieldOrMember(cst, "name"), cst);
        return value == null ? null : String.valueOf(value);
    }

    public static Object __qin_cst_value_of__(Object cst) {
        Object value = resolveGeneratedAccessorValue(generatedCstFieldOrMember(cst, "value"), cst);
        return value == null ? null : String.valueOf(value);
    }

    public static Object __qin_cst_children_of__(Object cst) {
        return resolveGeneratedAccessorValue(generatedCstFieldOrMember(cst, "children"), cst);
    }

    public static Object __qin_cst_loc_of__(Object cst) {
        return resolveGeneratedAccessorValue(generatedCstFieldOrMember(cst, "loc"), cst);
    }

    public static Object __qin_ast_type_of__(Object ast) {
        Object value = resolveGeneratedAccessorValue(generatedAstFieldOrMember(ast, "type"), ast);
        if (value == null) {
            return null;
        }
        if (value instanceof Enum<?> enumValue) {
            return enumValue.name();
        }
        GeneratedEnumMetadata metadata = GENERATED_ENUM_METADATA.get(value);
        if (metadata != null) {
            return metadata.name();
        }
        Object generatedEnumName = __qin_member_get__(value, "__qinEnumName");
        if (generatedEnumName != null) {
            return String.valueOf(generatedEnumName);
        }
        Object name = tryCallJavaLikeMethod(value, "name");
        return name == INTERPRETED_INSTANCE_COMPATIBILITY_MISS ? String.valueOf(value) : String.valueOf(name);
    }

    public static Object __qin_ast_body_of__(Object ast) {
        return resolveGeneratedAccessorValue(generatedAstFieldOrMember(ast, "body"), ast);
    }

    public static Object __qin_ast_expression_of__(Object ast) {
        return resolveGeneratedAccessorValue(generatedAstFieldOrMember(ast, "expression"), ast);
    }

    public static Object __qin_ast_name_of__(Object ast) {
        return resolveGeneratedAccessorValue(generatedAstFieldOrMember(ast, "name"), ast);
    }

    private static Object generatedCstFieldOrMember(Object cst, String fieldName) {
        if (cst instanceof InterpretedInstance interpretedInstance
                && isGeneratedSubhutiCstShape(interpretedInstance)) {
            return generatedSubhutiCstField(interpretedInstance, fieldName);
        }
        Object qinFieldValue = __qin_member_get__(cst, "__qin_field_" + fieldName);
        if (qinFieldValue != null) {
            return qinFieldValue;
        }
        Object qinInternalFieldValue = __qin_member_get__(cst, "__qin_field___qin_" + fieldName);
        if (qinInternalFieldValue != null) {
            return qinInternalFieldValue;
        }
        Object internalFieldValue = __qin_member_get__(cst, "___qin_" + fieldName);
        if (internalFieldValue != null) {
            return internalFieldValue;
        }
        return __qin_member_get__(cst, fieldName);
    }

    private static Object resolveGeneratedAccessorValue(Object value, Object receiver) {
        Object current = value;
        for (int i = 0; i < 4; i++) {
            Object resolved = JavaEsmObject.resolveStoredPropertyValue(current, receiver);
            if (resolved == current) {
                return current;
            }
            current = resolved;
        }
        return current;
    }

    private static Object generatedAstFieldOrMember(Object ast, String fieldName) {
        Object qinFieldValue = __qin_member_get__(ast, "__qin_field_" + fieldName);
        if (qinFieldValue != null) {
            return qinFieldValue;
        }
        Object qinInternalFieldValue = __qin_member_get__(ast, "__qin_field___qin_" + fieldName);
        if (qinInternalFieldValue != null) {
            return qinInternalFieldValue;
        }
        Object internalFieldValue = __qin_member_get__(ast, "___qin_" + fieldName);
        if (internalFieldValue != null) {
            return internalFieldValue;
        }
        Object memberValue = __qin_member_get__(ast, fieldName);
        if (memberValue != null) {
            if (isRuntimeCallableValue(memberValue)) {
                Object accessorValue = tryCallJavaLikeMethod(ast, fieldName);
                if (accessorValue != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return accessorValue;
                }
            }
            return memberValue;
        }
        Object javaLikeValue = tryCallJavaLikeMethod(ast, fieldName);
        if (javaLikeValue != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return javaLikeValue;
        }
        return null;
    }

    public static Object __qin_collection_size__(Object collection) {
        if (collection == null) {
            return 0.0d;
        }
        if (collection instanceof JavaEsmArrayObject arrayObject) {
            return (double) arrayObject.size();
        }
        if (collection instanceof List<?> list) {
            return (double) list.size();
        }
        if (collection instanceof CharSequence text) {
            return (double) text.length();
        }
        if (collection instanceof Collection<?> javaCollection) {
            return (double) javaCollection.size();
        }
        if (collection instanceof JavaEsmSetObject setObject) {
            return (double) setObject.size;
        }
        if (collection instanceof JavaEsmMapObject mapObject) {
            return (double) mapObject.size;
        }
        if (collection instanceof Map<?, ?> map) {
            return (double) map.size();
        }
        if (collection.getClass().isArray()) {
            return (double) Array.getLength(collection);
        }
        Object size = tryCallJavaLikeMethod(collection, "size");
        if (size != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return size;
        }
        throw new IllegalArgumentException("Unsupported generated collection size target: " + simpleName(collection));
    }

    public static int __qin_static_length__(Object collection) {
        Object size = __qin_collection_size__(collection);
        if (size instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(size));
    }

    public static String __qin_java_utf8_decode__(Object bytes) {
        return new String(qinJavaDigestBytes(bytes), StandardCharsets.UTF_8);
    }

    public static Object[] __qin_java_io_bytes__(Object value) {
        byte[] bytes = qinJavaDigestBytes(value);
        Object[] result = new Object[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            result[i] = (double) (bytes[i] & 0xff);
        }
        return result;
    }

    public static Object[] __qin_java_io_concat__(Object left, Object right) {
        Object[] leftValues = __qin_collection_to_array__(left);
        Object[] rightValues = __qin_collection_to_array__(right);
        Object[] result = Arrays.copyOf(leftValues, leftValues.length + rightValues.length);
        System.arraycopy(rightValues, 0, result, leftValues.length, rightValues.length);
        return result;
    }

    public static int __qin_java_io_count__(Object value) {
        return __qin_collection_to_array__(value).length;
    }

    public static Object __qin_java_time_now__() {
        return LocalDateTime.now();
    }

    public static Object __qin_java_time_from__(Object value) {
        value = __qin_value__(value);
        if (value instanceof LocalDateTime localDateTime) {
            return localDateTime;
        }
        if (value instanceof Number number) {
            return LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(number.longValue()),
                    ZoneId.systemDefault());
        }
        if (value instanceof CharSequence text && !text.isEmpty()) {
            try {
                return LocalDateTime.parse(text);
            } catch (RuntimeException ignored) {
                try {
                    return LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(Long.parseLong(text.toString())),
                            ZoneId.systemDefault());
                } catch (RuntimeException ignoredAgain) {
                    return LocalDateTime.now();
                }
            }
        }
        return LocalDateTime.now();
    }

    public static String __qin_java_time_format__(Object value, Object pattern) {
        LocalDateTime dateTime = (LocalDateTime) __qin_java_time_from__(value);
        String patternText = pattern == null || String.valueOf(pattern).isEmpty()
                ? "yyyy-MM-dd'T'HH:mm:ss"
                : String.valueOf(pattern);
        return dateTime.format(DateTimeFormatter.ofPattern(patternText));
    }

    public static Object __qin_collection_is_empty__(Object collection) {
        if (collection == null) {
            return true;
        }
        if (collection instanceof JavaEsmArrayObject arrayObject) {
            return arrayObject.isEmpty();
        }
        if (collection instanceof List<?> list) {
            return list.isEmpty();
        }
        if (collection instanceof Collection<?> javaCollection) {
            return javaCollection.isEmpty();
        }
        if (collection instanceof JavaEsmSetObject setObject) {
            return setObject.size == 0;
        }
        if (collection instanceof JavaEsmMapObject mapObject) {
            return mapObject.size == 0;
        }
        if (collection instanceof Map<?, ?> map) {
            return map.isEmpty();
        }
        if (collection.getClass().isArray()) {
            return Array.getLength(collection) == 0;
        }
        Object empty = tryCallJavaLikeMethod(collection, "isEmpty");
        if (empty != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return empty;
        }
        throw new IllegalArgumentException("Unsupported generated collection empty target: " + simpleName(collection));
    }

    public static Object __qin_collection_get__(Object collection, Object index) {
        if (collection == null) {
            throw new IllegalArgumentException("Generated collection get target cannot be null");
        }
        int numericIndex = toIndex(index);
        if (collection instanceof JavaEsmArrayObject arrayObject) {
            return arrayObject.memberGet(index);
        }
        if (collection instanceof List<?> list) {
            return JavaEsmArray.memberGet(list, index);
        }
        if (collection instanceof CharSequence text) {
            return numericIndex >= 0 && numericIndex < text.length()
                    ? String.valueOf(text.charAt(numericIndex))
                    : null;
        }
        if (collection.getClass().isArray()) {
            return numericIndex >= 0 && numericIndex < Array.getLength(collection)
                    ? Array.get(collection, numericIndex)
                    : null;
        }
        if (collection instanceof JavaEsmMapObject mapObject) {
            return mapObject.get(index);
        }
        if (collection instanceof Map<?, ?> map) {
            return map.get(index);
        }
        Object value = tryCallJavaLikeMethod(collection, "get", index);
        if (value != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return value;
        }
        throw new IllegalArgumentException("Unsupported generated collection get target: " + simpleName(collection));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Object __qin_collection_add__(Object collection, Object value) {
        if (collection == null) {
            throw new IllegalArgumentException("Generated collection add target cannot be null");
        }
        if (collection instanceof Collection javaCollection) {
            javaCollection.add(value);
            return true;
        }
        Object added = tryCallJavaLikeMethod(collection, "add", value);
        if (added != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return added;
        }
        Object pushed = tryCallJavaLikeMethod(collection, "push", value);
        if (pushed != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return true;
        }
        throw new IllegalArgumentException("Unsupported generated collection add target: " + simpleName(collection));
    }

    public static Object[] __qin_array_append__(Object collection, Object value) {
        Object[] source = __qin_collection_to_array__(collection);
        Object[] result = Arrays.copyOf(source, source.length + 1);
        result[source.length] = value;
        return result;
    }

    public static Object[] __qin_array_prepend__(Object collection, Object value) {
        Object[] source = __qin_collection_to_array__(collection);
        Object[] result = new Object[source.length + 1];
        result[0] = value;
        System.arraycopy(source, 0, result, 1, source.length);
        return result;
    }

    public static Object[] __qin_array_remove_at__(Object collection, Object index) {
        Object[] source = __qin_collection_to_array__(collection);
        int numericIndex = toIndex(index);
        if (numericIndex < 0 || numericIndex >= source.length) {
            return source;
        }
        Object[] result = new Object[source.length - 1];
        for (int sourceIndex = 0, targetIndex = 0; sourceIndex < source.length; sourceIndex++) {
            if (sourceIndex != numericIndex) {
                result[targetIndex++] = source[sourceIndex];
            }
        }
        return result;
    }

    public static Object[] __qin_array_slice__(Object collection, Object start, Object end) {
        Object[] source = __qin_collection_to_array__(collection);
        int numericStart = Math.max(0, toIndex(start));
        int numericEnd = Math.min(source.length, toIndex(end));
        if (numericEnd <= numericStart) {
            return new Object[0];
        }
        return Arrays.copyOfRange(source, numericStart, numericEnd);
    }

    public static Object[] __qin_array_sort__(Object collection, Object comparator) {
        Object[] values = __qin_collection_to_array__(collection);
        Arrays.sort(values, qinArraySortComparator(comparator));
        if (collection != null && collection.getClass().isArray()) {
            int length = Math.min(Array.getLength(collection), values.length);
            for (int index = 0; index < length; index++) {
                Array.set(collection, index, values[index]);
            }
        } else if (collection instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<Object> mutable = (List<Object>) list;
            mutable.clear();
            mutable.addAll(Arrays.asList(values));
        }
        return values;
    }

    @SuppressWarnings("unchecked")
    private static Comparator<Object> qinArraySortComparator(Object comparator) {
        Object unwrapped = unwrapExportSlotValue(comparator);
        if (unwrapped == null) {
            return JavaEsmGlobal::compareJavaArrayFacadeItems;
        }
        if (unwrapped instanceof Comparator<?> javaComparator) {
            return (left, right) -> ((Comparator<Object>) javaComparator).compare(left, right);
        }
        return (left, right) -> qinArraySortComparatorResult(callRuntimeCallable(unwrapped, left, right));
    }

    private static int qinArraySortComparatorResult(Object result) {
        if (result instanceof Number number) {
            return Double.compare(number.doubleValue(), 0.0d);
        }
        if (result instanceof String text) {
            try {
                return Double.compare(Double.parseDouble(text.trim()), 0.0d);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return isRuntimeTruthy(result) ? 1 : 0;
    }

    public static Object[] __qin_collection_to_array__(Object collection) {
        if (collection == null) {
            return new Object[0];
        }
        if (collection instanceof Collection<?> javaCollection) {
            return javaCollection.toArray();
        }
        if (collection instanceof Map<?, ?> map) {
            return map.entrySet().toArray();
        }
        if (collection.getClass().isArray()) {
            int length = Array.getLength(collection);
            Object[] values = new Object[length];
            for (int i = 0; i < length; i++) {
                values[i] = Array.get(collection, i);
            }
            return values;
        }
        Object value = tryCallJavaLikeMethod(collection, "toArray");
        if (value instanceof Object[] values) {
            return values;
        }
        if (value instanceof Collection<?> values) {
            return values.toArray();
        }
        if (value != INTERPRETED_INSTANCE_COMPATIBILITY_MISS && value != null && value.getClass().isArray()) {
            int length = Array.getLength(value);
            Object[] values = new Object[length];
            for (int i = 0; i < length; i++) {
                values[i] = Array.get(value, i);
            }
            return values;
        }
        throw new IllegalArgumentException("Unsupported generated collection toArray target: " + simpleName(collection));
    }

    public static Object __qin_collection_contains__(Object collection, Object value) {
        if (collection == null) {
            return false;
        }
        if (collection instanceof JavaEsmSetObject setObject) {
            return setObject.has(value);
        }
        if (collection instanceof JavaEsmMapObject mapObject) {
            return mapObject.has(value);
        }
        if (collection instanceof List<?> list) {
            for (Object entry : list) {
                if (generatedJavaHashSetKeyEquals(entry, value)) {
                    return true;
                }
            }
            return false;
        }
        if (collection instanceof Collection<?> javaCollection) {
            for (Object entry : javaCollection) {
                if (generatedJavaHashSetKeyEquals(entry, value)) {
                    return true;
                }
            }
            return false;
        }
        if (collection instanceof Map<?, ?> map) {
            return map.containsKey(value);
        }
        if (collection.getClass().isArray()) {
            int length = Array.getLength(collection);
            for (int i = 0; i < length; i++) {
                if (generatedJavaHashSetKeyEquals(Array.get(collection, i), value)) {
                    return true;
                }
            }
            return false;
        }
        Object contains = tryCallJavaLikeMethod(collection, "contains", value);
        if (contains != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return contains;
        }
        throw new IllegalArgumentException("Unsupported generated collection contains target: " + simpleName(collection));
    }

    public static double __qin_java_lang_string_length__(Object value) {
        return javaLangStringValue(value, "length").length();
    }

    public static boolean __qin_java_lang_string_equals__(Object left, Object right) {
        javaLangStringRequireNonNull(left, "equals");
        return String.valueOf(left).equals(String.valueOf(right));
    }

    public static boolean __qin_java_lang_string_contains__(Object value, Object part) {
        return javaLangStringValue(value, "contains").contains(String.valueOf(part));
    }

    public static boolean __qin_java_lang_string_is_empty__(Object value) {
        return javaLangStringValue(value, "isEmpty").isEmpty();
    }

    public static boolean __qin_java_lang_string_is_blank__(Object value) {
        return javaLangStringValue(value, "isBlank").isBlank();
    }

    public static double __qin_java_lang_string_hash_code__(Object value) {
        return javaLangStringValue(value, "hashCode").hashCode();
    }

    public static String __qin_java_lang_string_value_of__(Object value) {
        return String.valueOf(value);
    }

    public static boolean __qin_java_lang_string_starts_with__(Object value, Object prefix) {
        return javaLangStringValue(value, "startsWith").startsWith(String.valueOf(prefix));
    }

    public static boolean __qin_java_lang_string_ends_with__(Object value, Object suffix) {
        return javaLangStringValue(value, "endsWith").endsWith(String.valueOf(suffix));
    }

    public static String __qin_java_lang_string_char_at__(Object value, Object index) {
        return String.valueOf(javaLangStringValue(value, "charAt").charAt(javaLangStringIndex(index)));
    }

    public static double __qin_java_lang_string_char_code_at__(Object value, Object index) {
        String text = javaLangStringValue(value, "charCodeAt");
        int charIndex = javaLangStringIndex(index);
        return charIndex < 0 || charIndex >= text.length() ? Double.NaN : text.charAt(charIndex);
    }

    public static byte[] __qin_java_lang_string_get_bytes__(Object value, Object charset) {
        Charset resolvedCharset = charset instanceof Charset typedCharset ? typedCharset : StandardCharsets.UTF_8;
        return javaLangStringValue(value, "getBytes").getBytes(resolvedCharset);
    }

    public static boolean __qin_java_lang_string_region_matches__(
            Object value,
            Object toffset,
            Object other,
            Object ooffset,
            Object len) {
        return javaLangStringValue(value, "regionMatches").regionMatches(
                javaLangStringIndex(toffset),
                String.valueOf(other),
                javaLangStringIndex(ooffset),
                javaLangStringIndex(len));
    }

    public static Object __qin_java_lang_string_method__(Object value, Object methodName, Object[] args) {
        String name = String.valueOf(methodName);
        return JavaEsmString.invoke(javaLangStringValue(value, name), name, args == null ? new Object[0] : args);
    }

    public static String __qin_java_lang_string_substring__(Object value, Object start, Object end) {
        String text = javaLangStringValue(value, "substring");
        int startIndex = javaLangStringIndex(start);
        if (end == null) {
            return text.substring(startIndex);
        }
        return text.substring(startIndex, javaLangStringIndex(end));
    }

    public static String __qin_java_lang_string_format__(Object formatText, Object[] values) {
        String format = javaLangStringValue(formatText, "format");
        return String.format(format, javaLangStringFormatArguments(format, values == null ? new Object[0] : values));
    }

    private static String javaLangStringValue(Object value, String methodName) {
        javaLangStringRequireNonNull(value, methodName);
        return String.valueOf(value);
    }

    private static void javaLangStringRequireNonNull(Object value, String methodName) {
        if (value == null) {
            throw new NullPointerException(methodName + "()");
        }
    }

    public static String __qin_string__(Object value) {
        return jsString(value);
    }

    public static String __qin_java_io_file_separator__() {
        Object configured = GLOBAL_OBJECT.get("__qinJavaFileSeparator");
        String separator = configured == null ? "/" : jsString(configured);
        return separator.isEmpty() ? "/" : separator;
    }

    public static int __qin_java_io_file_separator_char_code__() {
        String separator = __qin_java_io_file_separator__();
        return separator.isEmpty() ? 47 : separator.charAt(0);
    }

    public static boolean __qin_java_io_file_is_separator_code__(Object code) {
        int value = fileCharCode(code);
        return value == 47 || value == 92;
    }

    public static String __qin_java_io_file_drive_prefix__(Object path) {
        String text = jsString(path == null ? "" : path);
        if (text.length() < 2 || text.charAt(1) != ':') {
            return "";
        }
        char code = text.charAt(0);
        boolean upper = code >= 'A' && code <= 'Z';
        boolean lower = code >= 'a' && code <= 'z';
        return upper || lower ? text.substring(0, 2) : "";
    }

    public static String __qin_java_io_file_join__(Object parent, Object child) {
        String separator = __qin_java_io_file_separator__();
        String left = jsString(parent == null ? "" : parent);
        String right = jsString(child == null ? "" : child);
        if (left.isEmpty()) {
            return right;
        }
        if (right.isEmpty()) {
            return left;
        }
        int lastCode = left.charAt(left.length() - 1);
        return __qin_java_io_file_is_separator_code__(lastCode)
                ? left + right
                : left + separator + right;
    }

    public static String __qin_java_io_file_normalize__(Object path) {
        String text = jsString(path == null ? "" : path);
        if (text.isEmpty()) {
            return text;
        }
        String separator = __qin_java_io_file_separator__();
        char separatorChar = separator.isEmpty() ? '/' : separator.charAt(0);
        StringBuilder normalized = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            int code = text.charAt(i);
            normalized.append(__qin_java_io_file_is_separator_code__(code) ? separatorChar : text.charAt(i));
        }
        String normalizedText = normalized.toString();
        String prefix = __qin_java_io_file_drive_prefix__(normalizedText);
        String rest = prefix.isEmpty() ? normalizedText : normalizedText.substring(prefix.length());
        boolean absolute = rest.startsWith(separator);
        List<String> parts = new ArrayList<>();
        StringBuilder part = new StringBuilder();
        for (int i = 0; i <= rest.length(); i++) {
            boolean atEnd = i == rest.length();
            char ch = atEnd ? 0 : rest.charAt(i);
            if (!atEnd && ch != separatorChar) {
                part.append(ch);
                continue;
            }
            String segment = part.toString();
            if (segment.isEmpty() || ".".equals(segment)) {
                part.setLength(0);
                continue;
            }
            if ("..".equals(segment)) {
                if (!parts.isEmpty() && !"..".equals(parts.get(parts.size() - 1))) {
                    parts.remove(parts.size() - 1);
                } else if (!absolute) {
                    parts.add(segment);
                }
                part.setLength(0);
                continue;
            }
            parts.add(segment);
            part.setLength(0);
        }
        String body = String.join(separator, parts);
        return prefix + (absolute ? separator : "") + body;
    }

    public static boolean __qin_java_io_file_configured_exists__(Object path) {
        String normalized = __qin_java_io_file_normalize__(path);
        Object hook = GLOBAL_OBJECT.get("__qinJavaFileExists");
        if (hook != null && isRuntimeCallable(hook)) {
            return truthy(callAny(hook, new Object[]{normalized}));
        }
        Object files = GLOBAL_OBJECT.get("__qinJavaExistingFiles");
        if (files == null) {
            return false;
        }
        String raw = jsString(path);
        if (files instanceof Collection<?> collection) {
            return collection.contains(normalized) || collection.contains(raw);
        }
        if (files instanceof Map<?, ?> map) {
            return map.containsKey(normalized) || map.containsKey(raw);
        }
        Class<?> filesClass = files.getClass();
        if (filesClass.isArray()) {
            int length = Array.getLength(files);
            for (int i = 0; i < length; i++) {
                Object candidate = Array.get(files, i);
                if (Objects.equals(candidate, normalized) || Objects.equals(candidate, raw)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int fileCharCode(Object code) {
        if (code instanceof Number number) {
            return number.intValue();
        }
        Double number = asNumber(code);
        return number == null ? 0 : number.intValue();
    }

    private static int javaLangStringIndex(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        Double number = asNumber(value);
        if (number == null) {
            throw new IllegalArgumentException("String index must be numeric: " + value);
        }
        return number.intValue();
    }

    private static Object[] javaLangStringFormatArguments(String format, Object[] values) {
        Object[] normalized = new Object[values.length];
        int valueIndex = 0;
        int normalizedIndex = 0;
        for (int i = 0; i < format.length(); i++) {
            if (format.charAt(i) != '%' || i + 1 >= format.length()) {
                continue;
            }
            i++;
            if (format.charAt(i) == '%') {
                continue;
            }
            while (i < format.length() && !isJavaLangStringFormatConversion(format.charAt(i))) {
                i++;
            }
            if (i >= format.length()) {
                break;
            }
            char conversion = Character.toLowerCase(format.charAt(i));
            if (conversion == 'n') {
                continue;
            }
            if (valueIndex >= values.length) {
                break;
            }
            normalized[normalizedIndex++] = normalizeJavaLangStringFormatArgument(conversion, values[valueIndex++]);
        }
        if (normalizedIndex == values.length) {
            return normalized;
        }
        return Arrays.copyOf(normalized, normalizedIndex);
    }

    private static boolean isJavaLangStringFormatConversion(char value) {
        return "bBhHsScCdoxXeEfgGaAtTn%".indexOf(value) >= 0;
    }

    private static Object normalizeJavaLangStringFormatArgument(char conversion, Object value) {
        return switch (conversion) {
            case 'c' -> {
                if (value instanceof Number number) {
                    yield (char) number.intValue();
                }
                String text = String.valueOf(value);
                yield text.isEmpty() ? '\0' : text.charAt(0);
            }
            case 'd', 'o', 'x' -> {
                Double number = asNumber(value);
                yield number == null ? 0L : number.longValue();
            }
            case 'e', 'f', 'g', 'a' -> {
                Double number = asNumber(value);
                yield number == null ? Double.NaN : number;
            }
            case 's' -> String.valueOf(value);
            default -> value;
        };
    }

    public static String __qin_string_replace__(String target, Object search, Object replacement) {
        return String.valueOf(JavaEsmString.invoke(
                target == null ? "null" : target,
                "replace",
                new Object[]{search, replacement}));
    }

    public static Object __qin_global__(Object name) {
        String globalName = String.valueOf(name);
        if (globalName.startsWith("__qesm_")) {
            return linkedModuleBinding(globalName, CALLER_CLASS_WALKER.getCallerClass().getClassLoader());
        }
        Object bound = GLOBAL_BINDINGS.get(globalName);
        if (bound != null) {
            return bound;
        }
        return switch (globalName) {
            case "globalThis", "global", "window", "self" -> GLOBAL_OBJECT;
            case "console" -> JavaEsmConsole.class;
            case "fs", "node:fs" -> NodeHostRuntime.fsNamespace();
            case "path", "node:path" -> NodeHostRuntime.pathNamespace();
            case "url", "node:url" -> NodeHostRuntime.urlNamespace();
            case "util", "node:util" -> NodeHostRuntime.utilNamespace();
            case "process", "node:process" -> NodeHostRuntime.processNamespace();
            case "module", "node:module" -> NodeHostRuntime.moduleNamespace();
            case "crypto", "node:crypto" -> NodeHostRuntime.cryptoNamespace();
            case "tty", "node:tty" -> NodeHostRuntime.ttyNamespace();
            case "diagnostics_channel", "node:diagnostics_channel" -> NodeHostRuntime.diagnosticsChannelNamespace();
            case "performance" -> JavaEsmPerformance.class;
            case "parseInt" -> methodHandle(JavaEsmGlobal.class, "parseInt", Object.class, Object.class);
            case "parseFloat" -> methodHandle(JavaEsmGlobal.class, "parseFloat", Object.class);
            case "isNaN" -> methodHandle(JavaEsmGlobal.class, "isNaN", Object.class);
            case "isFinite" -> methodHandle(JavaEsmGlobal.class, "isFinite", Object.class);
            case "__qin_builtin_constructor__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_builtin_constructor__", Object.class);
            case "__qin_binary__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_binary__", Object.class, Object.class, Object.class);
            case "__qin_collection_size__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_collection_size__", Object.class);
            case "__qin_collection_is_empty__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_collection_is_empty__", Object.class);
            case "__qin_collection_get__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_collection_get__", Object.class, Object.class);
            case "__qin_collection_contains__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_collection_contains__", Object.class, Object.class);
            case "__qin_java_pattern_regexp__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_pattern_regexp__", Object.class, Object.class);
            case "__qin_java_utf8_decode__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_utf8_decode__", Object.class);
            case "__qin_java_time_now__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_time_now__");
            case "__qin_java_time_from__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_time_from__", Object.class);
            case "__qin_java_time_format__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_time_format__", Object.class, Object.class);
            case "__qin_java_regex_pattern_compile__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_regex_pattern_compile__", Object.class, Object.class);
            case "__qin_java_regex_matcher__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_regex_matcher__", Object.class, Object.class);
            case "__qin_java_string_hash_code__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_string_hash_code__", Object.class);
            case "__qin_java_identity_hash_code__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_identity_hash_code__", Object.class);
            case "__qin_java_value_hash_code__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_value_hash_code__", Object.class);
            case "__qin_java_long_hash_code__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_long_hash_code__", Object.class);
            case "__qin_bound_method__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_bound_method__", Object.class, Object.class);
            case "__qin_java_values_equal__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_values_equal__", Object.class, Object.class);
            case "__qin_java_hash_key__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_hash_key__", Object.class);
            case "__qin_java_hash_key_equals__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_hash_key_equals__", Object.class, Object.class);
            case "__qin_subhuti_identity_rule_cache_id" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_subhuti_identity_rule_cache_id", Object.class);
            case "__qin_subhuti_value_rule_cache_id" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_subhuti_value_rule_cache_id", Object.class);
            case "__qin_subhuti_rule_cache_key" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_subhuti_rule_cache_key", Object.class);
            case "__qin_direct_method_function__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_direct_method_function__", Object.class, Object.class, Object.class);
            case "__qin_java_functional" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_functional", Object.class);
            case "__qin_java_new_array__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_java_new_array__", Object.class, Object.class);
            case "__qin_token_name_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_token_name_of__", Object.class);
            case "__qin_token_value_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_token_value_of__", Object.class);
            case "__qin_token_has_line_break_before__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_token_has_line_break_before__", Object.class);
            case "__qin_token_index_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_token_index_of__", Object.class);
            case "__qin_cst_name_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_cst_name_of__", Object.class);
            case "__qin_cst_value_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_cst_value_of__", Object.class);
            case "__qin_cst_children_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_cst_children_of__", Object.class);
            case "__qin_cst_loc_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_cst_loc_of__", Object.class);
            case "__qin_ast_type_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_ast_type_of__", Object.class);
            case "__qin_ast_body_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_ast_body_of__", Object.class);
            case "__qin_ast_expression_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_ast_expression_of__", Object.class);
            case "__qin_ast_name_of__" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_ast_name_of__", Object.class);
            case "__qin_init_enum_value" ->
                    methodHandle(JavaEsmGlobal.class, "__qin_init_enum_value", Object.class, Object.class, Object.class);
            case "globalthis" -> methodHandle(NodeHostRuntime.class, "globalThis");
            case "node:fs.default" -> NodeHostRuntime.fsNamespace();
            case "node:path.default" -> NodeHostRuntime.pathNamespace();
            case "node:crypto.default" -> NodeHostRuntime.cryptoNamespace();
            case "node:util.default" -> NodeHostRuntime.utilNamespace();
            case "node:module.default" -> NodeHostRuntime.moduleNamespace();
            case "node:tty.default" -> NodeHostRuntime.ttyNamespace();
            case "node:fs.readFileSync" -> methodHandle(NodeHostRuntime.class, "readFileSync", Object.class, Object.class);
            case "node:fs.existsSync" -> methodHandle(NodeHostRuntime.class, "existsSync", Object.class);
            case "node:fs.writeFileSync" -> methodHandle(NodeHostRuntime.class, "writeFileSync", Object.class, Object.class);
            case "node:fs.appendFileSync" -> methodHandle(NodeHostRuntime.class, "appendFileSync", Object.class, Object.class);
            case "node:fs.mkdirSync" -> methodHandle(NodeHostRuntime.class, "mkdirSync", Object.class);
            case "node:fs.createWriteStream" -> methodHandle(NodeHostRuntime.class, "createWriteStream", Object.class);
            case "node:path.dirname" -> methodHandle(NodeHostRuntime.class, "dirname", Object.class);
            case "node:path.relative" -> methodHandle(NodeHostRuntime.class, "relative", Object.class, Object.class);
            case "node:path.join" -> methodHandle(NodeHostRuntime.class, "join", Object[].class);
            case "node:path.resolve" -> methodHandle(NodeHostRuntime.class, "resolve", Object[].class);
            case "node:url.fileURLToPath" -> methodHandle(NodeHostRuntime.class, "fileURLToPath", Object.class);
            case "node:module.createRequire" -> methodHandle(NodeHostRuntime.class, "createRequire", Object.class);
            case "node:crypto.hash" -> methodHandle(NodeHostRuntime.class, "hash", Object.class, Object.class, Object.class);
            case "node:tty.isatty" -> methodHandle(NodeHostRuntime.class, "isatty", Object.class);
            case "node:util.deprecate" -> methodHandle(NodeHostRuntime.class, "deprecate", Object.class, Object.class);
            case "node:util.formatWithOptions" -> methodHandle(NodeHostRuntime.class, "formatWithOptions", Object.class, Object[].class);
            case "node:util.inspect" -> methodHandle(NodeHostRuntime.class, "inspect", Object.class);
            case "node:process.cwd" -> methodHandle(NodeHostRuntime.class, "cwd");
            case "node:diagnostics_channel.channel" -> methodHandle(NodeHostRuntime.class, "channel", Object.class);
            case "node:diagnostics_channel.tracingChannel" -> methodHandle(NodeHostRuntime.class, "tracingChannel", Object.class);
            case "qin.WebRoot", "WebRoot" -> new NativeFunction("qin.WebRoot", args -> qinWebRootDecorator(args));
            case "qin.Frontend", "Frontend" -> new NativeFunction("qin.Frontend", args -> qinMarkerDecorator("frontend", args));
            case "qin.Backend", "Backend" -> new NativeFunction("qin.Backend", args -> qinMarkerDecorator("backend", args));
            case "qin.Controller", "Controller",
                    "qin.RestController", "RestController" -> new NativeFunction("qin.Controller", args -> qinControllerDecorator(args));
            case "qin.RequestMapping", "RequestMapping" -> new NativeFunction("qin.RequestMapping", args -> qinRequestMappingDecorator(args));
            case "qin.GetMapping", "GetMapping" -> new NativeFunction("qin.GetMapping", args -> qinRouteDecorator("GET", args));
            case "qin.PostMapping", "PostMapping" -> new NativeFunction("qin.PostMapping", args -> qinRouteDecorator("POST", args));
            case "qin.DeleteMapping", "DeleteMapping" -> new NativeFunction("qin.DeleteMapping", args -> qinRouteDecorator("DELETE", args));
            // The current linked-source emitter lowers host named imports to bare global lookups.
            // Keep these aliases until host import lowering preserves module-qualified names.
            case "createRequire" -> methodHandle(NodeHostRuntime.class, "createRequire", Object.class);
            case "readFileSync" -> methodHandle(NodeHostRuntime.class, "readFileSync", Object.class, Object.class);
            case "existsSync" -> methodHandle(NodeHostRuntime.class, "existsSync", Object.class);
            case "writeFileSync" -> methodHandle(NodeHostRuntime.class, "writeFileSync", Object.class, Object.class);
            case "appendFileSync" -> methodHandle(NodeHostRuntime.class, "appendFileSync", Object.class, Object.class);
            case "mkdirSync" -> methodHandle(NodeHostRuntime.class, "mkdirSync", Object.class);
            case "createWriteStream" -> methodHandle(NodeHostRuntime.class, "createWriteStream", Object.class);
            case "dirname" -> methodHandle(NodeHostRuntime.class, "dirname", Object.class);
            case "relative" -> methodHandle(NodeHostRuntime.class, "relative", Object.class, Object.class);
            case "join" -> methodHandle(NodeHostRuntime.class, "join", Object[].class);
            case "resolve" -> methodHandle(NodeHostRuntime.class, "resolve", Object[].class);
            case "fileURLToPath" -> methodHandle(NodeHostRuntime.class, "fileURLToPath", Object.class);
            case "hash" -> methodHandle(NodeHostRuntime.class, "hash", Object.class, Object.class, Object.class);
            case "isatty" -> methodHandle(NodeHostRuntime.class, "isatty", Object.class);
            case "deprecate" -> methodHandle(NodeHostRuntime.class, "deprecate", Object.class, Object.class);
            case "formatWithOptions" -> methodHandle(NodeHostRuntime.class, "formatWithOptions", Object.class, Object[].class);
            case "inspect" -> methodHandle(NodeHostRuntime.class, "inspect", Object.class);
            case "cwd" -> methodHandle(NodeHostRuntime.class, "cwd");
            case "channel" -> methodHandle(NodeHostRuntime.class, "channel", Object.class);
            case "tracingChannel" -> methodHandle(NodeHostRuntime.class, "tracingChannel", Object.class);
            case "Math", "JSON", "Number", "Object", "Array", "Map", "Set", "Proxy", "Promise", "Symbol",
                    "WeakMap", "WeakSet", "Date", "String", "Boolean",
                    "Uint8Array", "Uint16Array", "Uint32Array", "TextDecoder", "URLSearchParams",
                    "RegExp", "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError" -> globalName;
            case "Infinity" -> Double.POSITIVE_INFINITY;
            case "NaN" -> Double.NaN;
            case "undefined" -> null;
            default -> {
                yield tryResolveGlobalClass(globalName);
            }
        };
    }

    private static Object tryResolveGlobalClass(String globalName) {
        ClassLoader callerLoader = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                .walk(frames -> frames
                        .map(StackWalker.StackFrame::getDeclaringClass)
                        .filter(clazz -> clazz != JavaEsmGlobal.class)
                        .map(Class::getClassLoader)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null));
        if (callerLoader != null) {
            try {
                return Class.forName(globalName, false, callerLoader);
            } catch (ClassNotFoundException ignored) {
                // Fall through.
            }
        }
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) {
            try {
                return Class.forName(globalName, false, contextLoader);
            } catch (ClassNotFoundException ignored) {
                // Fall through.
            }
        }
        try {
            return Class.forName(globalName);
        } catch (ClassNotFoundException ignored) {
            return null;
        }
    }

    private static Object qinWebRootDecorator(Object[] args) {
        String path = args.length == 0 || args[0] == null ? "" : String.valueOf(args[0]);
        return new NativeFunction("qin.WebRoot.decorator", decoratorArgs -> {
            if (decoratorArgs.length > 0) {
                __qin_member_set__(decoratorArgs[0], "__qinWebRoot", path);
            }
            return null;
        });
    }

    private static Object qinMarkerDecorator(String marker, Object[] args) {
        return new NativeFunction("qin." + marker + ".decorator", decoratorArgs -> {
            if (decoratorArgs.length > 0) {
                __qin_member_set__(decoratorArgs[0], "__qinTarget", marker);
            }
            return null;
        });
    }

    private static Object qinControllerDecorator(Object[] args) {
        if (args.length > 0 && args[0] != null) {
            __qin_member_set__(args[0], "__qinWebController", true);
            return args[0];
        }
        return new NativeFunction("qin.Controller.decorator", decoratorArgs -> {
            if (decoratorArgs.length > 0) {
                __qin_member_set__(decoratorArgs[0], "__qinWebController", true);
            }
            return null;
        });
    }

    private static Object qinRequestMappingDecorator(Object[] args) {
        String path = args.length == 0 || args[0] == null ? "" : String.valueOf(args[0]);
        return new NativeFunction("qin.RequestMapping.decorator", decoratorArgs -> {
            if (decoratorArgs.length > 0) {
                __qin_member_set__(decoratorArgs[0], "basePath", path);
            }
            return null;
        });
    }

    private static Object qinRouteDecorator(String method, Object[] args) {
        String path = args.length == 0 || args[0] == null ? "" : String.valueOf(args[0]);
        return new NativeFunction("qin." + method + "Mapping.decorator", decoratorArgs -> {
            if (decoratorArgs.length > 1) {
                Object target = decoratorArgs[0];
                Object propertyKey = decoratorArgs[1];
                Object routesValue = __qin_member_get__(target, "__qinWebRoutes");
                List<Object> routes;
                if (routesValue instanceof List<?> existing) {
                    routes = new ArrayList<>(existing);
                } else {
                    routes = new ArrayList<>();
                }
                Map<String, Object> route = new LinkedHashMap<>();
                route.put("method", method);
                route.put("path", path);
                route.put("handler", String.valueOf(propertyKey));
                routes.add(route);
                __qin_member_set__(target, "__qinWebRoutes", routes);
            }
            return decoratorArgs.length > 2 ? decoratorArgs[2] : null;
        });
    }

    public static Object __qin_register_js_import__(Object localName, Object moduleName, Object importedName) {
        String local = String.valueOf(localName);
        String module = String.valueOf(moduleName);
        String imported = String.valueOf(importedName);
        if (local.isBlank()) {
            return null;
        }
        Object value = resolveRuntimeJsImport(module, imported);
        GLOBAL_BINDINGS.put(local, value);
        if (!HOST_GLOBAL_OBJECT_BUILTINS.contains(local)) {
            GLOBAL_OBJECT.put(local, value);
        }
        return value;
    }

    public static Object __qin_bind_global__(Object name, Object value) {
        String key = String.valueOf(name);
        GLOBAL_BINDINGS.put(key, value);
        if (!HOST_GLOBAL_OBJECT_BUILTINS.contains(key)) {
            GLOBAL_OBJECT.put(key, value);
        }
        return value;
    }

    public static Object __qin_declare_global__(Object name) {
        String key = String.valueOf(name);
        GLOBAL_BINDINGS.putIfAbsent(key, null);
        GLOBAL_OBJECT.putIfAbsent(key, null);
        return null;
    }

    public static Object __qin_bind_module_ref__(Object name, Object fieldName) {
        String key = String.valueOf(name);
        String field = String.valueOf(fieldName);
        Class<?> callerClass = CALLER_CLASS_WALKER.getCallerClass();
        ModuleFieldRef ref = new ModuleFieldRef(callerClass, field);
        MODULE_REFS.computeIfAbsent(key, ignored -> Collections.synchronizedList(new ArrayList<>()))
                .add(ref);
        MODULE_REFS_BY_FIELD.computeIfAbsent(new ModuleFieldKey(callerClass, field),
                        ignored -> Collections.synchronizedList(new ArrayList<>()))
                .add(ref);
        MODULE_REFS_BY_SERIALIZED_FIELD.computeIfAbsent(new SerializedModuleFieldKey(callerClass.getName(), field),
                        ignored -> Collections.synchronizedList(new ArrayList<>()))
                .add(ref);
        return null;
    }

    public static Object __qin_ref_descriptor__(Object name, Object fieldName) {
        Class<?> callerClass = CALLER_CLASS_WALKER.getCallerClass();
        LinkedHashMap<String, Object> descriptor = new LinkedHashMap<>();
        descriptor.put("__qin_ref_name", name);
        descriptor.put("__qin_ref_owner", callerClass.getName());
        descriptor.put("__qin_ref_field", String.valueOf(fieldName));
        descriptor.put("__qin_ref", new ModuleFieldRef(callerClass, String.valueOf(fieldName)));
        return descriptor;
    }

    public static Object __qin_mark_module_ref_initialized__(Object name, Object fieldName) {
        String field = String.valueOf(fieldName);
        Class<?> callerClass = CALLER_CLASS_WALKER.getCallerClass();
        List<ModuleFieldRef> refs = MODULE_REFS_BY_FIELD.get(new ModuleFieldKey(callerClass, field));
        if (refs != null) {
            synchronized (refs) {
                for (ModuleFieldRef ref : refs) {
                    ref.markInitialized();
                }
            }
        }
        return null;
    }

    public static Object __qin_module_ref_get__(Object name) {
        ClassLoader callerLoader = CALLER_CLASS_WALKER.getCallerClass().getClassLoader();
        Object value = resolveModuleReference(name, callerLoader);
        if (value == UNRESOLVED_MODULE_REF && callerLoader == JavaEsmGlobal.class.getClassLoader()) {
            value = resolveModuleReference(name);
        }
        if (value != UNRESOLVED_MODULE_REF) {
            return unwrapExportSlotValue(value);
        }
        Object global = __qin_global__(name);
        if (global != null) {
            return unwrapExportSlotValue(global);
        }
        throw new IllegalStateException("Unresolved module reference: " + name);
    }

    private static Object resolveRuntimeJsImport(String moduleName, String importedName) {
        if (moduleName == null || moduleName.isBlank()) {
            throw new IllegalArgumentException("Runtime JS import module cannot be empty");
        }
        String imported = importedName == null ? "" : importedName;
        if ("*".equals(imported) || imported.isBlank()) {
            Object namespace = __qin_global__(moduleName);
            if (namespace == null) {
                throw new IllegalArgumentException("Unsupported runtime JS import namespace: " + moduleName);
            }
            return namespace;
        }
        if ("default".equals(imported)) {
            Object defaultValue = __qin_global__(moduleName + ".default");
            if (defaultValue != null) {
                return defaultValue;
            }
        }
        Object value = __qin_global__(moduleName + "." + imported);
        if (value == null && "node:diagnostics_channel".equals(moduleName)) {
            throw new IllegalArgumentException("Unsupported node:diagnostics_channel import: " + imported);
        }
        if (value == null) {
            throw new IllegalArgumentException("Unsupported runtime JS import: " + moduleName + "." + imported);
        }
        return value;
    }


    public static Object __qin_assign__(Object name, Object value) {
        String key = String.valueOf(name);
        if (assignModuleReference(key, value, CALLER_CLASS_WALKER.getCallerClass().getClassLoader())
                || GLOBAL_BINDINGS.containsKey(key)
                || GLOBAL_OBJECT.containsKey(key)) {
            GLOBAL_BINDINGS.put(key, value);
            GLOBAL_OBJECT.put(key, value);
            return value;
        }
        throw new IllegalArgumentException("Unknown assignment target: " + key);
    }

    public static Object __qin_export_slot__() {
        return new ExportSlot();
    }

    public static Object __qin_export_init__(Object slot, Object value) {
        if (slot instanceof ExportSlot exportSlot) {
            exportSlot.value = value;
        }
        return value;
    }

    public static Object __qin_export_get__(Object slot) {
        if (slot instanceof ExportSlot exportSlot) {
            return exportSlot.value;
        }
        return null;
    }

    public static Object __qin_static_export_member_get__(String slotName, String propertyName) {
        if (slotName == null
                || !slotName.startsWith("__qesm_m")
                || !slotName.contains("_e_")
                || propertyName == null
                || propertyName.isBlank()) {
            throw new IllegalArgumentException(
                    "Static export member access requires a generated ESM slot and fixed property name");
        }
        Object exported = __qin_export_get__(linkedModuleBinding(slotName,
                CALLER_CLASS_WALKER.getCallerClass().getClassLoader()));
        if (!(exported instanceof Map<?, ?> map)) {
            throw new IllegalStateException(
                    "Static export slot does not contain a Qin object literal: " + slotName);
        }
        return map.get(propertyName);
    }

    private static Object linkedModuleBinding(String name, ClassLoader loader) {
        // A generated declaration may still run while a newer generation is being initialized.
        Object binding = resolveModuleReference(name, loader);
        return binding == UNRESOLVED_MODULE_REF ? GLOBAL_BINDINGS.get(name) : binding;
    }

    public static Object __qin_value__(Object value) {
        return unwrapExportSlotValue(value);
    }

    public static Object __qin_call__(Object callable) {
        return callAny(callable);
    }

    public static Object __qin_call__(Object callable, Object arg0) {
        return callAny(callable, arg0);
    }

    public static Object __qin_call__(Object callable, Object arg0, Object arg1) {
        return callAny(callable, arg0, arg1);
    }

    public static Object __qin_call__(Object callable, Object arg0, Object arg1, Object arg2) {
        return callAny(callable, arg0, arg1, arg2);
    }

    public static Object __qin_call__(Object callable, Object arg0, Object arg1, Object arg2, Object arg3) {
        return callAny(callable, arg0, arg1, arg2, arg3);
    }

    public static Object __qin_call_array__(Object callable, Object[] args) {
        return callAny(callable, args);
    }

    public static Object __qin_call_method__(Object target, Object methodName) {
        return callMethod(target, methodName);
    }

    public static Object __qin_call_method__(Object target, Object methodName, Object arg0) {
        return callMethod(target, methodName, arg0);
    }

    public static Object __qin_call_method__(Object target, Object methodName, Object arg0, Object arg1) {
        return callMethod(target, methodName, arg0, arg1);
    }

    public static Object __qin_call_method__(Object target, Object methodName, Object arg0, Object arg1, Object arg2) {
        return callMethod(target, methodName, arg0, arg1, arg2);
    }

    public static Object __qin_call_method__(
            Object target,
            Object methodName,
            Object arg0,
            Object arg1,
            Object arg2,
            Object arg3) {
        return callMethod(target, methodName, arg0, arg1, arg2, arg3);
    }

    public static Object __qin_call_method_array__(Object target, Object methodName, Object[] args) {
        return callMethod(target, methodName, args);
    }

    public static Object __qin_optional_call_method__(Object target, Object methodName) {
        return optionalCallMethod(target, methodName);
    }

    public static Object __qin_optional_call_method__(Object target, Object methodName, Object arg0) {
        return optionalCallMethod(target, methodName, arg0);
    }

    public static Object __qin_optional_call_method__(Object target, Object methodName, Object arg0, Object arg1) {
        return optionalCallMethod(target, methodName, arg0, arg1);
    }

    public static Object __qin_optional_call_method__(
            Object target,
            Object methodName,
            Object arg0,
            Object arg1,
            Object arg2) {
        return optionalCallMethod(target, methodName, arg0, arg1, arg2);
    }

    public static Object __qin_optional_call_method__(
            Object target,
            Object methodName,
            Object arg0,
            Object arg1,
            Object arg2,
            Object arg3) {
        return optionalCallMethod(target, methodName, arg0, arg1, arg2, arg3);
    }

    public static Object __qin_optional_call_method_array__(Object target, Object methodName, Object[] args) {
        return optionalCallMethod(target, methodName, args);
    }

    public static Object __qin_init_enum_value(Object value, Object name, Object ordinal) {
        __qin_member_set__(value, "__qinEnumName", name == null ? "" : String.valueOf(name));
        __qin_member_set__(value, "__qinEnumOrdinal", ordinal);
        GENERATED_ENUM_METADATA.put(value, new GeneratedEnumMetadata(name == null ? "" : String.valueOf(name), ordinal));
        if (value instanceof InterpretedInstance) {
            return value;
        }
        String key = String.valueOf(name) + "::" + String.valueOf(ordinal);
        Object existing = GENERATED_ENUM_VALUE_CANONICALS
                .computeIfAbsent(value.getClass(), ignored -> new ConcurrentHashMap<>())
                .putIfAbsent(key, value);
        return existing == null ? value : existing;
    }

    public static String __qin_enum_name__(Object value) {
        if (value instanceof Enum<?> enumValue) {
            return enumValue.name();
        }
        GeneratedEnumMetadata metadata = GENERATED_ENUM_METADATA.get(value);
        if (metadata == null) {
            throw new IllegalArgumentException("Missing generated enum metadata for name(): " + value);
        }
        return metadata.name();
    }

    public static double __qin_enum_ordinal__(Object value) {
        if (value instanceof Enum<?> enumValue) {
            return enumValue.ordinal();
        }
        GeneratedEnumMetadata metadata = GENERATED_ENUM_METADATA.get(value);
        if (metadata == null) {
            throw new IllegalArgumentException("Missing generated enum metadata for ordinal(): " + value);
        }
        Double ordinal = asNumber(metadata.ordinal());
        if (ordinal == null) {
            throw new IllegalArgumentException("Generated enum ordinal is not numeric: " + metadata.ordinal());
        }
        return ordinal;
    }

    public static Object __qin_enum_value_of__(Object enumClass, Object name) {
        if (!(enumClass instanceof Class<?> ownerClass)) {
            throw new IllegalArgumentException("Enum valueOf target must be a Class: " + enumClass);
        }
        String expectedName = String.valueOf(name);
        if (ownerClass.isEnum()) {
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object value = Enum.valueOf((Class) ownerClass, expectedName);
            return value;
        }
        for (Field field : ownerClass.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            try {
                if (!field.canAccess(null)) {
                    field.setAccessible(true);
                }
                Object candidate = field.get(null);
                if (candidate != null
                        && Objects.equals(__qin_member_get__(candidate, "__qinEnumName"), expectedName)) {
                    return candidate;
                }
            } catch (ReflectiveOperationException error) {
                throw new IllegalArgumentException(
                        "Cannot inspect generated enum field: " + ownerClass.getName() + "." + field.getName(),
                        error);
            }
        }
        throw new IllegalArgumentException("Unknown generated enum value: " + ownerClass.getName() + "." + expectedName);
    }

    public static Object[] __qin_enum_values__(Object enumClass) {
        if (!(enumClass instanceof Class<?> ownerClass)) {
            throw new IllegalArgumentException("Enum values target must be a Class: " + enumClass);
        }
        if (ownerClass.isEnum()) {
            return ownerClass.getEnumConstants();
        }
        List<Object> values = new ArrayList<>();
        for (Field field : ownerClass.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            try {
                if (!field.canAccess(null)) {
                    field.setAccessible(true);
                }
                Object candidate = field.get(null);
                Object ordinal = candidate == null ? null : __qin_member_get__(candidate, "__qinEnumOrdinal");
                if (ordinal instanceof Number) {
                    values.add(candidate);
                }
            } catch (ReflectiveOperationException error) {
                throw new IllegalArgumentException(
                        "Cannot inspect generated enum field: " + ownerClass.getName() + "." + field.getName(),
                        error);
            }
        }
        values.sort((left, right) -> Double.compare(
                ((Number) __qin_member_get__(left, "__qinEnumOrdinal")).doubleValue(),
                ((Number) __qin_member_get__(right, "__qinEnumOrdinal")).doubleValue()));
        return values.toArray();
    }

    public static double __qin_number__(Object value) {
        return toJsNumber(value);
    }

    public static Object __qin_binary__(Object operator, Object left, Object right) {
        String op = String.valueOf(operator);
        Double leftNumber = asNumber(left);
        Double rightNumber = asNumber(right);
        return switch (op) {
            case "+" -> left instanceof String || right instanceof String
                    ? jsString(left) + jsString(right)
                    : toJsNumber(left) + toJsNumber(right);
            case "-" -> jsNumericOperand(left) - jsNumericOperand(right);
            case "*" -> jsNumericOperand(left) * jsNumericOperand(right);
            case "/" -> jsNumericOperand(left) / jsNumericOperand(right);
            case "%" -> jsNumericOperand(left) % jsNumericOperand(right);
            case "**" -> Math.pow(jsNumericOperand(left), jsNumericOperand(right));
            case "|" -> (double) (toInt32(left) | toInt32(right));
            case "&" -> (double) (toInt32(left) & toInt32(right));
            case "^" -> (double) (toInt32(left) ^ toInt32(right));
            case "<<" -> (double) (toInt32(left) << (toInt32(right) & 0x1f));
            case ">>" -> (double) (toInt32(left) >> (toInt32(right) & 0x1f));
            case ">>>" -> (double) Integer.toUnsignedLong(toInt32(left) >>> (toInt32(right) & 0x1f));
            case "==" -> looseEquals(left, right);
            case "!=" -> !looseEquals(left, right);
            case "===" -> strictEquals(left, right);
            case "!==" -> !strictEquals(left, right);
            case "<" -> jsRelationalCompare(op, left, right);
            case "<=" -> jsRelationalCompare(op, left, right);
            case ">" -> jsRelationalCompare(op, left, right);
            case ">=" -> jsRelationalCompare(op, left, right);
            case "in" -> jsIn(left, right);
            case "instanceof" -> jsInstanceOf(left, right);
            default -> throw new IllegalArgumentException("Unsupported binary operator: " + op);
        };
    }

    public static Object __qin_instanceof__(Object value, Object constructor) {
        return jsInstanceOf(value, constructor);
    }

    public static boolean __qin_structural_object__(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof InterpretedInstance interpretedInstance) {
            return isStructuralParamsInterpretedInstance(interpretedInstance);
        }
        return value instanceof Map<?, ?>;
    }

    private static boolean jsInstanceOf(Object value, Object constructor) {
        if (constructor == null) {
            traceInstanceOfFailure(value, constructor);
            throw new IllegalArgumentException("Right-hand side of 'instanceof' is not callable");
        }
        constructor = unwrapExportSlotValue(constructor);
        if (constructor instanceof String builtinName) {
            Boolean generatedJavaSdkAliasInstance = generatedJavaSdkAliasInstanceOf(value, builtinName);
            if (generatedJavaSdkAliasInstance != null) {
                return generatedJavaSdkAliasInstance;
            }
            return jsBuiltinInstanceOf(value, builtinName);
        }
        if (constructor instanceof InterpretedFunction interpretedFunction) {
            if (isSubhutiMatchTokenClassName(interpretedFunction.classDebugName())
                    && isSubhutiMatchTokenShapeObject(value)) {
                return true;
            }
            if (value instanceof JavaRuntimeThrowable throwable) {
                return throwable.isInstanceOf(interpretedFunction.classDebugName());
            }
            if (value instanceof QinRuntimeObject runtimeObject
                    && runtimeObject.isGeneratedClassInstance(interpretedFunction.classDebugName())) {
                return true;
            }
            Boolean generatedJavaSdkAliasInstance = generatedJavaSdkAliasInstanceOf(
                    value,
                    interpretedFunction.classDebugName());
            if (generatedJavaSdkAliasInstance != null) {
                return generatedJavaSdkAliasInstance;
            }
            Object prototype = interpretedFunction.get("prototype");
            return value instanceof InterpretedInstance instance && instance.hasPrototypeObject(prototype);
        }
        if (constructor instanceof Class<?> clazz) {
            if (value != null && clazz.isInstance(value)) {
                return true;
            }
            if (isSubhutiMatchTokenType(clazz) && isSubhutiMatchTokenShapeObject(value)) {
                return true;
            }
            Boolean generatedJavaSdkAliasInstance = generatedJavaSdkAliasInstanceOf(value, clazz);
            if (generatedJavaSdkAliasInstance != null) {
                return generatedJavaSdkAliasInstance;
            }
            return false;
        }
        if (constructor instanceof NativeFunction || constructor instanceof QinCallable || constructor instanceof Method) {
            return false;
        }
        traceInstanceOfFailure(value, constructor);
        throw new IllegalArgumentException("Right-hand side of 'instanceof' is not callable: "
                + simpleName(constructor));
    }

    private static void traceInstanceOfFailure(Object value, Object constructor) {
        if (!Boolean.getBoolean("qin.instanceof.trace")) {
            return;
        }
        System.err.println("[JavaEsmGlobal] instanceof RHS is not callable"
                + " value=" + summarizeRuntimeValue(value)
                + " constructor=" + summarizeRuntimeValue(constructor)
                + " constructorType=" + simpleName(constructor)
                + " stack=" + runtimeStackHint());
    }

    private static boolean jsBuiltinInstanceOf(Object value, String builtinName) {
        return switch (builtinName) {
            case "Object" -> isObjectLike(value);
            case "Array" -> value instanceof List<?> || value instanceof JavaEsmArrayObject
                    || value != null && value.getClass().isArray();
            case "Map", "WeakMap" -> value instanceof JavaEsmMapObject;
            case "Set", "WeakSet" -> value instanceof JavaEsmSetObject;
            case "RegExp" -> value instanceof JavaEsmRegExp;
            case "Date" -> value instanceof JavaEsmDate;
            case "URLSearchParams" -> value instanceof JavaEsmUrlSearchParams;
            case "Uint8Array", "Uint16Array", "Uint32Array" -> value instanceof JavaEsmTypedArray;
            case "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError" ->
                    isErrorObjectInstance(value, builtinName);
            default -> false;
        };
    }

    private static Boolean generatedJavaSdkAliasInstanceOf(Object value, Class<?> constructorClass) {
        if (constructorClass == null) {
            return null;
        }
        return generatedJavaSdkAliasInstanceOf(value, constructorClass.getSimpleName());
    }

    private static Boolean generatedJavaSdkAliasInstanceOf(Object value, String constructorSimpleName) {
        String aliasName = generatedJavaSdkAliasName(constructorSimpleName);
        if (aliasName == null) {
            return null;
        }
        String valueClassAliasName = generatedJavaSdkAliasName(value == null ? null : value.getClass().getSimpleName());
        if (aliasName.equals(valueClassAliasName)) {
            return Boolean.TRUE;
        }
        if (isGeneratedJavaSetAliasName(aliasName) && isGeneratedJavaSetLikeRuntimeObject(value)) {
            return Boolean.TRUE;
        }
        if (value instanceof InterpretedInstance interpretedInstance) {
            if (interpretedInstance.constructorFunction instanceof InterpretedFunction function) {
                String valueAliasName = generatedJavaSdkAliasName(function.classDebugName());
                if (aliasName.equals(valueAliasName)) {
                    return Boolean.TRUE;
                }
            }
            if (isGeneratedJavaSetAliasName(aliasName) && isGeneratedJavaSetLike(interpretedInstance)) {
                return Boolean.TRUE;
            }
            return null;
        }
        return switch (aliasName) {
            case "__QinJavaUtilArrayList", "__QinJavaUtilUnmodifiableList" -> value instanceof List<?>;
            case "__QinJavaUtilHashSet", "__QinJavaUtilTreeSet", "__QinJavaUtilUnmodifiableSet" ->
                    value instanceof Set<?>;
            case "__QinJavaUtilHashMap", "__QinJavaUtilLinkedHashMap", "__QinJavaUtilIdentityHashMap",
                    "__QinJavaUtilUnmodifiableMap" -> value instanceof Map<?, ?>;
            case "__QinJavaUtilArrayDeque" -> value instanceof ArrayDeque<?>;
            default -> null;
        };
    }

    private static String generatedJavaSdkAliasName(String constructorName) {
        if (constructorName == null) {
            return null;
        }
        String[] aliases = {
                "__QinJavaUtilArrayList",
                "__QinJavaUtilUnmodifiableList",
                "__QinJavaUtilHashSet",
                "__QinJavaUtilTreeSet",
                "__QinJavaUtilUnmodifiableSet",
                "__QinJavaUtilHashMap",
                "__QinJavaUtilLinkedHashMap",
                "__QinJavaUtilIdentityHashMap",
                "__QinJavaUtilUnmodifiableMap",
                "__QinJavaUtilArrayDeque"
        };
        for (String alias : aliases) {
            if (constructorName.equals(alias) || constructorName.endsWith(alias)) {
                return alias;
            }
        }
        return null;
    }

    private static boolean isGeneratedJavaSetAliasName(String aliasName) {
        return "__QinJavaUtilHashSet".equals(aliasName)
                || "__QinJavaUtilTreeSet".equals(aliasName)
                || "__QinJavaUtilUnmodifiableSet".equals(aliasName);
    }

    private static boolean isGeneratedJavaSetLikeRuntimeObject(Object value) {
        if (!(value instanceof QinRuntimeObject runtimeObject)) {
            return false;
        }
        return runtimeObject.has("contains")
                && runtimeObject.has("size")
                && runtimeObject.has("isEmpty")
                && runtimeObject.has("toArray");
    }

    private static boolean isGeneratedJavaSetLike(InterpretedInstance interpretedInstance) {
        return interpretedInstance.methods.containsKey("contains")
                && interpretedInstance.methods.containsKey("size")
                && interpretedInstance.methods.containsKey("isEmpty")
                && interpretedInstance.methods.containsKey("toArray");
    }

    private static boolean isErrorObjectInstance(Object value, String constructorName) {
        if (!(value instanceof Map<?, ?> rawMap)) {
            return false;
        }
        Object rawName = rawMap.get("name");
        if (!(rawName instanceof String errorName) || !ERROR_CONSTRUCTORS.contains(errorName)) {
            return false;
        }
        return "Error".equals(constructorName) || constructorName.equals(errorName);
    }

    private static boolean jsIn(Object property, Object target) {
        if (target == null) {
            throw new IllegalArgumentException("Right-hand side of 'in' cannot be null");
        }
        String key = propertyKey(property);
        if (target instanceof QinRuntimeObject runtimeObject) {
            return runtimeObject.has(property);
        }
        if (target instanceof Map<?, ?> map) {
            Map<String, Object> cast = castMap(map);
            return cast.containsKey(key) && !isRuntimeHiddenObjectKey(key)
                    || mapPrototypeChainHas(cast, key);
        }
        if (target instanceof JavaEsmMapObject mapObject) {
            return mapObject.has(property);
        }
        if (target instanceof List<?> list) {
            if ("length".equals(key)) {
                return true;
            }
            int index = toIndex(property);
            return index >= 0 && index < list.size();
        }
        if (target.getClass().isArray()) {
            if ("length".equals(key)) {
                return true;
            }
            int index = toIndex(property);
            return index >= 0 && index < Array.getLength(target);
        }
        if (tryReadField(target, key) != null) {
            return true;
        }
        Class<?> ownerClass = target instanceof Class<?> clazz ? clazz : target.getClass();
        return findCompatibleMethod(ownerClass, key, 0, target instanceof Class<?>) != null;
    }

    private static boolean strictEquals(Object left, Object right) {
        if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
            return !isFloatingNaN(leftNumber) && !isFloatingNaN(rightNumber)
                    && sameValueZero(leftNumber, rightNumber);
        }
        if (generatedJavaEnumValueEquals(left, right)) {
            return true;
        }
        return sameValueZero(left, right);
    }

    private static boolean jsRelationalCompare(String operator, Object left, Object right) {
        if (left instanceof CharSequence leftText && right instanceof CharSequence rightText) {
            int compared = leftText.toString().compareTo(rightText.toString());
            return switch (operator) {
                case "<" -> compared < 0;
                case "<=" -> compared <= 0;
                case ">" -> compared > 0;
                case ">=" -> compared >= 0;
                default -> throw new IllegalArgumentException("Unsupported relational operator: " + operator);
            };
        }
        double leftNumber = toRelationalNumber(left);
        double rightNumber = toRelationalNumber(right);
        if (Double.isNaN(leftNumber) || Double.isNaN(rightNumber)) {
            return false;
        }
        return switch (operator) {
            case "<" -> leftNumber < rightNumber;
            case "<=" -> leftNumber <= rightNumber;
            case ">" -> leftNumber > rightNumber;
            case ">=" -> leftNumber >= rightNumber;
            default -> throw new IllegalArgumentException("Unsupported relational operator: " + operator);
        };
    }

    private static double toRelationalNumber(Object value) {
        if (value instanceof Boolean bool) {
            return bool ? 1.0d : 0.0d;
        }
        Double number = asNumber(value);
        return number == null ? Double.NaN : number;
    }

    public static Object __qin_logical__(Object operator, Object left, Object right) {
        String op = String.valueOf(operator);
        return switch (op) {
            case "&&" -> truthy(left) ? right : left;
            case "||" -> truthy(left) ? left : right;
            case "??" -> left != null ? left : right;
            default -> throw new IllegalArgumentException("Unsupported logical operator: " + op);
        };
    }

    public static Object __qin_unary__(Object operator, Object argument) {
        String op = String.valueOf(operator);
        return switch (op) {
            case "!" -> !truthy(argument);
            case "+" -> toJsNumber(argument);
            case "-" -> -toJsNumber(argument);
            case "~" -> (double) ~toInt32(argument);
            case "typeof" -> typeOf(argument);
            case "void" -> null;
            default -> throw new IllegalArgumentException("Unsupported unary operator: " + op);
        };
    }

    public static Object __qin_conditional__(Object test, Object consequent, Object alternate) {
        return truthy(test) ? consequent : alternate;
    }

    public static boolean __qin_truthy__(Object value) {
        return truthy(value);
    }

    public static Object __qin_object_rest__(Object target, Object consumedKeys) {
        Set<String> excluded = new LinkedHashSet<>();
        for (Object key : (List<?>) consumedKeys) excluded.add(propertyKey(key));
        return objectPatternRest(target, excluded);
    }

    private static Map<String, Object> objectPatternRest(Object target, Set<String> excluded) {
        Object value = unwrapExportSlotValue(target);
        Map<String, Object> own = switch (value) {
            case Map<?, ?> map -> castMap(map);
            case InterpretedInstance instance -> instance.ownEnumerableProperties();
            case null -> Map.of();
            default -> value.getClass().isRecord() ? javaRecordEntries(value) : Map.of();
        };
        Map<String, Object> rest = new LinkedHashMap<>();
        own.forEach((key, member) -> {
            if (!excluded.contains(key)) {
                rest.put(key, member instanceof AccessorProperty ? __qin_member_get__(value, key) : member);
            }
        });
        return rest;
    }

    public static Object __qin_member_get__(Object target, Object property) {
        target = unwrapExportSlotValue(target);
        if (target == null) {
            return null;
        }
        if (target instanceof String builtinName) {
            Object value = tryReadBuiltinNamespaceMember(builtinName, property);
            if (value != BUILTIN_MISS) {
                return value;
            }
        }
        if (target instanceof QinRuntimeObject runtimeObject) {
            return normalizeRuntimeMemberValue(runtimeObject.get(property));
        }
        if (target instanceof CharSequence text) {
            return JavaEsmString.memberGet(text, property);
        }
        if (target instanceof JavaEsmRegExp regexp) {
            return regexp.memberGet(property);
        }
        if (target instanceof JavaEsmTypedArray typedArray) {
            return typedArray.memberGet(property);
        }
        if (target instanceof JavaEsmSetObject setObject && Objects.equals(property, JavaEsmSymbol.iterator())) {
            return new NativeFunction("Set.Symbol.iterator", args -> setObject.values().iterator());
        }
        if (target instanceof JavaEsmMapObject mapObject && Objects.equals(property, JavaEsmSymbol.iterator())) {
            return new NativeFunction("Map.Symbol.iterator", args -> mapObject.entries().iterator());
        }
        if (target instanceof List<?> list && "__items".equals(propertyKey(property))) {
            return list;
        }
        if (target instanceof List<?> list && Objects.equals(property, JavaEsmSymbol.iterator())) {
            return new NativeFunction("Array.Symbol.iterator", args -> list.iterator());
        }
        if (target instanceof Map<?, ?> map) {
            String key = propertyKey(property);
            Object javaMapMethod = javaMapNativeMethod(map, key);
            if (javaMapMethod != BUILTIN_MISS) {
                return javaMapMethod;
            }
            Map<String, Object> cast = castMap(map);
            if (cast.containsKey(key) && !isRuntimeHiddenObjectKey(key)) {
                return normalizeRuntimeMemberValue(JavaEsmObject.resolveStoredPropertyValue(cast.get(key), target));
            }
            Object prototypeValue = mapPrototypeChainValue(cast, key);
            if (prototypeValue != BUILTIN_MISS) {
                return prototypeValue;
            }
            Object globalBuiltinValue = tryReadGlobalObjectBuiltin(key);
            if (globalBuiltinValue != BUILTIN_MISS) {
                return globalBuiltinValue;
            }
            Object objectPrototypeValue = objectPrototypeMember(target, key);
            if (objectPrototypeValue != BUILTIN_MISS) {
                return objectPrototypeValue;
            }
            return null;
        }
        if (target instanceof Class<?> clazz) {
            Object classMirrorMember = classMirrorMember(clazz, propertyKey(property));
            if (classMirrorMember != BUILTIN_MISS) {
                return classMirrorMember;
            }
            for (Class<?> memberClass : clazz.getClasses()) {
                if (memberClass.getSimpleName().equals(propertyKey(property))) {
                    return memberClass;
                }
            }
            Map<String, Object> properties = CLASS_EXPANDO_PROPERTIES.get(clazz);
            if (properties != null && properties.containsKey(propertyKey(property))) {
                return properties.get(propertyKey(property));
            }
        }
        if (target instanceof JavaEsmArrayObject arrayObject) {
            return arrayObject.memberGet(property);
        }
        if (target instanceof List<?> list) {
            return JavaEsmArray.memberGet(list, property);
        }
        if (target.getClass().isArray()) {
            String name = String.valueOf(property);
            if ("length".equals(name)) {
                return Array.getLength(target);
            }
            int index = toIndex(property);
            return index >= 0 && index < Array.getLength(target) ? Array.get(target, index) : null;
        }
        String name = String.valueOf(property);
        if ("length".equals(name)) {
            Object generatedCollectionLength = generatedJavaCollectionFacadeLength(target);
            if (generatedCollectionLength != FIELD_LOOKUP_MISS) {
                return generatedCollectionLength;
            }
        }
        if ((target instanceof DirectMethodFunction || target instanceof JavaFunctionalAdapter)
                && "__qinJavaFunctional".equals(name)) {
            return true;
        }
        Object expandoValue = instanceExpandoProperty(target, name);
        if (expandoValue != BUILTIN_MISS) {
            return normalizeRuntimeMemberValue(JavaEsmObject.resolveStoredPropertyValue(expandoValue, target));
        }
        Object classPrototypeValue = classPrototypeProperty(target.getClass(), name);
        if (classPrototypeValue != BUILTIN_MISS) {
            return normalizeRuntimeMemberValue(classPrototypeValue);
        }
        if (name.startsWith("__qin_field_")) {
            Object generatedFieldValue = tryReadFieldOrMiss(target, name);
            if (generatedFieldValue != FIELD_LOOKUP_MISS) {
                return generatedFieldValue;
            }
        }
        Object getterValue = tryReadPropertyGetter(target, name);
        if (getterValue != FIELD_LOOKUP_MISS) {
            return getterValue;
        }
        Method method = findCompatibleMethod(target instanceof Class<?> clazz ? clazz : target.getClass(), name, 0, target instanceof Class<?>);
        if (method != null) {
            return method;
        }
        return tryReadField(target, name);
    }

    private static Object generatedJavaCollectionFacadeLength(Object target) {
        if (target == null
                || target instanceof String
                || target instanceof Number
                || target instanceof Boolean
                || target instanceof Character
                || target instanceof Class<?>) {
            return FIELD_LOOKUP_MISS;
        }
        String simpleName = target.getClass().getSimpleName();
        if (!simpleName.startsWith("__QinJavaUtil")) {
            return FIELD_LOOKUP_MISS;
        }
        Method sizeMethod = findCompatibleMethod(target.getClass(), "size", 0, false);
        if (sizeMethod == null) {
            return FIELD_LOOKUP_MISS;
        }
        try {
            return sizeMethod.invoke(target);
        } catch (IllegalAccessException e) {
            return FIELD_LOOKUP_MISS;
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalArgumentException("Failed to read generated Java collection length", cause);
        }
    }

    private static Object tryReadPropertyGetter(Object target, String name) {
        if (target instanceof Class<?>) {
            return FIELD_LOOKUP_MISS;
        }
        String capitalized = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        Object value = tryInvokeZeroArgumentGetter(target, "get" + capitalized);
        if (value != FIELD_LOOKUP_MISS) {
            return value;
        }
        return tryInvokeZeroArgumentGetter(target, "is" + capitalized);
    }

    private static Object tryInvokeZeroArgumentGetter(Object target, String getterName) {
        for (Method method : candidateMethods(target.getClass(), getterName, 0, false)) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 0) {
                continue;
            }
            try {
                return method.invoke(target);
            } catch (IllegalAccessException | IllegalArgumentException ignored) {
                // Try the next compatible getter.
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                if (cause instanceof Error error) {
                    throw error;
                }
                throw new IllegalArgumentException("Failed to read property via getter: " + getterName, cause);
            }
        }
        return FIELD_LOOKUP_MISS;
    }

    private static Object classMirrorMember(Class<?> clazz, String name) {
        switch (name) {
            case "name":
            case "simpleName":
                return clazz.getSimpleName();
            case "prototype":
                return classPrototypeProperties(clazz);
            case "getName":
                return new NativeFunction("Class.getName", args -> clazz.getName());
            case "getSimpleName":
                return new NativeFunction("Class.getSimpleName", args -> clazz.getSimpleName());
            case "isInstance":
                return new NativeFunction("Class.isInstance", args ->
                        args.length > 0 && args[0] != null && clazz.isInstance(args[0]));
            case "toString":
                return new NativeFunction("Class.toString", args -> clazz.toString());
            default:
                Map<String, Object> properties = CLASS_EXPANDO_PROPERTIES.get(clazz);
                Object staticFieldValue = tryReadFieldOrMiss(clazz, name);
                if (staticFieldValue != FIELD_LOOKUP_MISS && staticFieldValue != null) {
                    return staticFieldValue;
                }
                Object staticGetterValue = tryInvokeStaticPropertyGetter(clazz, name);
                if (staticGetterValue != FIELD_LOOKUP_MISS) {
                    return staticGetterValue;
                }
                if (properties != null && properties.containsKey(propertyKey(name))) {
                    return properties.get(propertyKey(name));
                }
                return staticFieldValue == FIELD_LOOKUP_MISS ? BUILTIN_MISS : null;
        }
    }

    private static Object tryInvokeStaticPropertyGetter(Class<?> clazz, String name) {
        if (name == null || isRuntimeHiddenObjectKey(name)) {
            return FIELD_LOOKUP_MISS;
        }
        Method method = findCompatibleMethod(clazz, name, 0, true);
        if (method == null || method.getReturnType() == Void.TYPE || method.getParameterCount() != 0) {
            return FIELD_LOOKUP_MISS;
        }
        try {
            return method.invoke(null);
        } catch (IllegalAccessException | IllegalArgumentException ignored) {
            return FIELD_LOOKUP_MISS;
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error fatal) {
                throw fatal;
            }
            throw new IllegalArgumentException("Failed to read static property getter: "
                    + clazz.getName() + "." + name, cause);
        }
    }

    private static Object classPrototypeProperty(Class<?> clazz, String name) {
        Map<String, Object> properties = CLASS_PROTOTYPE_PROPERTIES.get(clazz);
        if (properties == null) {
            properties = classPrototypeProperties(clazz);
        }
        if (properties == null || isRuntimeHiddenObjectKey(name)) {
            return BUILTIN_MISS;
        }
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        Object prototype = properties;
        while (prototype instanceof Map<?, ?> rawPrototype && !seen.containsKey(prototype)) {
            seen.put(prototype, Boolean.TRUE);
            Map<String, Object> prototypeMap = castMap(rawPrototype);
            if (prototypeMap.containsKey(name)) {
                return normalizeRuntimeMemberValue(
                        JavaEsmObject.resolveStoredPropertyValue(prototypeMap.get(name), null));
            }
            prototype = prototypeMap.get(PROTOTYPE_PARENT_KEY);
        }
        return BUILTIN_MISS;
    }

    private static Map<String, Object> classPrototypeProperties(Class<?> clazz) {
        Map<String, Object> existing = CLASS_PROTOTYPE_PROPERTIES.get(clazz);
        if (existing != null) {
            return existing;
        }
        Map<String, Object> properties = new NullFriendlyConcurrentMap();
        properties.put("constructor", clazz);
        Class<?> superclass = clazz.getSuperclass();
        if (superclass != null && superclass != Object.class) {
            properties.put(PROTOTYPE_PARENT_KEY, classPrototypeProperties(superclass));
        }
        for (Method method : declaredPrototypeMethods(clazz)) {
            properties.putIfAbsent(method.getName(), new PrototypeMethodCallable(method));
        }
        Map<String, Object> previous = CLASS_PROTOTYPE_PROPERTIES.putIfAbsent(clazz, properties);
        return previous == null ? properties : previous;
    }

    private static List<Method> declaredPrototypeMethods(Class<?> clazz) {
        List<Method> methods = new ArrayList<>();
        for (Method method : clazz.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if (Modifier.isStatic(modifiers)
                    || (!Modifier.isPublic(modifiers) && !Modifier.isProtected(modifiers))
                    || method.isBridge()
                    || method.isSynthetic()
                    || isRuntimeHiddenObjectKey(method.getName())) {
                continue;
            }
            try {
                method.setAccessible(true);
            } catch (RuntimeException ignored) {
                continue;
            }
            methods.add(method);
        }
        return List.copyOf(methods);
    }

    private static Object normalizeRuntimeMemberValue(Object value) {
        Object resolved = JavaEsmObject.resolveStoredPropertyValue(value);
        if (resolved != value) {
            return normalizeRuntimeMemberValue(resolved);
        }
        if (isFunctionDefinition(value)) {
            return interpretedFunction(castMap((Map<?, ?>) value));
        }
        return value;
    }

    public static Object __qin_member_set__(Object target, Object property, Object value) {
        target = unwrapExportSlotValue(target);
        if (target instanceof QinRuntimeObject runtimeObject) {
            return runtimeObject.set(property, value);
        }
        if (target instanceof JavaEsmRegExp regexp) {
            return regexp.memberSet(property, value);
        }
        if (target instanceof Map<?, ?> map) {
            Map<String, Object> cast = castMap(map);
            String key = propertyKey(property);
            if (cast.containsKey(key) && JavaEsmObject.writeStoredPropertyValue(cast.get(key), target, value)) {
                return value;
            }
            cast.put(key, value);
            return value;
        }
        if (target instanceof Class<?> clazz) {
            if (tryWriteField(clazz, propertyKey(property), value)) {
                Map<String, Object> properties = CLASS_EXPANDO_PROPERTIES.get(clazz);
                if (properties != null) {
                    properties.remove(propertyKey(property));
                }
                return value;
            }
            traceStaticFieldCoercion("expando-fallback", clazz, propertyKey(property), value, null, null);
            CLASS_EXPANDO_PROPERTIES
                    .computeIfAbsent(clazz, ignored -> new NullFriendlyConcurrentMap())
                    .put(propertyKey(property), value);
            return value;
        }
        if (target instanceof JavaEsmTypedArray typedArray) {
            return typedArray.memberSet(property, value);
        }
        if (target instanceof JavaEsmArrayObject arrayObject) {
            return arrayObject.memberSet(property, value);
        }
        if (target instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<Object> mutable = (List<Object>) list;
            return JavaEsmArray.memberSet(mutable, property, value);
        }
        if (target == null) {
            throw new IllegalArgumentException(
                    "Cannot set member on null target: property=" + property + ", value=" + summarizeRuntimeValue(value));
        }
        String name = String.valueOf(property);
        if (tryWriteField(target, name, value)) {
            traceMemberSet(target, name, value, "field");
            return value;
        }
        if (tryWritePropertySetter(target, name, value)) {
            traceMemberSet(target, name, value, "setter");
            return value;
        }
        instanceExpandoProperties(target).put(name, value);
        traceMemberSet(target, name, value, "instance-expando");
        return value;
    }

    private static Object instanceExpandoProperty(Object target, String name) {
        synchronized (INSTANCE_EXPANDO_PROPERTIES) {
            Map<String, Object> properties = INSTANCE_EXPANDO_PROPERTIES.get(target);
            if (properties == null || !properties.containsKey(name) || isRuntimeHiddenObjectKey(name)) {
                return BUILTIN_MISS;
            }
            return properties.get(name);
        }
    }

    private static Map<String, Object> instanceExpandoProperties(Object target) {
        synchronized (INSTANCE_EXPANDO_PROPERTIES) {
            return INSTANCE_EXPANDO_PROPERTIES.computeIfAbsent(target, ignored -> new NullFriendlyConcurrentMap());
        }
    }

    static Object __qin_define_own_property__(Object target, Object property, Object value) {
        target = unwrapExportSlotValue(target);
        if (target instanceof InterpretedInstance interpretedInstance) {
            interpretedInstance.putOwnField(propertyKey(property), value);
            return value;
        }
        if (target instanceof Map<?, ?> map) {
            castMap(map).put(propertyKey(property), value);
            return value;
        }
        return __qin_member_set__(target, property, value);
    }

    public static Object __qin_delete_member__(Object target, Object property) {
        target = unwrapExportSlotValue(target);
        if (target == null) {
            return true;
        }
        if (target instanceof QinRuntimeObject runtimeObject) {
            if (runtimeObject instanceof InterpretedInstance instance) {
                instance.fields.remove(String.valueOf(property));
            }
            return true;
        }
        if (target instanceof JavaEsmArrayObject arrayObject) {
            return arrayObject.memberDelete(property);
        }
        if (target instanceof Map<?, ?> map) {
            castMap(map).remove(propertyKey(property));
            return true;
        }
        if (target instanceof List<?> list) {
            int index = toIndex(property);
            if (index >= 0 && index < list.size()) {
                ((List<Object>) list).set(index, null);
            }
            return true;
        }
        return true;
    }

    public static Object __qin_array_item__(Object value) {
        return new ArrayLiteralSegment(false, value);
    }

    public static Object __qin_array_spread__(Object value) {
        return new ArrayLiteralSegment(true, value);
    }

    public static Object __qin_array_literal_array__(Object[] segments) {
        List<Object> result = new ArrayList<>();
        if (segments == null) {
            return result;
        }
        for (Object segment : segments) {
            if (segment instanceof ArrayLiteralSegment arraySegment) {
                if (arraySegment.spread()) {
                    @SuppressWarnings("unchecked")
                    List<Object> spreadValues = (List<Object>) JavaEsmArray.from(arraySegment.value());
                    result.addAll(spreadValues);
                } else {
                    result.add(arraySegment.value());
                }
                continue;
            }
            result.add(segment);
        }
        return result;
    }

    public static boolean __qin_array_is_array__(Object value) {
        return value instanceof JavaEsmArrayObject
                || value instanceof List<?>
                || (value != null && value.getClass().isArray());
    }

    public static String __qin_array_join__(Object collection, Object separator) {
        Object arrayLike = collection instanceof List<?> ? collection : JavaEsmArray.from(collection);
        if (!(arrayLike instanceof List<?> list)) {
            return "";
        }
        return String.valueOf(JavaEsmArray.invoke(list, "join", new Object[] { separator }));
    }

    public static Object[] __qin_to_object_array__(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Object[] array) {
            return array;
        }
        if (value instanceof Collection<?> collection) {
            return collection.toArray();
        }
        Class<?> valueClass = value.getClass();
        if (valueClass.isArray()) {
            int length = Array.getLength(value);
            Object[] array = new Object[length];
            for (int i = 0; i < length; i++) {
                array[i] = Array.get(value, i);
            }
            return array;
        }
        throw new IllegalArgumentException("Expected array-like value, got: " + simpleName(value));
    }

    public static boolean __qin_java_collections_add_all__(Object target, Object values) {
        if (!(target instanceof Collection<?> collection)) {
            throw new IllegalArgumentException("Collections.addAll target must be a Collection, got: " + simpleName(target));
        }
        @SuppressWarnings("unchecked")
        Collection<Object> writable = (Collection<Object>) collection;
        Object[] array = tryQinToObjectArray(values);
        if (array == null) {
            return writable.add(values);
        }
        boolean changed = false;
        for (Object value : array) {
            if (writable.add(value)) {
                changed = true;
            }
        }
        return changed;
    }

    private static Object[] tryQinToObjectArray(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Object[] array) {
            return array;
        }
        if (value instanceof Collection<?> collection) {
            return collection.toArray();
        }
        Class<?> valueClass = value.getClass();
        if (valueClass.isArray()) {
            int length = Array.getLength(value);
            Object[] array = new Object[length];
            for (int i = 0; i < length; i++) {
                array[i] = Array.get(value, i);
            }
            return array;
        }
        return null;
    }

    public static Stream<?> __qin_java_arrays_stream__(Object value) {
        if (value == null) {
            return Stream.empty();
        }
        return qinJavaArraysItems(value).stream();
    }

    public static Object __qin_java_new_array__(Object arrayType, Object lengthValue) {
        int length = Math.max(toInt(lengthValue), 0);
        Class<?> arrayClass = javaArrayClass(String.valueOf(arrayType));
        if (!arrayClass.isArray()) {
            throw new IllegalArgumentException("Java array constructor method reference requires array type: "
                    + arrayType);
        }
        return Array.newInstance(arrayClass.getComponentType(), length);
    }

    public static java.util.function.IntFunction<Object> __qin_java_array_int_function__(Object arrayType) {
        String descriptor = String.valueOf(arrayType);
        Class<?> arrayClass = javaArrayClass(descriptor);
        if (!arrayClass.isArray()) {
            throw new IllegalArgumentException("Java array constructor IntFunction requires array type: "
                    + arrayType);
        }
        return length -> Array.newInstance(arrayClass.getComponentType(), Math.max(length, 0));
    }

    private static Class<?> javaArrayClass(String arrayType) {
        if (arrayType == null || arrayType.isBlank()) {
            return Object[].class;
        }
        if (arrayType.startsWith("[")) {
            return loadClass(arrayType);
        }
        int dimensions = 0;
        String componentName = arrayType.trim();
        while (componentName.endsWith("[]")) {
            dimensions++;
            componentName = componentName.substring(0, componentName.length() - 2);
        }
        if (dimensions == 0) {
            throw new IllegalArgumentException("Expected Java array type, got: " + arrayType);
        }
        Class<?> componentClass = javaNamedComponentClass(componentName);
        return Array.newInstance(componentClass, new int[dimensions]).getClass();
    }

    private static Class<?> javaNamedComponentClass(String componentName) {
        return switch (componentName) {
            case "boolean" -> boolean.class;
            case "byte" -> byte.class;
            case "short" -> short.class;
            case "int" -> int.class;
            case "long" -> long.class;
            case "float" -> float.class;
            case "double" -> double.class;
            case "char" -> char.class;
            case "void" -> void.class;
            default -> loadClass(componentName);
        };
    }

    private static Class<?> loadClass(String binaryName) {
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        if (contextLoader != null) {
            try {
                return Class.forName(binaryName, false, contextLoader);
            } catch (ClassNotFoundException ignored) {
                // Fall through.
            }
        }
        try {
            return Class.forName(binaryName);
        } catch (ClassNotFoundException error) {
            throw new IllegalArgumentException("Unknown Java class: " + binaryName, error);
        }
    }

    public static String __qin_java_arrays_to_string__(Object value) {
        List<Object> items = value == null ? null : qinJavaArraysItems(value);
        return items == null ? "null" : items.toString();
    }

    public static ArrayList<Object> __qin_java_arrays_as_list_array__(Object value) {
        return new ArrayList<>(value == null ? List.of() : qinJavaArraysItems(value));
    }

    public static double __qin_java_lang_number_double_value__(Object value) {
        return requireNumber(asNumber(value), "Number.doubleValue");
    }

    public static double __qin_java_lang_number_float_value__(Object value) {
        return (float) requireNumber(asNumber(value), "Number.floatValue").doubleValue();
    }

    public static double __qin_java_lang_number_long_value__(Object value) {
        return requireNumber(asNumber(value), "Number.longValue").longValue();
    }

    public static double __qin_java_lang_number_int_value__(Object value) {
        return requireNumber(asNumber(value), "Number.intValue").intValue();
    }

    public static double __qin_java_lang_number_short_value__(Object value) {
        return requireNumber(asNumber(value), "Number.shortValue").shortValue();
    }

    public static double __qin_java_lang_number_byte_value__(Object value) {
        return requireNumber(asNumber(value), "Number.byteValue").byteValue();
    }

    public static double __qin_java_lang_number_value_of__(Object value) {
        return requireNumber(asNumber(value), "Number.valueOf");
    }

    public static Object[] __qin_java_arrays_copy_of__(Object value, Object newLength) {
        int targetLength = Math.max(toInt(newLength), 0);
        List<Object> items = value == null ? List.of() : qinJavaArraysItems(value);
        Object[] result = new Object[targetLength];
        int copyLength = Math.min(targetLength, items.size());
        for (int i = 0; i < copyLength; i++) {
            result[i] = items.get(i);
        }
        return result;
    }

    public static void __qin_java_arrays_fill__(Object value, Object fillValue) {
        if (value == null) {
            return;
        }
        if (value instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<Object> mutable = (List<Object>) list;
            Collections.fill(mutable, fillValue);
            return;
        }
        if (value.getClass().isArray()) {
            Class<?> componentType = value.getClass().getComponentType();
            Object coercedFillValue = componentType == null ? fillValue : coerceArgument(fillValue, componentType);
            int length = Array.getLength(value);
            for (int index = 0; index < length; index++) {
                Array.set(value, index, coercedFillValue);
            }
            return;
        }
        List<Object> mutable = generatedJavaMutableListValues(value);
        if (mutable != null) {
            Collections.fill(mutable, fillValue);
            return;
        }
        throw new IllegalArgumentException("Expected mutable array/list-like value for Arrays.fill, got: "
                + simpleName(value));
    }

    public static void __qin_java_arrays_sort__(Object value, Object fromIndex, Object toIndex) {
        if (value == null) {
            return;
        }
        int length = qinJavaArraysLength(value);
        int from = Math.min(Math.max(toInt(fromIndex), 0), length);
        int to = Math.min(Math.max(toInt(toIndex), from), length);
        if (to - from <= 1) {
            return;
        }
        if (value instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<Object> mutable = (List<Object>) list;
            mutable.subList(from, to).sort(JavaEsmGlobal::compareJavaArrayFacadeItems);
            return;
        }
        if (value.getClass().isArray()) {
            List<Object> sorted = new ArrayList<>(to - from);
            for (int index = from; index < to; index++) {
                sorted.add(Array.get(value, index));
            }
            sorted.sort(JavaEsmGlobal::compareJavaArrayFacadeItems);
            for (int index = 0; index < sorted.size(); index++) {
                Array.set(value, from + index, sorted.get(index));
            }
            return;
        }
        List<Object> mutable = generatedJavaMutableListValues(value);
        if (mutable != null) {
            int boundedTo = Math.min(to, mutable.size());
            int boundedFrom = Math.min(from, boundedTo);
            mutable.subList(boundedFrom, boundedTo).sort(JavaEsmGlobal::compareJavaArrayFacadeItems);
            return;
        }
        throw new IllegalArgumentException("Expected mutable array/list-like value for Arrays.sort, got: "
                + simpleName(value));
    }

    public static void __qin_java_security_message_digest_update__(MessageDigest digest, Object value) {
        Objects.requireNonNull(digest, "MessageDigest cannot be null").update(qinJavaDigestBytes(value));
    }

    public static byte[] __qin_java_security_message_digest_digest__(MessageDigest digest, Object value) {
        MessageDigest checkedDigest = Objects.requireNonNull(digest, "MessageDigest cannot be null");
        if (value != null) {
            checkedDigest.update(qinJavaDigestBytes(value));
        }
        return checkedDigest.digest();
    }

    public static String __qin_java_util_hex_format_format_hex__(HexFormat format, Object bytes) {
        return Objects.requireNonNull(format, "HexFormat cannot be null").formatHex(qinJavaDigestBytes(bytes));
    }

    private static byte[] qinJavaDigestBytes(Object value) {
        value = __qin_value__(value);
        if (value == null) {
            return new byte[0];
        }
        if (value instanceof byte[] bytes) {
            return bytes;
        }
        if (value instanceof Number number) {
            return new byte[] {(byte) number.intValue()};
        }
        if (value instanceof Character character) {
            return new byte[] {(byte) (character & 0xff)};
        }
        if (value instanceof CharSequence text) {
            return text.toString().getBytes(StandardCharsets.UTF_8);
        }
        if (value instanceof Iterable<?> iterable) {
            List<Byte> bytes = new ArrayList<>();
            for (Object item : iterable) {
                bytes.add(qinJavaDigestByte(item));
            }
            byte[] result = new byte[bytes.size()];
            for (int i = 0; i < bytes.size(); i++) {
                result[i] = bytes.get(i);
            }
            return result;
        }
        Class<?> valueClass = value.getClass();
        if (valueClass.isArray()) {
            int length = Array.getLength(value);
            byte[] result = new byte[length];
            for (int i = 0; i < length; i++) {
                result[i] = qinJavaDigestByte(Array.get(value, i));
            }
            return result;
        }
        return String.valueOf(value).getBytes(StandardCharsets.UTF_8);
    }

    private static byte qinJavaDigestByte(Object value) {
        value = __qin_value__(value);
        if (value instanceof Number number) {
            return (byte) number.intValue();
        }
        if (value instanceof Character character) {
            return (byte) (character & 0xff);
        }
        if (value instanceof CharSequence text) {
            try {
                return (byte) ((int) Double.parseDouble(text.toString()) & 0xff);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    public static double __qin_java_stream_sum__(Object value) {
        if (value == null) {
            return 0.0d;
        }
        if (value instanceof java.util.stream.IntStream stream) {
            return stream.sum();
        }
        if (value instanceof java.util.stream.LongStream stream) {
            return stream.sum();
        }
        if (value instanceof java.util.stream.DoubleStream stream) {
            return stream.sum();
        }
        if (value instanceof Stream<?> stream) {
            return stream.mapToDouble(JavaEsmGlobal::numericStreamValue).sum();
        }
        return qinJavaArraysItems(value).stream().mapToDouble(JavaEsmGlobal::numericStreamValue).sum();
    }

    public static Stream<?> __qin_java_stream_boxed__(Object value) {
        if (value == null) {
            return Stream.empty();
        }
        if (value instanceof Stream<?> stream) {
            return stream;
        }
        if (value instanceof java.util.stream.IntStream stream) {
            return stream.boxed();
        }
        if (value instanceof java.util.stream.LongStream stream) {
            return stream.boxed();
        }
        if (value instanceof java.util.stream.DoubleStream stream) {
            return stream.boxed();
        }
        return qinJavaArraysItems(value).stream();
    }

    private static double numericStreamValue(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value == null) {
            return 0.0d;
        }
        Double number = asNumber(value);
        return number == null ? 0.0d : number;
    }

    private static int qinJavaArraysLength(Object value) {
        if (value instanceof Collection<?> collection) {
            return collection.size();
        }
        if (value != null && value.getClass().isArray()) {
            return Array.getLength(value);
        }
        List<Object> mutable = generatedJavaMutableListValues(value);
        if (mutable != null) {
            return mutable.size();
        }
        return qinJavaArraysItems(value).size();
    }

    private static int compareJavaArrayFacadeItems(Object left, Object right) {
        if (left == right) {
            return 0;
        }
        if (left == null) {
            return -1;
        }
        if (right == null) {
            return 1;
        }
        if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
            return Double.compare(leftNumber.doubleValue(), rightNumber.doubleValue());
        }
        return String.valueOf(left).compareTo(String.valueOf(right));
    }

    private static List<Object> qinJavaArraysItems(Object value) {
        if (value instanceof Collection<?> collection) {
            return new ArrayList<>(collection);
        }
        if (value instanceof Iterable<?> iterable) {
            List<Object> items = new ArrayList<>();
            for (Object item : iterable) {
                items.add(item);
            }
            return items;
        }
        if (value.getClass().isArray()) {
            int length = Array.getLength(value);
            List<Object> items = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                items.add(Array.get(value, i));
            }
            return items;
        }
        Iterable<?> generatedCollectionIterable = generatedJavaCollectionFacadeIterable(value);
        if (generatedCollectionIterable != null) {
            List<Object> items = new ArrayList<>();
            for (Object item : generatedCollectionIterable) {
                items.add(item);
            }
            return items;
        }
        throw new IllegalArgumentException("Expected array/collection-like value for Arrays.stream, got: "
                + simpleName(value));
    }

    public static Object __qin_new__(Object callee) {
        return constructFromRuntimeNew(callee);
    }

    public static Object __qin_new__(Object callee, Object arg0) {
        return constructFromRuntimeNew(callee, arg0);
    }

    public static Object __qin_new__(Object callee, Object arg0, Object arg1) {
        return constructFromRuntimeNew(callee, arg0, arg1);
    }

    public static Object __qin_new__(Object callee, Object arg0, Object arg1, Object arg2) {
        return constructFromRuntimeNew(callee, arg0, arg1, arg2);
    }

    public static Object __qin_new__(Object callee, Object arg0, Object arg1, Object arg2, Object arg3) {
        return constructFromRuntimeNew(callee, arg0, arg1, arg2, arg3);
    }

    public static Object __qin_new__(Object callee, Object arg0, Object arg1, Object arg2, Object arg3, Object arg4) {
        return constructFromRuntimeNew(callee, arg0, arg1, arg2, arg3, arg4);
    }

    public static Object __qin_new_array__(Object callee, Object[] args) {
        return constructFromRuntimeNew(callee, args);
    }

    private static Object constructFromRuntimeNew(Object callee, Object... args) {
        if (callee == null) {
            throw new IllegalArgumentException("Unsupported constructor target: null; runtime __qin_new__ callee=null");
        }
        return construct(callee, args);
    }

    public static Object __qin_dynamic_import__(Object source) {
        return dynamicImportPromise(source, null);
    }

    public static Object __qin_dynamic_import__(Object source, Object options) {
        return dynamicImportPromise(source, options);
    }

    private static Object dynamicImportPromise(Object source, Object staticallyResolvedNamespace) {
        try {
            if (staticallyResolvedNamespace != null) {
                return ImmediatePromise.resolved(staticallyResolvedNamespace);
            }
            Object hostNamespace = resolveDynamicHostNamespace(source);
            if (hostNamespace != null) {
                return ImmediatePromise.resolved(hostNamespace);
            }
            return ImmediatePromise.resolved(QinRuntimeModuleRegistry.importModule(source));
        } catch (Throwable throwable) {
            return ImmediatePromise.rejected(throwable);
        }
    }

    public static Object __qin_top_level_await__(Object value) {
        return value;
    }

    private static Object resolveDynamicHostNamespace(Object source) {
        String specifier = String.valueOf(source);
        return switch (specifier) {
            case "fs", "node:fs", "path", "node:path", "url", "node:url", "util", "node:util",
                    "process", "node:process", "module", "node:module", "crypto", "node:crypto",
                    "tty", "node:tty", "diagnostics_channel", "node:diagnostics_channel" ->
                    __qin_global__(specifier);
            default -> null;
        };
    }

    static Object callRuntimeCallable(Object callable, Object... args) {
        return callAny(callable, args);
    }

    static boolean isRuntimeCallable(Object value) {
        value = unwrapExportSlotValue(value);
        return value instanceof QinCallable
                || value instanceof JavaFunctionalAdapter
                || value instanceof Method
                || value instanceof PrototypeMethodCallable
                || isFunctionDefinition(value)
                || isBuiltinCallableName(value)
                || isJavaBooleanCompanion(value);
    }

    private static boolean isRuntimeCallableValue(Object value) {
        return isRuntimeCallable(unwrapExportSlotValue(value));
    }

    private static List<String> interpretedCallStackSnapshot() {
        List<String> stack = INTERPRETED_CALL_STACK.get();
        if (stack.isEmpty()) {
            return List.of();
        }
        int from = Math.max(0, stack.size() - 24);
        return List.copyOf(stack.subList(from, stack.size()));
    }

    static Object bindRuntimeCallableThis(Object callable, Object thisArg) {
        callable = unwrapExportSlotValue(callable);
        if (callable instanceof InterpretedFunction interpretedFunction) {
            return interpretedFunction.bindThis(thisArg);
        }
        if (isFunctionDefinition(callable)) {
            return interpretedFunction(castMap((Map<?, ?>) callable)).bindThis(thisArg);
        }
        if (callable instanceof Method method) {
            return new NativeFunction(method.getName(), args ->
                    invokeMethodCallable(thisArg, method, args == null ? new Object[0] : args));
        }
        if (callable instanceof PrototypeMethodCallable prototypeMethod) {
            return new NativeFunction(prototypeMethod.method().getName(), args ->
                    invokePrototypeMethodCallable(thisArg, prototypeMethod, args == null ? new Object[0] : args));
        }
        return callable;
    }

    static boolean isRuntimeTruthy(Object value) {
        return truthy(value);
    }

    private static Object callAny(Object callable, Object... args) {
        callable = unwrapExportSlotValue(callable);
        if (callable instanceof InterpretedFunction interpretedFunction) {
            Object receiver = interpretedFunction.recoverClassMemberFunctionalReceiver();
            InterpretedFunction target = receiver == null ? interpretedFunction : interpretedFunction.bindThis(receiver);
            Object[] callArgs = receiver == null
                    ? (args == null ? new Object[0] : args)
                    : dropReceiverOnlyFunctionalAdapterArg(receiver, interpretedFunction, args);
            return target.call(callArgs);
        }
        if (callable instanceof QinCallable qinCallable) {
            return qinCallable.call(args);
        }
        Method functionalMethod = functionalInterfaceMethodForCallable(callable);
        if (functionalMethod != null) {
            try {
                Object[] invokeArgs = functionalMethod.isVarArgs()
                        ? adaptVarArgs(args, functionalMethod.getParameterTypes(), functionalMethod.getGenericParameterTypes())
                        : coerceArguments(args, functionalMethod.getParameterTypes(), functionalMethod.getGenericParameterTypes());
                return functionalMethod.invoke(callable, invokeArgs);
            } catch (IllegalAccessException error) {
                throw new IllegalArgumentException(
                        "Failed to invoke functional callable"
                                + reflectionFailureSummary(error),
                        error);
            } catch (InvocationTargetException error) {
                Throwable cause = invocationCause(error);
                throw new IllegalArgumentException(
                        "Failed to invoke functional callable"
                                + reflectionFailureSummary(cause),
                        cause);
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException(
                        "Failed to adapt functional callable arguments: "
                                + simpleName(callable)
                                + "/"
                                + (args == null ? 0 : args.length),
                        error);
            }
        }
        if (isFunctionDefinition(callable)) {
            return interpretedFunction(castMap((Map<?, ?>) callable)).call(args);
        }
        if (callable instanceof String builtinName) {
            Object result = callBuiltinFunction(builtinName, args);
            if (result != BUILTIN_MISS) {
                return result;
            }
        }
        if (isJavaBooleanCompanion(callable)) {
            return args != null && args.length != 0 && truthy(args[0]);
        }
        if (callable instanceof Method method) {
            return invokeMethodCallable(null, method, args);
        }
        if (callable instanceof PrototypeMethodCallable prototypeMethod) {
            return invokePrototypeMethodCallable(null, prototypeMethod, args);
        }
        throw new IllegalArgumentException("Unsupported callable: " + simpleName(callable));
    }

    private static final Object INTERPRETED_INSTANCE_COMPATIBILITY_MISS = new Object();

    private static Object tryCallGeneratedJavaHashSetFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedJavaHashSetShape(interpretedInstance)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "contains" -> args.length == 1
                    ? generatedJavaHashSetContains(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "add" -> args.length == 1
                    ? generatedJavaHashSetAdd(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "remove" -> args.length == 1
                    ? generatedJavaHashSetRemove(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "size" -> args.length == 0 ? generatedJavaHashSetSize(interpretedInstance) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "isEmpty" -> args.length == 0 ? generatedJavaHashSetSize(interpretedInstance) == 0.0d : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "clear" -> {
                if (args.length != 0) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                JavaEsmMapObject buckets = generatedJavaHashSetBuckets(interpretedInstance);
                if (buckets != null) {
                    buckets.clear();
                }
                generatedJavaHashSetPutSize(interpretedInstance, 0.0d);
                yield null;
            }
            case "toArray" -> args.length == 0 ? generatedJavaHashSetToArray(interpretedInstance) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedJavaHashSetShape(InterpretedInstance interpretedInstance) {
        return generatedJavaHashSetBuckets(interpretedInstance) != null
                && generatedJavaHashSetSizeValue(interpretedInstance) != null
                && interpretedInstance.methods.containsKey("__bucket")
                && interpretedInstance.methods.containsKey("__findEntry")
                && interpretedInstance.methods.containsKey("contains")
                && interpretedInstance.methods.containsKey("add");
    }

    private static Object generatedJavaHashSetNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedJavaHashSetShape(interpretedInstance)
                || !Set.of("contains", "add", "remove", "size", "isEmpty", "clear", "toArray").contains(name)) {
            return null;
        }
        return new NativeFunction("__QinJavaUtilHashSet." + name, args -> {
            Object result = tryCallGeneratedJavaHashSetFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated HashSet method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static boolean isGeneratedJavaTreeSetShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.fields.containsKey("__items")
                && interpretedInstance.fields.containsKey("__comparator")
                && interpretedInstance.methods.containsKey("__compare")
                && interpretedInstance.methods.containsKey("__findIndex")
                && interpretedInstance.methods.containsKey("__insertionIndex")
                && interpretedInstance.methods.containsKey("contains")
                && interpretedInstance.methods.containsKey("add")
                && interpretedInstance.methods.containsKey("toArray");
    }

    private static Object generatedJavaTreeSetNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedJavaTreeSetShape(interpretedInstance)
                || !Set.of(
                "contains",
                "add",
                "addAll",
                "retainAll",
                "remove",
                "first",
                "last",
                "size",
                "isEmpty",
                "clear",
                "toArray").contains(name)) {
            return null;
        }
        return new NativeFunction("__QinJavaUtilTreeSet." + name, args -> tryCallGeneratedJavaTreeSetFastPath(
                interpretedInstance,
                name,
                args));
    }

    private static Object tryCallGeneratedJavaTreeSetFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedJavaTreeSetShape(interpretedInstance)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "contains" -> args.length == 1
                    ? generatedJavaTreeSetFindIndex(interpretedInstance, args[0]) >= 0
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "add" -> args.length == 1
                    ? generatedJavaTreeSetAdd(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "addAll" -> {
                if (args.length != 1) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                boolean changed = false;
                for (Object value : generatedJavaTreeSetValues(args[0])) {
                    changed = generatedJavaTreeSetAdd(interpretedInstance, value) || changed;
                }
                yield changed;
            }
            case "retainAll" -> {
                if (args.length != 1) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                List<Object> retained = generatedJavaTreeSetValues(args[0]);
                List<Object> items = generatedJavaTreeSetItems(interpretedInstance);
                boolean changed = false;
                Iterator<Object> iterator = items.iterator();
                while (iterator.hasNext()) {
                    Object value = iterator.next();
                    if (!generatedJavaTreeSetContainsEquivalent(interpretedInstance, retained, value)) {
                        iterator.remove();
                        changed = true;
                    }
                }
                yield changed;
            }
            case "remove" -> {
                if (args.length != 1) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                int index = generatedJavaTreeSetFindIndex(interpretedInstance, args[0]);
                if (index < 0) {
                    yield false;
                }
                generatedJavaTreeSetItems(interpretedInstance).remove(index);
                yield true;
            }
            case "first" -> {
                if (args.length != 0) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                List<Object> items = generatedJavaTreeSetItems(interpretedInstance);
                if (items.isEmpty()) {
                    throw new NoSuchElementException("java.util.NoSuchElementException");
                }
                yield items.get(0);
            }
            case "last" -> {
                if (args.length != 0) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                List<Object> items = generatedJavaTreeSetItems(interpretedInstance);
                if (items.isEmpty()) {
                    throw new NoSuchElementException("java.util.NoSuchElementException");
                }
                yield items.get(items.size() - 1);
            }
            case "size" -> args.length == 0
                    ? generatedJavaTreeSetItems(interpretedInstance).size()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "isEmpty" -> args.length == 0
                    ? generatedJavaTreeSetItems(interpretedInstance).isEmpty()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "clear" -> {
                if (args.length != 0) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                generatedJavaTreeSetItems(interpretedInstance).clear();
                yield null;
            }
            case "toArray" -> args.length == 0
                    ? new ArrayList<>(generatedJavaTreeSetItems(interpretedInstance))
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    @SuppressWarnings("unchecked")
    private static List<Object> generatedJavaTreeSetItems(InterpretedInstance interpretedInstance) {
        Object items = interpretedInstance.fields.get("__items");
        if (items instanceof List<?> list) {
            return (List<Object>) list;
        }
        ArrayList<Object> initialized = new ArrayList<>();
        interpretedInstance.fields.put("__items", initialized);
        return initialized;
    }

    private static boolean generatedJavaTreeSetAdd(InterpretedInstance interpretedInstance, Object value) {
        if (generatedJavaTreeSetFindIndex(interpretedInstance, value) >= 0) {
            return false;
        }
        generatedJavaTreeSetItems(interpretedInstance).add(
                generatedJavaTreeSetInsertionIndex(interpretedInstance, value),
                value);
        return true;
    }

    private static int generatedJavaTreeSetFindIndex(InterpretedInstance interpretedInstance, Object value) {
        List<Object> items = generatedJavaTreeSetItems(interpretedInstance);
        for (int index = 0; index < items.size(); index++) {
            if (generatedJavaTreeSetCompare(interpretedInstance, items.get(index), value) == 0) {
                return index;
            }
        }
        return -1;
    }

    private static int generatedJavaTreeSetInsertionIndex(InterpretedInstance interpretedInstance, Object value) {
        List<Object> items = generatedJavaTreeSetItems(interpretedInstance);
        int index = 0;
        while (index < items.size() && generatedJavaTreeSetCompare(interpretedInstance, items.get(index), value) < 0) {
            index++;
        }
        return index;
    }

    private static int generatedJavaTreeSetCompare(
            InterpretedInstance interpretedInstance,
            Object left,
            Object right) {
        Object comparator = interpretedInstance.fields.get("__comparator");
        if (comparator != null) {
            Object result = INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            if (isRuntimeCallableValue(comparator)) {
                result = callAny(comparator, left, right);
            } else if (hasCallableMember(comparator, "compare")) {
                result = callMethod(comparator, "compare", left, right);
            }
            if (result instanceof Number number) {
                return Double.compare(number.doubleValue(), 0.0d);
            }
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return truthy(result) ? 1 : 0;
            }
        }
        return generatedJavaTreeSetCompareValues(left, right);
    }

    private static int generatedJavaTreeSetCompareValues(Object left, Object right) {
        if (left == right) {
            return 0;
        }
        if (left == null) {
            return -1;
        }
        if (right == null) {
            return 1;
        }
        if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
            return Double.compare(leftNumber.doubleValue(), rightNumber.doubleValue());
        }
        if (left instanceof Boolean leftBoolean && right instanceof Boolean rightBoolean) {
            return Boolean.compare(leftBoolean, rightBoolean);
        }
        return String.valueOf(left).compareTo(String.valueOf(right));
    }

    private static boolean generatedJavaTreeSetContainsEquivalent(
            InterpretedInstance interpretedInstance,
            List<Object> values,
            Object value) {
        for (Object candidate : values) {
            if (generatedJavaTreeSetCompare(interpretedInstance, candidate, value) == 0) {
                return true;
            }
        }
        return false;
    }

    private static void traceMemberSet(Object target, String name, Object value, String path) {
        if (!Boolean.getBoolean("qin.member.set.trace")) {
            return;
        }
        System.err.println("[JavaEsmGlobal] member set path=" + path
                + " target=" + summarizeRuntimeValue(target)
                + " property=" + name
                + " value=" + summarizeRuntimeValue(value));
    }

    private static List<Object> generatedJavaTreeSetValues(Object value) {
        if (value instanceof InterpretedInstance interpretedInstance
                && isGeneratedJavaTreeSetShape(interpretedInstance)) {
            return new ArrayList<>(generatedJavaTreeSetItems(interpretedInstance));
        }
        Object arrayLike = JavaEsmArray.from(value);
        if (arrayLike instanceof List<?> list) {
            return new ArrayList<>(list);
        }
        return List.of();
    }

    private static Object tryCallGeneratedJavaHashMapFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedJavaHashMapShape(interpretedInstance)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "put" -> args.length == 2
                    ? generatedJavaHashMapPut(interpretedInstance, args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "get" -> args.length == 1
                    ? generatedJavaHashMapGet(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getOrDefault" -> args.length == 2
                    ? generatedJavaHashMapGetOrDefault(interpretedInstance, args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "putIfAbsent" -> args.length == 2
                    ? generatedJavaHashMapPutIfAbsent(interpretedInstance, args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "computeIfAbsent" -> args.length == 2
                    ? generatedJavaHashMapComputeIfAbsent(interpretedInstance, args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "merge" -> args.length == 3
                    ? generatedJavaHashMapMerge(interpretedInstance, args[0], args[1], args[2])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "containsKey" -> args.length == 1
                    ? generatedJavaHashMapFindEntry(interpretedInstance, args[0]) != null
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "remove" -> args.length == 1
                    ? generatedJavaHashMapRemove(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "values" -> args.length == 0
                    ? generatedJavaArrayList(generatedJavaHashMapValues(interpretedInstance))
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "size" -> args.length == 0 ? generatedJavaHashSetSize(interpretedInstance) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "isEmpty" -> args.length == 0 ? generatedJavaHashSetSize(interpretedInstance) == 0.0d : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "clear" -> {
                if (args.length != 0) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                JavaEsmMapObject buckets = generatedJavaHashSetBuckets(interpretedInstance);
                if (buckets != null) {
                    buckets.clear();
                }
                generatedJavaHashSetPutSize(interpretedInstance, 0.0d);
                yield null;
            }
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedJavaHashMapShape(InterpretedInstance interpretedInstance) {
        return generatedJavaHashSetBuckets(interpretedInstance) != null
                && generatedJavaHashSetSizeValue(interpretedInstance) != null
                && interpretedInstance.methods.containsKey("__bucket")
                && interpretedInstance.methods.containsKey("__findEntry")
                && interpretedInstance.methods.containsKey("put")
                && interpretedInstance.methods.containsKey("containsKey");
    }

    private static Object generatedJavaHashMapNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedJavaHashMapShape(interpretedInstance)
                || !Set.of(
                        "put",
                        "get",
                        "getOrDefault",
                        "putIfAbsent",
                        "computeIfAbsent",
                        "merge",
                        "containsKey",
                        "remove",
                        "values",
                        "size",
                        "isEmpty",
                        "clear").contains(name)) {
            return null;
        }
        return new NativeFunction("__QinJavaUtilHashMap." + name, args -> {
            Object result = tryCallGeneratedJavaHashMapFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated HashMap method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static boolean isGeneratedCaffeineCacheShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.hasOwnField("__maximumSize")
                && interpretedInstance.hasOwnField("__removalListener")
                && interpretedInstance.hasOwnField("__buckets")
                && interpretedInstance.hasOwnField("__order")
                && interpretedInstance.hasOwnField("__size")
                && interpretedInstance.methods.containsKey("getIfPresent")
                && interpretedInstance.methods.containsKey("put")
                && interpretedInstance.methods.containsKey("invalidate");
    }

    private static Object tryCallGeneratedCaffeineCacheFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedCaffeineCacheShape(interpretedInstance)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "getIfPresent" -> args.length == 1
                    ? generatedCaffeineCacheGetIfPresent(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "put" -> args.length == 2
                    ? generatedCaffeineCachePut(interpretedInstance, args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "invalidate" -> args.length == 1
                    ? generatedCaffeineCacheInvalidate(interpretedInstance, args[0], true)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "invalidateAll" -> args.length == 0
                    ? generatedCaffeineCacheInvalidateAll(interpretedInstance)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "estimatedSize" -> args.length == 0
                    ? generatedJavaHashSetSize(interpretedInstance)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "stats" -> args.length == 0
                    ? new LinkedHashMap<String, Object>()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static Object generatedCaffeineCacheNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedCaffeineCacheShape(interpretedInstance)
                || !Set.of(
                        "getIfPresent",
                        "put",
                        "invalidate",
                        "invalidateAll",
                        "estimatedSize",
                        "stats").contains(name)) {
            return null;
        }
        return new NativeFunction("__QinCaffeineCache." + name, args -> {
            Object result = tryCallGeneratedCaffeineCacheFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated Caffeine cache method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static Object tryCallGeneratedSubhutiCreateTokenFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedSubhutiCreateTokenShape(interpretedInstance) || args.length != 0) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "getName" -> generatedJavaHashSetField(interpretedInstance, "name");
            case "getType" -> generatedJavaHashSetField(interpretedInstance, "type");
            case "getPattern" -> generatedJavaHashSetField(interpretedInstance, "pattern");
            case "isKeyword" -> Boolean.TRUE.equals(generatedJavaHashSetField(interpretedInstance, "isKeyword"));
            case "isSkip" -> Boolean.TRUE.equals(generatedJavaHashSetField(interpretedInstance, "skip"));
            case "getValue" -> generatedJavaHashSetField(interpretedInstance, "value");
            case "getLookaheadAfter" -> generatedJavaHashSetField(interpretedInstance, "lookaheadAfter");
            case "getContextConstraint" -> generatedJavaHashSetField(interpretedInstance, "contextConstraint");
            case "getMode" -> generatedJavaHashSetField(interpretedInstance, "mode");
            case "getEffectiveMode" -> {
                Object mode = generatedJavaHashSetField(interpretedInstance, "mode");
                yield mode != null ? mode : null;
            }
            case "hasLookaheadAfter" -> generatedJavaHashSetField(interpretedInstance, "lookaheadAfter") != null;
            case "hasContextConstraint" -> generatedJavaHashSetField(interpretedInstance, "contextConstraint") != null;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedSubhutiCreateTokenShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.fields.containsKey("__qin_field_name")
                && interpretedInstance.fields.containsKey("__qin_field_type")
                && interpretedInstance.fields.containsKey("__qin_field_pattern")
                && interpretedInstance.fields.containsKey("__qin_field_value")
                && interpretedInstance.fields.containsKey("__qin_field_mode")
                && interpretedInstance.methods.containsKey("getName")
                && interpretedInstance.methods.containsKey("getPattern")
                && interpretedInstance.methods.containsKey("isSkip");
    }

    private static Object generatedSubhutiCreateTokenNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedSubhutiCreateTokenShape(interpretedInstance)
                || !Set.of(
                        "getName",
                        "getType",
                        "getPattern",
                        "isKeyword",
                        "isSkip",
                        "getValue",
                        "getLookaheadAfter",
                        "getContextConstraint",
                        "getMode",
                        "getEffectiveMode",
                        "hasLookaheadAfter",
                        "hasContextConstraint").contains(name)) {
            return null;
        }
        return new NativeFunction("SubhutiCreateToken." + name, args -> {
            Object result = tryCallGeneratedSubhutiCreateTokenFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated SubhutiCreateToken method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static Object tryCallGeneratedSubhutiMatchTokenFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedSubhutiMatchTokenShape(interpretedInstance) || args.length != 0) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "getTokenName", "tokenName" -> generatedJavaHashSetField(interpretedInstance, "tokenName");
            case "getTokenValue", "tokenValue", "value" -> generatedJavaHashSetField(interpretedInstance, "tokenValue");
            case "getRowNum", "rowNum" -> generatedJavaHashSetField(interpretedInstance, "rowNum");
            case "getColumnStartNum", "columnStartNum" -> generatedJavaHashSetField(interpretedInstance, "columnStartNum");
            case "getColumnEndNum", "columnEndNum" -> generatedJavaHashSetField(interpretedInstance, "columnEndNum");
            case "getIndex", "index" -> generatedJavaHashSetField(interpretedInstance, "index");
            case "getHasLineBreakBefore", "hasLineBreakBefore" ->
                    Boolean.TRUE.equals(generatedJavaHashSetField(interpretedInstance, "hasLineBreakBefore"));
            case "getLength" -> {
                Object tokenValue = generatedJavaHashSetField(interpretedInstance, "tokenValue");
                yield tokenValue == null ? 0.0d : (double) String.valueOf(tokenValue).length();
            }
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedSubhutiMatchTokenShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.fields.containsKey("__qin_field_tokenName")
                && interpretedInstance.fields.containsKey("__qin_field_tokenValue")
                && interpretedInstance.fields.containsKey("__qin_field_index")
                && interpretedInstance.fields.containsKey("__qin_field_hasLineBreakBefore")
                && interpretedInstance.methods.containsKey("tokenName")
                && interpretedInstance.methods.containsKey("value")
                && interpretedInstance.methods.containsKey("getTokenName");
    }

    private static Object generatedSubhutiMatchTokenNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedSubhutiMatchTokenShape(interpretedInstance)
                || !Set.of(
                        "getTokenName",
                        "getTokenValue",
                        "getRowNum",
                        "getColumnStartNum",
                        "getColumnEndNum",
                        "getIndex",
                        "getHasLineBreakBefore",
                        "hasLineBreakBefore",
                        "getLength",
                        "tokenName",
                        "tokenValue",
                        "value",
                        "index",
                        "rowNum",
                        "columnStartNum",
                        "columnEndNum").contains(name)) {
            return null;
        }
        return new NativeFunction("SubhutiMatchToken." + name, args -> {
            Object result = tryCallGeneratedSubhutiMatchTokenFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated SubhutiMatchToken method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static Object tryCallGeneratedTokenCacheEntryFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedTokenCacheEntryShape(interpretedInstance) || args.length != 0) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "getToken" -> generatedJavaHashSetField(interpretedInstance, "token");
            case "getNextCodeIndex" -> generatedJavaHashSetField(interpretedInstance, "nextCodeIndex");
            case "getNextLine" -> generatedJavaHashSetField(interpretedInstance, "nextLine");
            case "getNextColumn" -> generatedJavaHashSetField(interpretedInstance, "nextColumn");
            case "getLastTokenName" -> generatedJavaHashSetField(interpretedInstance, "lastTokenName");
            case "getTokenEndCodeIndex" -> generatedJavaHashSetField(interpretedInstance, "tokenEndCodeIndex");
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedTokenCacheEntryShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.fields.containsKey("__qin_field_token")
                && interpretedInstance.fields.containsKey("__qin_field_nextCodeIndex")
                && interpretedInstance.fields.containsKey("__qin_field_nextLine")
                && interpretedInstance.fields.containsKey("__qin_field_nextColumn")
                && interpretedInstance.fields.containsKey("__qin_field_lastTokenName")
                && interpretedInstance.methods.containsKey("getToken")
                && interpretedInstance.methods.containsKey("getNextCodeIndex");
    }

    private static Object generatedTokenCacheEntryNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedTokenCacheEntryShape(interpretedInstance)
                || !Set.of(
                        "getToken",
                        "getNextCodeIndex",
                        "getNextLine",
                        "getNextColumn",
                        "getLastTokenName",
                        "getTokenEndCodeIndex").contains(name)) {
            return null;
        }
        return new NativeFunction("TokenCacheEntry." + name, args -> {
            Object result = tryCallGeneratedTokenCacheEntryFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated TokenCacheEntry method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static Object tryCallGeneratedJavaUtilRegexPatternFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedJavaUtilRegexPatternShape(interpretedInstance)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "matcher" -> args.length == 1
                    ? new JavaUtilRegexMatcherObject(
                            generatedJavaUtilRegexCompiledPattern(interpretedInstance),
                            String.valueOf(args[0]))
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "pattern" -> args.length == 0
                    ? generatedJavaUtilRegexPatternSource(interpretedInstance)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "flags" -> args.length == 0
                    ? generatedJavaUtilRegexPatternFlagsValue(interpretedInstance)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "__jsFlags" -> args.length <= 1
                    ? generatedJavaUtilRegexJsFlags(
                            generatedJavaUtilRegexPatternFlags(interpretedInstance),
                            args.length == 0 ? "" : args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "__regexp" -> args.length <= 1
                    ? JavaEsmRegExp.fromJavaPattern(
                            generatedJavaUtilRegexPatternSource(interpretedInstance),
                            generatedJavaUtilRegexJsFlags(
                                    generatedJavaUtilRegexPatternFlags(interpretedInstance),
                                    args.length == 0 ? "" : args[0]))
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedJavaUtilRegexPatternShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.fields.containsKey("__source")
                && interpretedInstance.fields.containsKey("__flags")
                && interpretedInstance.methods.containsKey("matcher")
                && interpretedInstance.methods.containsKey("pattern")
                && interpretedInstance.methods.containsKey("flags");
    }

    private static Object tryCallGeneratedJavaUtilRegexPatternClassFastPath(
            Object target,
            String name,
            Object[] args) {
        if (!"matcher".equals(name)
                || args.length != 1
                || target == null
                || target instanceof Class<?>
                || !"__QinJavaUtilRegexPattern".equals(target.getClass().getSimpleName())) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Object nativePattern = readGeneratedRegexPatternField(target, "__nativePattern");
        if (nativePattern instanceof Pattern pattern) {
            return new JavaUtilRegexMatcherObject(pattern, String.valueOf(args[0]));
        }
        Object source = readGeneratedRegexPatternField(target, "__source");
        if (source == FIELD_LOOKUP_MISS) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Object flags = readGeneratedRegexPatternField(target, "__flags");
        Pattern pattern = Pattern.compile(
                String.valueOf(source),
                flags == FIELD_LOOKUP_MISS ? 0 : qinJavaRegexFlags(flags));
        return new JavaUtilRegexMatcherObject(pattern, String.valueOf(args[0]));
    }

    private static Object readGeneratedRegexPatternField(Object target, String sourceName) {
        Object value = tryReadFieldOrMiss(target, "__qin_field_" + sourceName);
        if (value != FIELD_LOOKUP_MISS) {
            return value;
        }
        return tryReadFieldOrMiss(target, sourceName);
    }

    private static Object generatedJavaUtilRegexPatternNativeMethod(
            InterpretedInstance interpretedInstance,
            String name) {
        if (!isGeneratedJavaUtilRegexPatternShape(interpretedInstance)
                || !Set.of("matcher", "pattern", "flags", "__jsFlags", "__regexp").contains(name)) {
            return null;
        }
        return new NativeFunction("__QinJavaUtilRegexPattern." + name, args -> {
            Object result = tryCallGeneratedJavaUtilRegexPatternFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated regex Pattern method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static Object tryCallGeneratedSubhutiLexerFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedSubhutiLexerShape(interpretedInstance)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "readTokenAt", "__qin_overload_readTokenAt_6_1" -> args.length == 6
                    ? generatedSubhutiLexerReadTokenAt(
                            interpretedInstance,
                            String.valueOf(args[0]),
                            toInt32(args[1]),
                            toInt32(args[2]),
                            toInt32(args[3]),
                            args[4],
                            args[5] == null ? null : String.valueOf(args[5]))
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "__qin_overload_readTokenAt_5_0" -> args.length == 5
                    ? generatedSubhutiLexerReadTokenOnlyAt(
                            interpretedInstance,
                            String.valueOf(args[0]),
                            toInt32(args[1]),
                            toInt32(args[2]),
                            toInt32(args[3]),
                            args[4])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "_matchTokenWithMode" -> args.length == 7
                    ? generatedSubhutiLexerMatchTokenWithMode(
                            interpretedInstance,
                            String.valueOf(args[0]),
                            toInt32(args[1]),
                            toInt32(args[2]),
                            toInt32(args[3]),
                            args[4] == null ? null : String.valueOf(args[4]),
                            toInt32(args[5]),
                            args[6])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "safeLookingAt" -> args.length == 5
                    ? callMethod(args[0], "lookingAt")
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedSubhutiLexerShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.fields.containsKey("__qin_field__allTokens")
                && interpretedInstance.fields.containsKey("__qin_field__lastRowNum")
                && interpretedInstance.methods.containsKey("_matchTokenWithMode")
                && interpretedInstance.methods.containsKey("readTokenAt")
                && interpretedInstance.methods.containsKey("safeLookingAt");
    }

    private static Object generatedSubhutiLexerNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedSubhutiLexerShape(interpretedInstance)
                || !Set.of(
                        "readTokenAt",
                        "__qin_overload_readTokenAt_5_0",
                        "__qin_overload_readTokenAt_6_1",
                        "_matchTokenWithMode",
                        "safeLookingAt").contains(name)) {
            return null;
        }
        return new NativeFunction("SubhutiLexer." + name, args -> {
            Object result = tryCallGeneratedSubhutiLexerFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated SubhutiLexer method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static Object generatedSubhutiLexerReadTokenOnlyAt(
            InterpretedInstance lexer,
            String code,
            int codeIndex,
            int line,
            int column,
            Object mode) {
        Object entry = generatedSubhutiLexerReadTokenAt(lexer, code, codeIndex, line, column, mode, null);
        return entry instanceof TokenCacheEntryObject tokenEntry ? tokenEntry.token : null;
    }

    private static Object generatedSubhutiLexerReadTokenAt(
            InterpretedInstance lexer,
            String code,
            int codeIndex,
            int line,
            int column,
            Object mode,
            String lastTokenName) {
        int pos = codeIndex;
        int rowNum = line;
        int columnNum = column;
        int lastRowNum = line;
        while (pos < code.length()) {
            Object matched = generatedSubhutiLexerMatchTokenWithMode(
                    lexer,
                    code,
                    pos,
                    rowNum,
                    columnNum,
                    lastTokenName,
                    lastRowNum,
                    mode);
            if (!(matched instanceof MatchedTokenInfoObject match)) {
                char errorChar = code.charAt(pos);
                throw new IllegalArgumentException("Unexpected character \""
                        + errorChar
                        + "\" at position "
                        + pos
                        + " (line "
                        + rowNum
                        + ", column "
                        + columnNum
                        + ")");
            }
            String tokenValue = match.token.value;
            int valueLength = tokenValue.length();
            int nextPos = pos + valueLength;
            int nextRowNum = rowNum;
            int nextColumnNum = columnNum;
            int lineBreaks = countLineBreaks(tokenValue);
            if (lineBreaks > 0) {
                nextRowNum += lineBreaks;
                int lastBreakIndex = tokenValue.lastIndexOf('\n');
                if (lastBreakIndex == -1) {
                    lastBreakIndex = tokenValue.lastIndexOf('\r');
                }
                nextColumnNum = tokenValue.length() - lastBreakIndex;
            } else {
                nextColumnNum += valueLength;
            }
            if (match.skip) {
                pos = nextPos;
                rowNum = nextRowNum;
                columnNum = nextColumnNum;
                continue;
            }
            MatchTokenObject token = new MatchTokenObject(
                    match.token.name,
                    tokenValue,
                    rowNum,
                    columnNum,
                    columnNum + valueLength - 1,
                    pos,
                    rowNum > lastRowNum);
            return new TokenCacheEntryObject(token, nextPos, nextRowNum, nextColumnNum, token.name, pos + valueLength);
        }
        return null;
    }

    private static Object generatedSubhutiLexerMatchTokenWithMode(
            InterpretedInstance lexer,
            String code,
            int index,
            int rowNum,
            int columnNum,
            String lastTokenName,
            int lastRowNum,
            Object mode) {
        List<Object> tokens = generatedJavaMutableListValues(generatedJavaHashSetField(lexer, "_allTokens"));
        if (tokens == null) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        String modeName = generatedLexerModeName(mode);
        for (Object token : tokens) {
            Object tokenMode = generatedJavaHashSetField((InterpretedInstance) token, "mode");
            if (tokenMode != null && !Objects.equals(generatedLexerModeName(tokenMode), modeName)) {
                continue;
            }
            String tokenName = String.valueOf(generatedJavaHashSetField((InterpretedInstance) token, "name"));
            MatchedTokenInfoObject stringLiteral = generatedSubhutiLexerTryMatchStringLiteral(
                    token,
                    tokenName,
                    code,
                    index,
                    rowNum,
                    columnNum,
                    lastRowNum);
            if (stringLiteral != null) {
                return stringLiteral;
            }
            if ("StringLiteral".equals(tokenName)) {
                continue;
            }
            Object patternObject = generatedJavaHashSetField((InterpretedInstance) token, "pattern");
            if (!(patternObject instanceof InterpretedInstance patternInstance)
                    || !isGeneratedJavaUtilRegexPatternShape(patternInstance)) {
                continue;
            }
            Matcher matcher = generatedJavaUtilRegexCompiledPattern(patternInstance).matcher(code);
            matcher.region(index, code.length());
            if (!matcher.lookingAt()) {
                continue;
            }
            String matchedText = matcher.group();
            if (!generatedSubhutiLexerCheckContextConstraint(token, index, rowNum, lastRowNum, lastTokenName)) {
                continue;
            }
            if (!generatedSubhutiLexerCheckLookahead(token, code, index + matchedText.length())) {
                continue;
            }
            MatchTokenObject matchToken = new MatchTokenObject(
                    tokenName,
                    matchedText,
                    rowNum,
                    columnNum,
                    columnNum + matchedText.length() - 1,
                    index,
                    rowNum > lastRowNum);
            return new MatchedTokenInfoObject(matchToken, Boolean.TRUE.equals(generatedJavaHashSetField((InterpretedInstance) token, "skip")));
        }
        return null;
    }

    private static MatchedTokenInfoObject generatedSubhutiLexerTryMatchStringLiteral(
            Object token,
            String tokenName,
            String code,
            int index,
            int rowNum,
            int columnNum,
            int lastRowNum) {
        if (!"StringLiteral".equals(tokenName) || index >= code.length()) {
            return null;
        }
        char quote = code.charAt(index);
        if (quote != '"' && quote != '\'') {
            return null;
        }
        int cursor = index + 1;
        while (cursor < code.length()) {
            char ch = code.charAt(cursor);
            if (ch == quote) {
                String value = code.substring(index, cursor + 1);
                MatchTokenObject matchToken = new MatchTokenObject(
                        tokenName,
                        value,
                        rowNum,
                        columnNum,
                        columnNum + value.length() - 1,
                        index,
                        rowNum > lastRowNum);
                return new MatchedTokenInfoObject(
                        matchToken,
                        token instanceof InterpretedInstance tokenInstance
                                && Boolean.TRUE.equals(generatedJavaHashSetField(tokenInstance, "skip")));
            }
            if (ch == '\n' || ch == '\r') {
                return null;
            }
            if (ch == '\\') {
                cursor++;
                if (cursor >= code.length()) {
                    return null;
                }
                if (code.charAt(cursor) == '\r' && cursor + 1 < code.length() && code.charAt(cursor + 1) == '\n') {
                    cursor += 2;
                } else {
                    cursor++;
                }
                continue;
            }
            cursor++;
        }
        return null;
    }

    private static boolean generatedSubhutiLexerCheckContextConstraint(
            Object token,
            int index,
            int rowNum,
            int lastRowNum,
            String lastTokenName) {
        if (!(token instanceof InterpretedInstance tokenInstance)) {
            return true;
        }
        Object constraint = generatedJavaHashSetField(tokenInstance, "contextConstraint");
        if (!(constraint instanceof InterpretedInstance constraintInstance)) {
            return true;
        }
        if (Boolean.TRUE.equals(generatedJavaHashSetField(constraintInstance, "onlyAtStart")) && index != 0) {
            return false;
        }
        if (Boolean.TRUE.equals(generatedJavaHashSetField(constraintInstance, "onlyAtLineStart")) && rowNum <= lastRowNum) {
            return false;
        }
        Object onlyAfter = generatedJavaHashSetField(constraintInstance, "onlyAfter");
        if (onlyAfter != null && (lastTokenName == null || !generatedSubhutiContainsString(onlyAfter, lastTokenName))) {
            return false;
        }
        Object notAfter = generatedJavaHashSetField(constraintInstance, "notAfter");
        return notAfter == null || lastTokenName == null || !generatedSubhutiContainsString(notAfter, lastTokenName);
    }

    private static boolean generatedSubhutiLexerCheckLookahead(Object token, String code, int nextIndex) {
        if (!(token instanceof InterpretedInstance tokenInstance)) {
            return true;
        }
        Object lookahead = generatedJavaHashSetField(tokenInstance, "lookaheadAfter");
        if (!(lookahead instanceof InterpretedInstance lookaheadInstance)) {
            return true;
        }
        int regionStart = Math.min(nextIndex, code.length());
        Object not = generatedJavaHashSetField(lookaheadInstance, "not");
        if (generatedSubhutiPatternLookingAt(not, code, regionStart)) {
            return false;
        }
        Object is = generatedJavaHashSetField(lookaheadInstance, "is");
        if (is != null && !generatedSubhutiPatternLookingAt(is, code, regionStart)) {
            return false;
        }
        Object in = generatedJavaHashSetField(lookaheadInstance, "__qin_in");
        if (in != null && !generatedJavaListValues(in).isEmpty()) {
            boolean matchesAny = false;
            for (Object pattern : generatedJavaListValues(in)) {
                if (generatedSubhutiPatternLookingAt(pattern, code, regionStart)) {
                    matchesAny = true;
                    break;
                }
            }
            if (!matchesAny) {
                return false;
            }
        }
        Object notIn = generatedJavaHashSetField(lookaheadInstance, "notIn");
        if (notIn != null && !generatedJavaListValues(notIn).isEmpty()) {
            for (Object pattern : generatedJavaListValues(notIn)) {
                if (generatedSubhutiPatternLookingAt(pattern, code, regionStart)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean generatedSubhutiPatternLookingAt(Object patternObject, String code, int regionStart) {
        if (!(patternObject instanceof InterpretedInstance patternInstance)
                || !isGeneratedJavaUtilRegexPatternShape(patternInstance)) {
            return false;
        }
        Matcher matcher = generatedJavaUtilRegexCompiledPattern(patternInstance).matcher(code);
        matcher.region(regionStart, code.length());
        return matcher.lookingAt();
    }

    private static boolean generatedSubhutiContainsString(Object values, String value) {
        for (Object item : generatedJavaListValues(values)) {
            if (Objects.equals(String.valueOf(item), value)) {
                return true;
            }
        }
        return false;
    }

    private static String generatedLexerModeName(Object mode) {
        if (mode instanceof InterpretedInstance modeInstance) {
            Object name = generatedJavaHashSetField(modeInstance, "name");
            return name == null ? "" : String.valueOf(name);
        }
        return mode == null ? "" : String.valueOf(mode);
    }

    private static int countLineBreaks(String text) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\n' || ch == '\u2028' || ch == '\u2029') {
                count++;
            } else if (ch == '\r') {
                count++;
                if (i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
            }
        }
        return count;
    }

    private static String generatedJavaUtilRegexPatternSource(InterpretedInstance interpretedInstance) {
        Object source = generatedJavaHashSetField(interpretedInstance, "__source");
        return source == null ? "" : String.valueOf(source);
    }

    private static Object generatedJavaUtilRegexPatternFlagsValue(InterpretedInstance interpretedInstance) {
        Object flags = generatedJavaHashSetField(interpretedInstance, "__flags");
        return flags == null ? 0.0d : flags;
    }

    private static int generatedJavaUtilRegexPatternFlags(InterpretedInstance interpretedInstance) {
        Object flags = generatedJavaUtilRegexPatternFlagsValue(interpretedInstance);
        return qinJavaRegexFlags(flags);
    }

    private static int qinJavaRegexFlags(Object flags) {
        return flags instanceof Number number ? number.intValue() : toInt32(flags);
    }

    private static Pattern generatedJavaUtilRegexCompiledPattern(InterpretedInstance interpretedInstance) {
        Object cached = interpretedInstance.fields.get(GENERATED_REGEX_COMPILED_PATTERN_KEY);
        if (cached instanceof Pattern pattern) {
            return pattern;
        }
        Pattern pattern = Pattern.compile(
                generatedJavaUtilRegexPatternSource(interpretedInstance),
                generatedJavaUtilRegexPatternFlags(interpretedInstance));
        interpretedInstance.fields.put(GENERATED_REGEX_COMPILED_PATTERN_KEY, pattern);
        return pattern;
    }

    private static String generatedJavaUtilRegexJsFlags(int javaFlags, Object extraFlags) {
        StringBuilder flags = new StringBuilder();
        if ((javaFlags & Pattern.CASE_INSENSITIVE) != 0) {
            flags.append('i');
        }
        if ((javaFlags & Pattern.MULTILINE) != 0) {
            flags.append('m');
        }
        if ((javaFlags & Pattern.DOTALL) != 0) {
            flags.append('s');
        }
        String extra = extraFlags == null ? "" : String.valueOf(extraFlags);
        for (int i = 0; i < extra.length(); i++) {
            char ch = extra.charAt(i);
            if (flags.indexOf(String.valueOf(ch)) < 0) {
                flags.append(ch);
            }
        }
        return flags.toString();
    }

    private static Object tryCallGeneratedSubhutiCstFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedSubhutiCstShape(interpretedInstance)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "getName" -> args.length == 0
                    ? generatedSubhutiCstField(interpretedInstance, "name")
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "setName" -> args.length == 1
                    ? generatedSubhutiCstSetField(interpretedInstance, "name", args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getChildren" -> {
                if (args.length == 0) {
                    yield generatedSubhutiCstField(interpretedInstance, "children");
                }
                if (args.length == 1) {
                    yield generatedSubhutiCstChildrenByName(interpretedInstance, args[0]);
                }
                yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            case "__qin_overload_getChildren_0_0" -> args.length == 0
                    ? generatedSubhutiCstField(interpretedInstance, "children")
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "__qin_overload_getChildren_1_1" -> args.length == 1
                    ? generatedSubhutiCstChildrenByName(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "setChildren" -> args.length == 1
                    ? generatedSubhutiCstSetChildren(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getLoc", "getLocation" -> args.length == 0
                    ? generatedSubhutiCstField(interpretedInstance, "loc")
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "setLoc", "setLocation" -> args.length == 1
                    ? generatedSubhutiCstSetField(interpretedInstance, "loc", args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getValue" -> args.length == 0
                    ? generatedSubhutiCstField(interpretedInstance, "value")
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "setValue" -> args.length == 1
                    ? generatedSubhutiCstSetField(interpretedInstance, "value", args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getChild" -> {
                if (args.length == 1) {
                    yield generatedSubhutiCstChild(interpretedInstance, args[0], 0);
                }
                if (args.length == 2) {
                    yield generatedSubhutiCstChild(interpretedInstance, args[0], toIndex(args[1]));
                }
                yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            case "__qin_overload_getChild_1_1" -> args.length == 1
                    ? generatedSubhutiCstChild(interpretedInstance, args[0], 0)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "__qin_overload_getChild_2_0" -> args.length == 2
                    ? generatedSubhutiCstChild(interpretedInstance, args[0], toIndex(args[1]))
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getToken" -> args.length == 1
                    ? generatedSubhutiCstToken(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "hasChild" -> args.length == 1
                    ? generatedSubhutiCstChild(interpretedInstance, args[0], 0) != null
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getChildCount" -> args.length == 0
                    ? (double) generatedSubhutiCstChildren(interpretedInstance).size()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "isToken" -> args.length == 0
                    ? generatedSubhutiCstField(interpretedInstance, "value") != null
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "isEmpty" -> args.length == 0
                    ? generatedSubhutiCstChildren(interpretedInstance).isEmpty()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "addChild" -> args.length == 1
                    ? generatedSubhutiCstAddChild(interpretedInstance, args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "initChildren" -> args.length == 0
                    ? generatedSubhutiCstInitChildren(interpretedInstance)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "clearEmptyChildren" -> args.length == 0
                    ? generatedSubhutiCstClearEmptyChildren(interpretedInstance)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "toString" -> args.length == 0
                    ? generatedSubhutiCstToString(interpretedInstance)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "toTreeString" -> {
                if (args.length == 0) {
                    yield generatedSubhutiCstToTreeString(interpretedInstance, 0);
                }
                if (args.length == 1) {
                    yield generatedSubhutiCstToTreeString(interpretedInstance, toIndex(args[0]));
                }
                yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            case "__qin_overload_toTreeString_0_0" -> args.length == 0
                    ? generatedSubhutiCstToTreeString(interpretedInstance, 0)
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "__qin_overload_toTreeString_1_1" -> args.length == 1
                    ? generatedSubhutiCstToTreeString(interpretedInstance, toIndex(args[0]))
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean isGeneratedSubhutiCstShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.fields.containsKey("__qin_field_name")
                && interpretedInstance.fields.containsKey("__qin_field_children")
                && interpretedInstance.fields.containsKey("__qin_field_loc")
                && interpretedInstance.fields.containsKey("__qin_field_value")
                && interpretedInstance.methods.containsKey("getName")
                && interpretedInstance.methods.containsKey("getChildren")
                && interpretedInstance.methods.containsKey("addChild");
    }

    private static Object generatedSubhutiCstNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedSubhutiCstShape(interpretedInstance)
                || !Set.of(
                        "getName",
                        "setName",
                        "getChildren",
                        "__qin_overload_getChildren_0_0",
                        "__qin_overload_getChildren_1_1",
                        "setChildren",
                        "getLoc",
                        "setLoc",
                        "getLocation",
                        "setLocation",
                        "getValue",
                        "setValue",
                        "getChild",
                        "__qin_overload_getChild_2_0",
                        "__qin_overload_getChild_1_1",
                        "getToken",
                        "hasChild",
                        "getChildCount",
                        "isToken",
                        "isEmpty",
                        "addChild",
                        "initChildren",
                        "clearEmptyChildren",
                        "toString",
                        "toTreeString",
                        "__qin_overload_toTreeString_0_0",
                        "__qin_overload_toTreeString_1_1").contains(name)) {
            return null;
        }
        return new NativeFunction("SubhutiCst." + name, args -> {
            Object result = tryCallGeneratedSubhutiCstFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            InterpretedFunction method = interpretedInstance.methods.get(name);
            if (method == null) {
                throw new IllegalArgumentException("Unknown generated SubhutiCst method: " + name);
            }
            return method.bindThis(interpretedInstance).call(args);
        });
    }

    private static Object generatedSubhutiCstField(InterpretedInstance interpretedInstance, String name) {
        return generatedAccessorDescriptorValue(__qin_member_get__(interpretedInstance, "__qin_field_" + name));
    }

    private static Object generatedSubhutiCstSetField(
            InterpretedInstance interpretedInstance,
            String name,
            Object value) {
        interpretedInstance.fields.put("__qin_field_" + name, value);
        return null;
    }

    private static Object generatedSubhutiCstSetChildren(InterpretedInstance interpretedInstance, Object children) {
        interpretedInstance.fields.put(
                "__qin_field_children",
                children == null ? null : generatedJavaArrayList(generatedJavaListValues(children)));
        return null;
    }

    private static Object generatedSubhutiCstAddChild(InterpretedInstance interpretedInstance, Object child) {
        if (child != null) {
            generatedSubhutiCstMutableChildren(interpretedInstance).add(child);
        }
        return null;
    }

    private static Object generatedSubhutiCstInitChildren(InterpretedInstance interpretedInstance) {
        generatedSubhutiCstMutableChildren(interpretedInstance);
        return null;
    }

    private static Object generatedSubhutiCstClearEmptyChildren(InterpretedInstance interpretedInstance) {
        if (generatedSubhutiCstChildren(interpretedInstance).isEmpty()) {
            interpretedInstance.fields.put("__qin_field_children", null);
        }
        return null;
    }

    private static Object generatedSubhutiCstChildrenByName(InterpretedInstance interpretedInstance, Object name) {
        List<Object> matches = new ArrayList<>();
        for (Object child : generatedSubhutiCstChildren(interpretedInstance)) {
            if (Objects.equals(String.valueOf(name), generatedSubhutiCstNodeName(child))) {
                matches.add(child);
            }
        }
        return generatedJavaArrayList(matches);
    }

    private static Object generatedSubhutiCstChild(InterpretedInstance interpretedInstance, Object name, int index) {
        if (index < 0) {
            return null;
        }
        int seen = 0;
        for (Object child : generatedSubhutiCstChildren(interpretedInstance)) {
            if (Objects.equals(String.valueOf(name), generatedSubhutiCstNodeName(child))) {
                if (seen == index) {
                    return child;
                }
                seen++;
            }
        }
        return null;
    }

    private static Object generatedSubhutiCstToken(InterpretedInstance interpretedInstance, Object tokenName) {
        for (Object child : generatedSubhutiCstChildren(interpretedInstance)) {
            if (Objects.equals(String.valueOf(tokenName), generatedSubhutiCstNodeName(child))
                    && generatedSubhutiCstNodeValue(child) != null) {
                return child;
            }
        }
        return null;
    }

    private static String generatedSubhutiCstNodeName(Object node) {
        Object value = node instanceof InterpretedInstance interpretedInstance
                ? generatedSubhutiCstField(interpretedInstance, "name")
                : __qin_member_get__(node, "__qin_field_name");
        return value == null ? null : String.valueOf(value);
    }

    private static Object generatedSubhutiCstNodeValue(Object node) {
        return node instanceof InterpretedInstance interpretedInstance
                ? generatedSubhutiCstField(interpretedInstance, "value")
                : __qin_member_get__(node, "__qin_field_value");
    }

    private static List<Object> generatedSubhutiCstChildren(InterpretedInstance interpretedInstance) {
        Object children = generatedSubhutiCstField(interpretedInstance, "children");
        if (children == null) {
            return List.of();
        }
        return generatedJavaListValues(children);
    }

    private static List<Object> generatedSubhutiCstMutableChildren(InterpretedInstance interpretedInstance) {
        Object children = generatedSubhutiCstField(interpretedInstance, "children");
        List<Object> values = generatedJavaMutableListValues(children);
        if (values != null) {
            return values;
        }
        InterpretedInstance list = generatedJavaArrayList(List.of());
        interpretedInstance.fields.put("__qin_field_children", list);
        return list.interpretedJavaListItems();
    }

    private static String generatedSubhutiCstToString(InterpretedInstance interpretedInstance) {
        String name = String.valueOf(generatedSubhutiCstField(interpretedInstance, "name"));
        Object value = generatedSubhutiCstField(interpretedInstance, "value");
        if (value != null) {
            String displayValue = String.valueOf(value);
            if (displayValue.length() > 10) {
                displayValue = displayValue.substring(0, 7) + "...";
            }
            displayValue = displayValue.replace("\n", "\\n").replace("\r", "\\r");
            return "CST(" + name + ", value=\"" + displayValue + "\")";
        }
        return "CST(" + name + ", children=" + generatedSubhutiCstChildren(interpretedInstance).size() + ")";
    }

    private static String generatedSubhutiCstToTreeString(InterpretedInstance interpretedInstance, int depth) {
        StringBuilder builder = new StringBuilder();
        generatedSubhutiCstAppendTreeString(builder, interpretedInstance, Math.max(0, depth));
        return builder.toString();
    }

    private static void generatedSubhutiCstAppendTreeString(
            StringBuilder builder,
            InterpretedInstance interpretedInstance,
            int depth) {
        builder.append("  ".repeat(Math.max(0, depth))).append("- ")
                .append(generatedSubhutiCstField(interpretedInstance, "name"));
        Object value = generatedSubhutiCstField(interpretedInstance, "value");
        if (value != null) {
            String displayValue = String.valueOf(value);
            if (displayValue.length() > 20) {
                displayValue = displayValue.substring(0, 17) + "...";
            }
            displayValue = displayValue.replace("\n", "\\n").replace("\r", "\\r");
            builder.append(": \"").append(displayValue).append("\"");
        }
        builder.append("\n");
        for (Object child : generatedSubhutiCstChildren(interpretedInstance)) {
            if (child instanceof InterpretedInstance childInstance && isGeneratedSubhutiCstShape(childInstance)) {
                generatedSubhutiCstAppendTreeString(builder, childInstance, depth + 1);
            }
        }
    }

    private static JavaEsmMapObject generatedJavaHashSetBuckets(InterpretedInstance interpretedInstance) {
        Object buckets = generatedJavaHashSetField(interpretedInstance, "__buckets");
        return buckets instanceof JavaEsmMapObject mapObject ? mapObject : null;
    }

    private static double generatedJavaHashSetSize(InterpretedInstance interpretedInstance) {
        Object size = generatedJavaHashSetSizeValue(interpretedInstance);
        return size instanceof Number number ? number.doubleValue() : 0.0d;
    }

    private static Object generatedJavaHashSetSizeValue(InterpretedInstance interpretedInstance) {
        return generatedJavaHashSetField(interpretedInstance, "__size");
    }

    private static Object generatedJavaHashSetField(InterpretedInstance interpretedInstance, String name) {
        if (interpretedInstance.fields.containsKey(name)) {
            return generatedAccessorDescriptorValue(__qin_member_get__(interpretedInstance, name));
        }
        String qinFieldName = "__qin_field_" + name;
        if (interpretedInstance.fields.containsKey(qinFieldName)) {
            return generatedAccessorDescriptorValue(__qin_member_get__(interpretedInstance, qinFieldName));
        }
        return null;
    }

    private static Object generatedAccessorDescriptorValue(Object value) {
        if (value instanceof Map<?, ?> descriptorMap && descriptorMap.containsKey("value")) {
            Object descriptorValue = descriptorMap.get("value");
            if (descriptorValue != null && !generatedAccessorDescriptorText(descriptorValue)) {
                return descriptorValue;
            }
        }
        return value;
    }

    private static boolean generatedAccessorDescriptorText(Object value) {
        return value instanceof String text && text.startsWith("{__qin_accessor_descriptor=");
    }

    private static void generatedJavaHashSetPutSize(InterpretedInstance interpretedInstance, double size) {
        boolean wrote = false;
        if (interpretedInstance.fields.containsKey("__size")) {
            interpretedInstance.fields.put("__size", size);
            wrote = true;
        }
        if (interpretedInstance.fields.containsKey("__qin_field___size")) {
            interpretedInstance.fields.put("__qin_field___size", size);
            wrote = true;
        }
        if (!wrote) {
            interpretedInstance.fields.put("__size", size);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object> generatedJavaHashSetBucket(
            InterpretedInstance interpretedInstance,
            Object value,
            boolean create) {
        JavaEsmMapObject buckets = generatedJavaHashSetBuckets(interpretedInstance);
        if (buckets == null) {
            return null;
        }
        String hash = generatedJavaHashSetKey(value);
        Object bucket = buckets.get(hash);
        if (bucket == null && create) {
            bucket = new ArrayList<Object>();
            buckets.set(hash, bucket);
        }
        if (bucket instanceof List<?> list) {
            return (List<Object>) list;
        }
        return null;
    }

    private static boolean generatedJavaHashSetContains(InterpretedInstance interpretedInstance, Object value) {
        List<Object> bucket = generatedJavaHashSetBucket(interpretedInstance, value, false);
        if (bucket == null) {
            return false;
        }
        for (Object entry : bucket) {
            if (generatedJavaHashSetKeyEquals(entry, value)) {
                return true;
            }
        }
        return false;
    }

    private static boolean generatedJavaHashSetAdd(InterpretedInstance interpretedInstance, Object value) {
        if (generatedJavaHashSetContains(interpretedInstance, value)) {
            return false;
        }
        List<Object> bucket = generatedJavaHashSetBucket(interpretedInstance, value, true);
        if (bucket == null) {
            return false;
        }
        bucket.add(value);
        generatedJavaHashSetPutSize(interpretedInstance, generatedJavaHashSetSize(interpretedInstance) + 1.0d);
        return true;
    }

    private static boolean generatedJavaHashSetRemove(InterpretedInstance interpretedInstance, Object value) {
        List<Object> bucket = generatedJavaHashSetBucket(interpretedInstance, value, false);
        if (bucket == null) {
            return false;
        }
        for (int index = 0; index < bucket.size(); index++) {
            if (generatedJavaHashSetKeyEquals(bucket.get(index), value)) {
                bucket.remove(index);
                generatedJavaHashSetPutSize(
                        interpretedInstance,
                        Math.max(0.0d, generatedJavaHashSetSize(interpretedInstance) - 1.0d));
                return true;
            }
        }
        return false;
    }

    private static List<Object> generatedJavaHashSetToArray(InterpretedInstance interpretedInstance) {
        List<Object> values = new ArrayList<>();
        JavaEsmMapObject buckets = generatedJavaHashSetBuckets(interpretedInstance);
        if (buckets == null) {
            return values;
        }
        for (Object bucket : buckets.values()) {
            if (bucket instanceof List<?> list) {
                values.addAll(list);
            }
        }
        return values;
    }

    private static List<Object> generatedJavaHashMapBucket(
            InterpretedInstance interpretedInstance,
            Object key,
            boolean create) {
        return generatedJavaHashSetBucket(interpretedInstance, key, create);
    }

    private static HashMapEntryRef generatedJavaHashMapFindEntry(InterpretedInstance interpretedInstance, Object key) {
        List<Object> bucket = generatedJavaHashMapBucket(interpretedInstance, key, false);
        if (bucket == null) {
            return null;
        }
        for (int index = 0; index < bucket.size(); index++) {
            Object entry = bucket.get(index);
            if (generatedJavaHashSetKeyEquals(generatedJavaHashMapEntryKey(entry), key)) {
                return new HashMapEntryRef(bucket, index, entry);
            }
        }
        return null;
    }

    private static Object generatedJavaHashMapPut(InterpretedInstance interpretedInstance, Object key, Object value) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found != null) {
            Object previous = generatedJavaHashMapEntryValue(found.entry);
            generatedJavaHashMapPutEntryValue(found.entry, value);
            return previous;
        }
        List<Object> bucket = generatedJavaHashMapBucket(interpretedInstance, key, true);
        if (bucket == null) {
            return null;
        }
        bucket.add(generatedJavaHashMapEntry(key, value));
        generatedJavaHashSetPutSize(interpretedInstance, generatedJavaHashSetSize(interpretedInstance) + 1.0d);
        return null;
    }

    private static Object generatedJavaHashMapGet(InterpretedInstance interpretedInstance, Object key) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        return found == null ? null : generatedJavaHashMapEntryValue(found.entry);
    }

    private static Object generatedJavaHashMapGetOrDefault(
            InterpretedInstance interpretedInstance,
            Object key,
            Object defaultValue) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        return found == null ? defaultValue : generatedJavaHashMapEntryValue(found.entry);
    }

    private static Object generatedJavaHashMapPutIfAbsent(
            InterpretedInstance interpretedInstance,
            Object key,
            Object value) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found == null) {
            List<Object> bucket = generatedJavaHashMapBucket(interpretedInstance, key, true);
            if (bucket != null) {
                bucket.add(generatedJavaHashMapEntry(key, value));
                generatedJavaHashSetPutSize(interpretedInstance, generatedJavaHashSetSize(interpretedInstance) + 1.0d);
            }
            return null;
        }
        Object previous = generatedJavaHashMapEntryValue(found.entry);
        if (previous == null) {
            generatedJavaHashMapPutEntryValue(found.entry, value);
        }
        return previous;
    }

    private static Object generatedJavaHashMapComputeIfAbsent(
            InterpretedInstance interpretedInstance,
            Object key,
            Object mappingFunction) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found == null || generatedJavaHashMapEntryValue(found.entry) == null) {
            Object value = callAny(mappingFunction, key);
            if (found == null) {
                List<Object> bucket = generatedJavaHashMapBucket(interpretedInstance, key, true);
                if (bucket != null) {
                    bucket.add(generatedJavaHashMapEntry(key, value));
                    generatedJavaHashSetPutSize(interpretedInstance, generatedJavaHashSetSize(interpretedInstance) + 1.0d);
                }
            } else {
                generatedJavaHashMapPutEntryValue(found.entry, value);
            }
            return value;
        }
        return generatedJavaHashMapEntryValue(found.entry);
    }

    private static Object generatedJavaHashMapMerge(
            InterpretedInstance interpretedInstance,
            Object key,
            Object value,
            Object remappingFunction) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found == null) {
            List<Object> bucket = generatedJavaHashMapBucket(interpretedInstance, key, true);
            if (bucket != null) {
                bucket.add(generatedJavaHashMapEntry(key, value));
                generatedJavaHashSetPutSize(interpretedInstance, generatedJavaHashSetSize(interpretedInstance) + 1.0d);
            }
            return value;
        }
        Object previous = generatedJavaHashMapEntryValue(found.entry);
        if (previous == null) {
            generatedJavaHashMapPutEntryValue(found.entry, value);
            return value;
        }
        Object nextValue = callAny(remappingFunction, previous, value);
        if (nextValue == null) {
            found.bucket.remove(found.index);
            generatedJavaHashSetPutSize(
                    interpretedInstance,
                    Math.max(0.0d, generatedJavaHashSetSize(interpretedInstance) - 1.0d));
            return null;
        }
        generatedJavaHashMapPutEntryValue(found.entry, nextValue);
        return nextValue;
    }

    private static Object generatedJavaHashMapRemove(InterpretedInstance interpretedInstance, Object key) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found == null) {
            return null;
        }
        Object previous = generatedJavaHashMapEntryValue(found.entry);
        found.bucket.remove(found.index);
        generatedJavaHashSetPutSize(
                interpretedInstance,
                Math.max(0.0d, generatedJavaHashSetSize(interpretedInstance) - 1.0d));
        return previous;
    }

    private static Object generatedCaffeineCacheGetIfPresent(InterpretedInstance interpretedInstance, Object key) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found == null) {
            return null;
        }
        generatedCaffeineCacheTouch(interpretedInstance, found.entry);
        return generatedJavaHashMapEntryValue(found.entry);
    }

    private static Object generatedCaffeineCachePut(InterpretedInstance interpretedInstance, Object key, Object value) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found != null) {
            generatedJavaHashMapPutEntryValue(found.entry, value);
            generatedCaffeineCacheTouch(interpretedInstance, found.entry);
        } else {
            List<Object> bucket = generatedJavaHashMapBucket(interpretedInstance, key, true);
            if (bucket == null) {
                return null;
            }
            Map<String, Object> entry = generatedJavaHashMapEntry(key, value);
            bucket.add(entry);
            generatedCaffeineOrder(interpretedInstance).add(entry);
            generatedJavaHashSetPutSize(interpretedInstance, generatedJavaHashSetSize(interpretedInstance) + 1.0d);
        }
        generatedCaffeineCacheEvictOverflow(interpretedInstance);
        return null;
    }

    private static Object generatedCaffeineCacheInvalidate(
            InterpretedInstance interpretedInstance,
            Object key,
            boolean notifyRemovalListener) {
        HashMapEntryRef found = generatedJavaHashMapFindEntry(interpretedInstance, key);
        if (found == null) {
            return null;
        }
        generatedCaffeineCacheRemoveEntry(interpretedInstance, found, notifyRemovalListener);
        return null;
    }

    private static Object generatedCaffeineCacheInvalidateAll(InterpretedInstance interpretedInstance) {
        List<Object> order = generatedCaffeineOrder(interpretedInstance);
        Object removalListener = generatedJavaHashSetField(interpretedInstance, "__removalListener");
        if (removalListener != null) {
            for (Object entry : new ArrayList<>(order)) {
                callAny(
                        removalListener,
                        generatedJavaHashMapEntryKey(entry),
                        generatedJavaHashMapEntryValue(entry),
                        generatedCaffeineRemovalCause(false));
            }
        }
        JavaEsmMapObject buckets = generatedJavaHashSetBuckets(interpretedInstance);
        if (buckets != null) {
            buckets.clear();
        }
        order.clear();
        generatedJavaHashSetPutSize(interpretedInstance, 0.0d);
        return null;
    }

    private static void generatedCaffeineCacheTouch(InterpretedInstance interpretedInstance, Object entry) {
        List<Object> order = generatedCaffeineOrder(interpretedInstance);
        order.remove(entry);
        order.add(entry);
    }

    private static void generatedCaffeineCacheEvictOverflow(InterpretedInstance interpretedInstance) {
        double maximumSize = generatedCaffeineMaximumSize(interpretedInstance);
        List<Object> order = generatedCaffeineOrder(interpretedInstance);
        while (generatedJavaHashSetSize(interpretedInstance) > maximumSize && !order.isEmpty()) {
            Object oldest = order.get(0);
            HashMapEntryRef found = generatedJavaHashMapFindEntry(
                    interpretedInstance,
                    generatedJavaHashMapEntryKey(oldest));
            if (found == null) {
                order.remove(0);
            } else {
                generatedCaffeineCacheRemoveEntry(interpretedInstance, found, true);
            }
        }
    }

    private static void generatedCaffeineCacheRemoveEntry(
            InterpretedInstance interpretedInstance,
            HashMapEntryRef found,
            boolean notifyRemovalListener) {
        found.bucket.remove(found.index);
        generatedCaffeineOrder(interpretedInstance).remove(found.entry);
        generatedJavaHashSetPutSize(
                interpretedInstance,
                Math.max(0.0d, generatedJavaHashSetSize(interpretedInstance) - 1.0d));
        Object removalListener = generatedJavaHashSetField(interpretedInstance, "__removalListener");
        if (notifyRemovalListener && removalListener != null) {
            callAny(
                    removalListener,
                    generatedJavaHashMapEntryKey(found.entry),
                    generatedJavaHashMapEntryValue(found.entry),
                    generatedCaffeineRemovalCause(false));
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Object> generatedCaffeineOrder(InterpretedInstance interpretedInstance) {
        Object order = generatedJavaHashSetField(interpretedInstance, "__order");
        if (order instanceof List<?> list) {
            return (List<Object>) list;
        }
        if (order instanceof InterpretedInstance orderInstance) {
            List<Object> items = orderInstance.interpretedJavaListItems();
            if (items != null) {
                return items;
            }
        }
        List<Object> items = new ArrayList<>();
        interpretedInstance.fields.put("__order", items);
        return items;
    }

    private static double generatedCaffeineMaximumSize(InterpretedInstance interpretedInstance) {
        Object maximumSize = generatedJavaHashSetField(interpretedInstance, "__maximumSize");
        if (maximumSize instanceof Number number) {
            return number.doubleValue();
        }
        return Double.POSITIVE_INFINITY;
    }

    private static Map<String, Object> generatedCaffeineRemovalCause(boolean evicted) {
        Map<String, Object> cause = new LinkedHashMap<>();
        cause.put("wasEvicted", new NativeFunction("__QinCaffeineRemovalCause.wasEvicted", args -> evicted));
        return cause;
    }

    private static List<Object> generatedJavaHashMapValues(InterpretedInstance interpretedInstance) {
        List<Object> values = new ArrayList<>();
        JavaEsmMapObject buckets = generatedJavaHashSetBuckets(interpretedInstance);
        if (buckets == null) {
            return values;
        }
        for (Object bucket : buckets.values()) {
            if (!(bucket instanceof List<?> list)) {
                continue;
            }
            for (Object entry : list) {
                values.add(generatedJavaHashMapEntryValue(entry));
            }
        }
        return values;
    }

    private static List<Map.Entry<Object, Object>> generatedJavaHashMapEntries(
            InterpretedInstance interpretedInstance) {
        List<Map.Entry<Object, Object>> entries = new ArrayList<>();
        JavaEsmMapObject buckets = generatedJavaHashSetBuckets(interpretedInstance);
        if (buckets == null) {
            return entries;
        }
        for (Object bucket : buckets.values()) {
            if (!(bucket instanceof List<?> list)) {
                continue;
            }
            for (Object entry : list) {
                entries.add(new AbstractMap.SimpleImmutableEntry<>(
                        generatedJavaHashMapEntryKey(entry),
                        generatedJavaHashMapEntryValue(entry)));
            }
        }
        return entries;
    }

    private static boolean isGeneratedJavaArrayDeque(InterpretedInstance interpretedInstance) {
        if (interpretedInstance.constructorFunction instanceof InterpretedFunction function
                && "__QinJavaUtilArrayDeque".equals(function.classDebugName())) {
            return true;
        }
        return interpretedInstance.methods.containsKey("addLast")
                && interpretedInstance.methods.containsKey("removeFirst")
                && interpretedInstance.methods.containsKey("peekLast")
                && interpretedInstance.methods.containsKey("__values");
    }

    @SuppressWarnings("unchecked")
    private static List<Object> generatedJavaArrayDequeItems(InterpretedInstance interpretedInstance) {
        Object items = interpretedInstance.fields.get("__items");
        if (items instanceof List<?> list) {
            return (List<Object>) list;
        }
        if (items != null && items.getClass().isArray()) {
            List<Object> values = new ArrayList<>();
            int length = Array.getLength(items);
            for (int index = 0; index < length; index++) {
                values.add(Array.get(items, index));
            }
            interpretedInstance.fields.put("__items", values);
            return values;
        }
        List<Object> values = new ArrayList<>();
        interpretedInstance.fields.put("__items", values);
        return values;
    }

    private static void requireGeneratedJavaArrayDequeArgCount(String methodName, Object[] args, int expected) {
        if (args.length != expected) {
            throw new IllegalArgumentException(methodName + " expects exactly " + expected + " argument(s)");
        }
    }

    private static void requireGeneratedJavaArrayDequeArgRange(String methodName, Object[] args, int min, int max) {
        if (args.length < min || args.length > max) {
            throw new IllegalArgumentException(methodName + " expects between " + min + " and " + max
                    + " argument(s)");
        }
    }

    private static Object tryCallGeneratedJavaArrayDequeFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isGeneratedJavaArrayDeque(interpretedInstance)
                || !Set.of(
                        "__values",
                        "add",
                        "addLast",
                        "addFirst",
                        "offer",
                        "push",
                        "removeFirst",
                        "removeLast",
                        "remove",
                        "pop",
                        "poll",
                        "pollFirst",
                        "pollLast",
                        "peek",
                        "peekFirst",
                        "peekLast",
                        "getFirst",
                        "getLast",
                        "size",
                        "isEmpty",
                        "clear",
                        "contains",
                        "toArray").contains(name)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        List<Object> items = generatedJavaArrayDequeItems(interpretedInstance);
        return switch (name) {
            case "__values" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.__values", args, 0);
                yield items;
            }
            case "add", "addLast", "offer" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque." + name, args, 1);
                items.add(args[0]);
                yield "add".equals(name) || "offer".equals(name) ? Boolean.TRUE : null;
            }
            case "addFirst", "push" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque." + name, args, 1);
                items.add(0, args[0]);
                yield null;
            }
            case "removeFirst", "remove", "pop" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque." + name, args, 0);
                if (items.isEmpty()) {
                    throw new IllegalArgumentException("java.util.NoSuchElementException");
                }
                yield items.remove(0);
            }
            case "removeLast" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.removeLast", args, 0);
                if (items.isEmpty()) {
                    throw new IllegalArgumentException("java.util.NoSuchElementException");
                }
                yield items.remove(items.size() - 1);
            }
            case "poll", "pollFirst" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque." + name, args, 0);
                yield items.isEmpty() ? null : items.remove(0);
            }
            case "pollLast" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.pollLast", args, 0);
                yield items.isEmpty() ? null : items.remove(items.size() - 1);
            }
            case "peek", "peekFirst" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque." + name, args, 0);
                yield items.isEmpty() ? null : items.get(0);
            }
            case "peekLast" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.peekLast", args, 0);
                yield items.isEmpty() ? null : items.get(items.size() - 1);
            }
            case "getFirst" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.getFirst", args, 0);
                if (items.isEmpty()) {
                    throw new IllegalArgumentException("java.util.NoSuchElementException");
                }
                yield items.get(0);
            }
            case "getLast" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.getLast", args, 0);
                if (items.isEmpty()) {
                    throw new IllegalArgumentException("java.util.NoSuchElementException");
                }
                yield items.get(items.size() - 1);
            }
            case "size" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.size", args, 0);
                yield items.size();
            }
            case "isEmpty" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.isEmpty", args, 0);
                yield items.isEmpty();
            }
            case "clear" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.clear", args, 0);
                items.clear();
                yield null;
            }
            case "contains" -> {
                requireGeneratedJavaArrayDequeArgCount("ArrayDeque.contains", args, 1);
                boolean found = false;
                for (Object item : items) {
                    if (sameValueZero(item, args[0])) {
                        found = true;
                        break;
                    }
                }
                yield found;
            }
            case "toArray" -> {
                requireGeneratedJavaArrayDequeArgRange("ArrayDeque.toArray", args, 0, 1);
                yield new ArrayList<>(items);
            }
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static Object generatedJavaArrayDequeNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (!isGeneratedJavaArrayDeque(interpretedInstance)
                || !Set.of(
                        "__values",
                        "add",
                        "addLast",
                        "addFirst",
                        "offer",
                        "push",
                        "removeFirst",
                        "removeLast",
                        "remove",
                        "pop",
                        "poll",
                        "pollFirst",
                        "pollLast",
                        "peek",
                        "peekFirst",
                        "peekLast",
                        "getFirst",
                        "getLast",
                        "size",
                        "isEmpty",
                        "clear",
                        "contains",
                        "toArray").contains(name)) {
            return null;
        }
        return new NativeFunction("__QinJavaUtilArrayDeque." + name, args -> {
            Object callResult = tryCallGeneratedJavaArrayDequeFastPath(interpretedInstance, name, args);
            if (callResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return callResult;
            }
            throw new IllegalArgumentException("Unsupported generated Java ArrayDeque method: " + name);
        });
    }

    private static InterpretedInstance generatedJavaArrayList(List<Object> values) {
        InterpretedInstance list = new InterpretedInstance(Map.of(), Map.of());
        list.fields.put("__items", new ArrayList<>(values));
        return list;
    }

    private static List<Object> generatedJavaListValues(Object value) {
        List<Object> mutable = generatedJavaMutableListValues(value);
        if (mutable != null) {
            return mutable;
        }
        Object arrayLike = JavaEsmArray.from(value);
        if (arrayLike instanceof List<?> list) {
            return new ArrayList<>(list);
        }
        return List.of();
    }

    @SuppressWarnings("unchecked")
    private static List<Object> generatedJavaMutableListValues(Object value) {
        if (value instanceof InterpretedInstance interpretedInstance) {
            List<Object> items = interpretedInstance.interpretedJavaListItems();
            traceGeneratedListExtraction(value, items, "interpreted-instance");
            return items;
        }
        if (value instanceof List<?> list) {
            List<Object> items = (List<Object>) list;
            traceGeneratedListExtraction(value, items, "java-list");
            return items;
        }
        if (value != null
                && !(value instanceof String)
                && !(value instanceof Number)
                && !(value instanceof Boolean)
                && !(value instanceof Character)
                && !(value instanceof Class<?>)) {
            Object items = tryReadField(value, "__items");
            if (items instanceof List<?> list) {
                List<Object> result = (List<Object>) list;
                traceGeneratedListExtraction(value, result, "field-__items");
                return result;
            }
            Object getterItems = tryReadPropertyGetter(value, "__items");
            if (getterItems instanceof List<?> list) {
                List<Object> result = (List<Object>) list;
                traceGeneratedListExtraction(value, result, "getter-__items");
                return result;
            }
            Object expandoItems = instanceExpandoProperty(value, "__items");
            if (expandoItems instanceof List<?> list) {
                List<Object> result = (List<Object>) list;
                traceGeneratedListExtraction(value, result, "instance-expando-__items");
                return result;
            }
            traceGeneratedListExtraction(value, null, "field-__items-miss:" + summarizeRuntimeValue(items)
                    + "; getter-__items-miss:" + summarizeRuntimeValue(getterItems));
        }
        return null;
    }

    private static Object tryCallGeneratedJavaListFastPath(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        List<Object> items = interpretedInstance.interpretedJavaListItems();
        if (items == null || !JavaEsmArray.supports(name)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return JavaEsmArray.invoke(items, name, args);
    }

    private static Object generatedJavaListNativeMethod(InterpretedInstance interpretedInstance, String name) {
        if (interpretedInstance.interpretedJavaListItems() == null || !JavaEsmArray.supports(name)) {
            return null;
        }
        return new NativeFunction("__QinJavaUtilList." + name, args -> {
            Object result = tryCallGeneratedJavaListFastPath(interpretedInstance, name, args);
            if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return result;
            }
            throw new IllegalArgumentException("Unsupported generated Java List method: " + name);
        });
    }

    private static Map<String, Object> generatedJavaHashMapEntry(Object key, Object value) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("key", key);
        entry.put("value", value);
        return entry;
    }

    private static Object generatedJavaHashMapEntryKey(Object entry) {
        if (entry instanceof Map<?, ?> map) {
            return castMap(map).get("key");
        }
        return __qin_member_get__(entry, "key");
    }

    private static Object generatedJavaHashMapEntryValue(Object entry) {
        if (entry instanceof Map<?, ?> map) {
            return castMap(map).get("value");
        }
        return __qin_member_get__(entry, "value");
    }

    private static void generatedJavaHashMapPutEntryValue(Object entry, Object value) {
        if (entry instanceof Map<?, ?> map) {
            castMap(map).put("value", value);
            return;
        }
        __qin_member_set__(entry, "value", value);
    }

    private record HashMapEntryRef(List<Object> bucket, int index, Object entry) {
    }

    private static String generatedJavaHashSetKey(Object value) {
        return "hash:" + javaValueHashCode(value);
    }

    private static Object[] directMethodBoundArguments(Object boundArguments) {
        if (boundArguments == null) {
            return new Object[0];
        }
        List<Object> values = generatedJavaMutableListValues(boundArguments);
        if (values != null) {
            return values.toArray();
        }
        if (boundArguments.getClass().isArray()) {
            int length = Array.getLength(boundArguments);
            Object[] result = new Object[length];
            for (int index = 0; index < length; index++) {
                result[index] = Array.get(boundArguments, index);
            }
            return result;
        }
        return new Object[]{boundArguments};
    }

    private static Object[] trimExtraArgumentsForFixedArity(Method method, Object[] args) {
        Object[] safeArgs = args == null ? new Object[0] : args;
        if (method == null || method.isVarArgs()) {
            return safeArgs;
        }
        int parameterCount = method.getParameterCount();
        if (safeArgs.length <= parameterCount) {
            return safeArgs;
        }
        return Arrays.copyOf(safeArgs, parameterCount);
    }

    private static String generatedTokenTextHelper(
            Object token,
            String primaryMethodName,
            String primaryPropertyName,
            String fallbackPropertyName) {
        if (token == null) {
            return "";
        }
        Object primaryMethodValue = tryCallJavaLikeMethod(token, primaryMethodName);
        if (primaryMethodValue != INTERPRETED_INSTANCE_COMPATIBILITY_MISS && primaryMethodValue != null) {
            return String.valueOf(primaryMethodValue);
        }
        Object propertyMethodValue = tryCallJavaLikeMethod(token, primaryPropertyName);
        if (propertyMethodValue != INTERPRETED_INSTANCE_COMPATIBILITY_MISS && propertyMethodValue != null) {
            return String.valueOf(propertyMethodValue);
        }
        Object primaryPropertyValue = __qin_member_get__(token, primaryPropertyName);
        if (primaryPropertyValue != null) {
            return String.valueOf(primaryPropertyValue);
        }
        Object fallbackPropertyValue = __qin_member_get__(token, fallbackPropertyName);
        return fallbackPropertyValue == null ? "" : String.valueOf(fallbackPropertyValue);
    }

    private static boolean generatedJavaHashSetKeyEquals(Object left, Object right) {
        return javaValuesEqual(left, right);
    }

    private record DirectMethodFunction(Object target, String methodName, Object[] boundArguments)
            implements QinCallable, JavaFunctionalObject {
        @Override
        public Object call(Object... callArguments) {
            return invoke(callArguments);
        }

        public Object get() {
            return invoke(new Object[0]);
        }

        public void run() {
            invoke(new Object[0]);
        }

        public Object execute() {
            return invoke(new Object[0]);
        }

        public Object apply(Object value) {
            return invoke(new Object[]{value});
        }

        public Object apply(Object left, Object right) {
            return invoke(new Object[]{left, right});
        }

        public Object apply(Object... callArguments) {
            return invoke(callArguments);
        }

        public void accept(Object value) {
            invoke(new Object[]{value});
        }

        public void accept(Object left, Object right) {
            invoke(new Object[]{left, right});
        }

        public Object accept(Object... callArguments) {
            invoke(callArguments);
            return null;
        }

        public boolean test(Object value) {
            return truthy(invoke(new Object[]{value}));
        }

        public boolean test(Object left, Object right) {
            return truthy(invoke(new Object[]{left, right}));
        }

        public boolean test(Object... callArguments) {
            return truthy(invoke(callArguments));
        }

        public Object compare(Object left, Object right) {
            return invoke(new Object[]{left, right});
        }

        private Object invoke(Object[] callArguments) {
            Object[] effectiveCallArguments = callArguments == null ? new Object[0] : callArguments;
            Object[] merged = Arrays.copyOf(boundArguments, boundArguments.length + effectiveCallArguments.length);
            System.arraycopy(effectiveCallArguments, 0, merged, boundArguments.length, effectiveCallArguments.length);
            return callMethod(target, methodName, merged);
        }
    }

    private record JavaFunctionalAdapter(Object callable) implements QinCallable, JavaFunctionalObject {
        @Override
        public Object call(Object... callArguments) {
            return callAny(callable, callArguments == null ? new Object[0] : callArguments);
        }

        public Object get() {
            return call();
        }

        public void run() {
            call();
        }

        public Object execute() {
            return call();
        }

        public Object apply(Object value) {
            return call(value);
        }

        public Object apply(Object left, Object right) {
            return call(left, right);
        }

        public Object apply(Object... callArguments) {
            return call(callArguments);
        }

        public void accept(Object value) {
            call(value);
        }

        public void accept(Object left, Object right) {
            call(left, right);
        }

        public Object accept(Object... callArguments) {
            call(callArguments);
            return null;
        }

        public boolean test(Object value) {
            return truthy(call(value));
        }

        public boolean test(Object left, Object right) {
            return truthy(call(left, right));
        }

        public boolean test(Object... callArguments) {
            return truthy(call(callArguments));
        }

        public Object compare(Object left, Object right) {
            return call(left, right);
        }
    }

    private record SubhutiRuleCacheValueEntry(Object value, int id) {
    }

    private static List<Object> subhutiRuleCacheArgumentValues(Object args) {
        Object value = unwrapExportSlotValue(args);
        if (value == null) {
            return List.of();
        }
        if (value instanceof List<?> list) {
            return new ArrayList<>(list);
        }
        Class<?> valueClass = value.getClass();
        if (valueClass.isArray()) {
            int length = Array.getLength(value);
            List<Object> values = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                values.add(Array.get(value, i));
            }
            return values;
        }
        if (value instanceof Iterable<?> iterable) {
            List<Object> values = new ArrayList<>();
            for (Object item : iterable) {
                values.add(item);
            }
            return values;
        }
        return List.of(value);
    }

    private static String formatSubhutiRuleCacheValue(Object rawValue) {
        Object value = unwrapExportSlotValue(rawValue);
        if (value == null) {
            return "null";
        }
        if (value instanceof CharSequence) {
            return value.toString();
        }
        if (value instanceof Number || value instanceof Boolean) {
            return jsString(value);
        }
        if (value instanceof List<?> list) {
            List<String> parts = new ArrayList<>(list.size());
            for (Object item : list) {
                parts.add(formatSubhutiRuleCacheValue(item));
            }
            return "[" + String.join(", ", parts) + "]";
        }
        Class<?> valueClass = value.getClass();
        if (valueClass.isArray()) {
            int length = Array.getLength(value);
            List<String> parts = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                parts.add(formatSubhutiRuleCacheValue(Array.get(value, i)));
            }
            return "[" + String.join(", ", parts) + "]";
        }
        String type = isRuntimeCallableValue(value) ? "function" : "object";
        if (hasSubhutiValueRuleCacheSemantics(value)) {
            return type + "#value:" + subhutiValueRuleCacheId(value);
        }
        return type + "#identity:" + subhutiIdentityRuleCacheId(value);
    }

    private static int subhutiIdentityRuleCacheId(Object value) {
        synchronized (SUBHUTI_RULE_CACHE_IDENTITY_IDS) {
            Integer existing = SUBHUTI_RULE_CACHE_IDENTITY_IDS.get(value);
            if (existing != null) {
                return existing;
            }
            int id = nextSubhutiRuleCacheId();
            SUBHUTI_RULE_CACHE_IDENTITY_IDS.put(value, id);
            return id;
        }
    }

    private static int subhutiValueRuleCacheId(Object value) {
        String hash = String.valueOf(__qin_java_hash_key__(value));
        List<SubhutiRuleCacheValueEntry> bucket = SUBHUTI_RULE_CACHE_VALUE_BUCKETS.computeIfAbsent(
                hash,
                ignored -> Collections.synchronizedList(new ArrayList<>()));
        synchronized (bucket) {
            for (SubhutiRuleCacheValueEntry entry : bucket) {
                if (generatedJavaHashSetKeyEquals(entry.value(), value)) {
                    return entry.id();
                }
            }
            int id = nextSubhutiRuleCacheId();
            bucket.add(new SubhutiRuleCacheValueEntry(value, id));
            return id;
        }
    }

    private static synchronized int nextSubhutiRuleCacheId() {
        return subhutiNextRuleCacheId++;
    }

    private static boolean hasSubhutiValueRuleCacheSemantics(Object value) {
        if (value == null) {
            return false;
        }
        Class<?> ownerClass = value instanceof Class<?> clazz ? clazz : value.getClass();
        return declaresNonObjectMethod(ownerClass, "hashCode", 0)
                || declaresNonObjectMethod(ownerClass, "equals", 1);
    }

    private static boolean declaresNonObjectMethod(Class<?> ownerClass, String name, int parameterCount) {
        for (Class<?> current = ownerClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Object javaValueHashCode(Object value) {
        if (value == null) {
            return 0;
        }
        Object generatedHash = generatedJavaStructuralHashCode(value);
        if (generatedHash != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return generatedHash;
        }
        if (value instanceof CharSequence text) {
            return javaStringHashCode(text.toString());
        }
        if (value instanceof Boolean bool) {
            return bool ? 1231 : 1237;
        }
        if (value instanceof Number number) {
            return number;
        }
        Object hashCode = tryCallJavaLikeMethod(value, "hashCode");
        if (hashCode != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return hashCode;
        }
        return System.identityHashCode(value);
    }

    private static boolean javaValuesEqual(Object left, Object right) {
        if (left == right) {
            return true;
        }
        if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
            return Double.compare(leftNumber.doubleValue(), rightNumber.doubleValue()) == 0
                    || Double.isNaN(leftNumber.doubleValue()) && Double.isNaN(rightNumber.doubleValue());
        }
        if (left == null || right == null) {
            return false;
        }
        if (left instanceof CharSequence || right instanceof CharSequence
                || left instanceof Boolean || right instanceof Boolean) {
            return Objects.equals(left, right);
        }
        Object generatedEqual = generatedJavaStructuralEquals(left, right);
        if (generatedEqual != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return Boolean.TRUE.equals(generatedEqual);
        }
        Object equal = tryCallJavaLikeMethod(left, "equals", right);
        if (equal != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return Boolean.TRUE.equals(equal);
        }
        return false;
    }

    private static Object generatedJavaStructuralHashCode(Object value) {
        if (value instanceof InterpretedInstance interpretedInstance
                && isGeneratedSubhutiRuleCacheKeyShape(interpretedInstance)) {
            Object storedHash = generatedJavaHashSetField(interpretedInstance, "hashCode");
            if (storedHash instanceof Number) {
                return storedHash;
            }
            return javaObjectsHash(
                    generatedJavaHashSetField(interpretedInstance, "ruleName"),
                    generatedJavaHashSetField(interpretedInstance, "cacheKeyExtra"),
                    generatedJavaHashSetField(interpretedInstance, "tokenIndex"),
                    generatedJavaHashSetField(interpretedInstance, "mode"),
                    generatedJavaHashSetField(interpretedInstance, "lastTokenName"));
        }
        if (value instanceof InterpretedInstance interpretedInstance
                && isGeneratedLexerModeShape(interpretedInstance)) {
            return javaObjectsHash(generatedJavaHashSetField(interpretedInstance, "name"));
        }
        return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
    }

    private static Object generatedJavaStructuralEquals(Object left, Object right) {
        if (left instanceof InterpretedInstance leftInstance
                && right instanceof InterpretedInstance rightInstance
                && isGeneratedSubhutiRuleCacheKeyShape(leftInstance)
                && isGeneratedSubhutiRuleCacheKeyShape(rightInstance)) {
            return numericInt(generatedJavaHashSetField(leftInstance, "tokenIndex"))
                    == numericInt(generatedJavaHashSetField(rightInstance, "tokenIndex"))
                    && Objects.equals(
                    generatedJavaHashSetField(leftInstance, "ruleName"),
                    generatedJavaHashSetField(rightInstance, "ruleName"))
                    && Objects.equals(
                    generatedJavaHashSetField(leftInstance, "cacheKeyExtra"),
                    generatedJavaHashSetField(rightInstance, "cacheKeyExtra"))
                    && generatedJavaHashSetField(leftInstance, "mode") == generatedJavaHashSetField(rightInstance, "mode")
                    && Objects.equals(
                    generatedJavaHashSetField(leftInstance, "lastTokenName"),
                    generatedJavaHashSetField(rightInstance, "lastTokenName"));
        }
        if (left instanceof InterpretedInstance leftInstance
                && right instanceof InterpretedInstance rightInstance
                && isGeneratedLexerModeShape(leftInstance)
                && isGeneratedLexerModeShape(rightInstance)) {
            return Objects.equals(
                    generatedJavaHashSetField(leftInstance, "name"),
                    generatedJavaHashSetField(rightInstance, "name"));
        }
        return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
    }

    private static boolean isGeneratedSubhutiRuleCacheKeyShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.hasOwnField("ruleName")
                && interpretedInstance.hasOwnField("cacheKeyExtra")
                && interpretedInstance.hasOwnField("tokenIndex")
                && interpretedInstance.hasOwnField("mode")
                && interpretedInstance.hasOwnField("lastTokenName")
                && interpretedInstance.hasOwnField("hashCode")
                && interpretedInstance.methods.containsKey("hashCode")
                && interpretedInstance.methods.containsKey("equals");
    }

    private static boolean isGeneratedLexerModeShape(InterpretedInstance interpretedInstance) {
        return interpretedInstance.hasOwnField("name")
                && interpretedInstance.methods.containsKey("isDefault")
                && interpretedInstance.methods.containsKey("hashCode")
                && interpretedInstance.methods.containsKey("equals");
    }

    private static int numericInt(Object value) {
        return value instanceof Number number ? number.intValue() : 0;
    }

    private static double javaObjectsHash(Object... values) {
        double result = 1.0d;
        for (Object value : values) {
            Object hash = javaValueHashCode(value);
            result = result * 31.0d + (hash instanceof Number number
                    ? number.doubleValue()
                    : javaStringHashCode(String.valueOf(hash)));
        }
        return result;
    }

    private static Object tryCallJavaLikeMethod(Object target, String name, Object... args) {
        target = unwrapExportSlotValue(target);
        if (target instanceof InterpretedInstance interpretedInstance) {
            Object method = interpretedInstance.getMethod(name);
            if (method != null) {
                return callRuntimeMethodValue(interpretedInstance, method, args);
            }
            Object value = interpretedInstance.get(name);
            if (isRuntimeCallableValue(value)) {
                return callRuntimeMethodValue(interpretedInstance, value, args);
            }
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Object directJavaMethod = tryCallDirectJavaNoArgMethod(target, name, args);
        if (directJavaMethod != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return directJavaMethod;
        }
        Object value = __qin_member_get__(target, name);
        if (isRuntimeCallableValue(value)) {
            return callAny(bindRuntimeCallableThis(value, target), args);
        }
        return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
    }

    private static Object tryCallDirectJavaNoArgMethod(Object target, String name, Object[] args) {
        if (target == null || args.length != 0 || target instanceof Map<?, ?> || target instanceof QinRuntimeObject) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Method method = findCompatibleMethod(
                target instanceof Class<?> clazz ? clazz : target.getClass(),
                name,
                0,
                target instanceof Class<?>);
        if (method == null) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        try {
            return method.invoke(target instanceof Class<?> ? null : target);
        } catch (IllegalAccessException | InvocationTargetException error) {
            throw new IllegalArgumentException("Failed to invoke Java-like method: "
                    + target.getClass().getName() + "." + name, error);
        }
    }

    private static int javaStringHashCode(String value) {
        int hash = 0;
        for (int index = 0; index < value.length(); index++) {
            hash = 31 * hash + value.charAt(index);
        }
        return hash;
    }

    private static Object tryCallInterpretedInstanceCompatibilityMethod(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        Object structuralParamsResult = tryCallStructuralParamsInterpretedInstanceMethod(
                interpretedInstance,
                name,
                args);
        if (structuralParamsResult != STRUCTURAL_PARAMS_MISS) {
            return structuralParamsResult;
        }
        if ("consume".equals(name)) {
            if (args.length == 1 && interpretedInstance.hasCallableMember("token")) {
                return callMethod(interpretedInstance, "token", args);
            }
            if (args.length == 2 && interpretedInstance.hasCallableMember("_consumeToken")) {
                return callMethod(interpretedInstance, "_consumeToken", args);
            }
        }
        return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
    }

    private static Object tryCallStructuralParamsInterpretedInstanceMethod(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (!isStructuralParamsInterpretedInstance(interpretedInstance)) {
            return STRUCTURAL_PARAMS_MISS;
        }
        if (args.length == 0) {
            return switch (name) {
                case "in" -> readInterpretedStructuralParam(interpretedInstance, true, "In", "in", "__qin_in");
                case "yield" -> readInterpretedStructuralParam(interpretedInstance, false, "Yield", "yield", "__qin_yield");
                case "await" -> readInterpretedStructuralParam(interpretedInstance, false, "Await", "await", "__qin_await");
                case "tagged" -> readInterpretedStructuralParam(interpretedInstance, false, "Tagged", "tagged");
                case "returnAllowed" -> readInterpretedStructuralParam(
                        interpretedInstance,
                        false,
                        "Return",
                        "ReturnAllowed",
                        "returnAllowed");
                case "isDefault" -> readInterpretedStructuralParam(
                        interpretedInstance,
                        false,
                        "Default",
                        "IsDefault",
                        "isDefault",
                        "default");
                case "expressionParams" -> structuralExpressionParams(structuralParamsMap(interpretedInstance));
                default -> STRUCTURAL_PARAMS_MISS;
            };
        }
        if (args.length == 1) {
            Map<String, Object> map = structuralParamsMap(interpretedInstance);
            return switch (name) {
                case "withIn" -> copyStructuralParam(map, "In", args[0]);
                case "withYield" -> copyStructuralParam(map, "Yield", args[0]);
                case "withAwait" -> copyStructuralParam(map, "Await", args[0]);
                default -> STRUCTURAL_PARAMS_MISS;
            };
        }
        return STRUCTURAL_PARAMS_MISS;
    }

    private static boolean isStructuralParamsInterpretedInstance(InterpretedInstance interpretedInstance) {
        return interpretedInstance.hasOwnField("In")
                || interpretedInstance.hasOwnField("in")
                || interpretedInstance.hasOwnField("__qin_in")
                || interpretedInstance.hasOwnField("Yield")
                || interpretedInstance.hasOwnField("yield")
                || interpretedInstance.hasOwnField("__qin_yield")
                || interpretedInstance.hasOwnField("Await")
                || interpretedInstance.hasOwnField("await")
                || interpretedInstance.hasOwnField("__qin_await")
                || interpretedInstance.hasOwnField("Return")
                || interpretedInstance.hasOwnField("returnAllowed")
                || interpretedInstance.hasOwnField("Default")
                || interpretedInstance.hasOwnField("isDefault")
                || interpretedInstance.hasOwnField("Tagged")
                || interpretedInstance.hasOwnField("tagged");
    }

    private static Object readInterpretedStructuralParam(
            InterpretedInstance interpretedInstance,
            Object defaultValue,
            String... keys) {
        for (String key : keys) {
            if (interpretedInstance.hasOwnField(key)) {
                return JavaEsmObject.resolveStoredPropertyValue(interpretedInstance.getOwnField(key));
            }
        }
        return defaultValue;
    }

    private static Map<String, Object> structuralParamsMap(InterpretedInstance interpretedInstance) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("In", readInterpretedStructuralParam(interpretedInstance, true, "In", "in", "__qin_in"));
        map.put("Yield", readInterpretedStructuralParam(interpretedInstance, false, "Yield", "yield", "__qin_yield"));
        map.put("Await", readInterpretedStructuralParam(interpretedInstance, false, "Await", "await", "__qin_await"));
        map.put("Return", readInterpretedStructuralParam(
                interpretedInstance,
                false,
                "Return",
                "ReturnAllowed",
                "returnAllowed"));
        map.put("Default", readInterpretedStructuralParam(
                interpretedInstance,
                false,
                "Default",
                "IsDefault",
                "isDefault",
                "default"));
        map.put("Tagged", readInterpretedStructuralParam(interpretedInstance, false, "Tagged", "tagged"));
        return map;
    }

    private static Object callBuiltinFunction(String builtinName, Object[] args) {
        return switch (builtinName) {
            case "String" -> args.length == 0 ? "" : jsString(args[0]);
            case "Number" -> args.length == 0 ? 0.0d : toJsNumber(args[0]);
            case "Boolean" -> args.length != 0 && truthy(args[0]);
            case "Symbol" -> JavaEsmSymbol.create(args.length == 0 ? null : args[0]);
            case "Array" -> new ArrayList<>(List.of(args));
            case "Object" -> {
                if (args.length == 0 || args[0] == null) {
                    yield new LinkedHashMap<String, Object>();
                }
                yield args[0];
            }
            case "RegExp", "Date", "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError" ->
                    construct(builtinName, args);
            default -> BUILTIN_MISS;
        };
    }

    static Map<String, Object> __qin_own_enumerable_entries__(Object value) {
        value = unwrapExportSlotValue(value);
        if (value instanceof InterpretedInstance instance) {
            return instance.ownEnumerableProperties();
        }
        return null;
    }

    static Boolean __qin_has_own_property__(Object value, Object property) {
        value = unwrapExportSlotValue(value);
        if (value instanceof InterpretedInstance instance) {
            return instance.hasOwnProperty(propertyKey(property));
        }
        return null;
    }

    private static Object callMethod(Object target, Object methodName, Object... args) {
        Object rawTarget = target;
        target = unwrapExportSlotValue(target);
        if (target == null) {
            throw new IllegalArgumentException("Cannot call method on null: method="
                    + methodName
                    + "; rawTarget="
                    + summarizeRuntimeValue(rawTarget)
                    + "; args="
                    + summarizeRuntimeValue(Arrays.asList(args))
                    + "; stack="
                    + runtimeStackHint()
                    + "; recentCalls="
                    + interpretedCallStackSnapshot());
        }
        String name = String.valueOf(methodName);
        Object generatedNoArgResult = tryCallGeneratedJsNoArgMethod(target, name, args);
        if (generatedNoArgResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return generatedNoArgResult;
        }
        Object generatedRegexPatternClassResult = tryCallGeneratedJavaUtilRegexPatternClassFastPath(target, name, args);
        if (generatedRegexPatternClassResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return generatedRegexPatternClassResult;
        }
        if (target instanceof InterpretedInstance interpretedInstance) {
            Object generatedCaffeineResult = tryCallGeneratedCaffeineCacheFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedCaffeineResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedCaffeineResult;
            }
            Object generatedHashSetResult = tryCallGeneratedJavaHashSetFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedHashSetResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedHashSetResult;
            }
            Object generatedTreeSetResult = tryCallGeneratedJavaTreeSetFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedTreeSetResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedTreeSetResult;
            }
            Object generatedHashMapResult = tryCallGeneratedJavaHashMapFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedHashMapResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedHashMapResult;
            }
            Object generatedArrayDequeResult = tryCallGeneratedJavaArrayDequeFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedArrayDequeResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedArrayDequeResult;
            }
            Object generatedSubhutiCstResult = tryCallGeneratedSubhutiCstFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedSubhutiCstResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedSubhutiCstResult;
            }
            Object generatedSubhutiCreateTokenResult = tryCallGeneratedSubhutiCreateTokenFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedSubhutiCreateTokenResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedSubhutiCreateTokenResult;
            }
            Object generatedSubhutiMatchTokenResult = tryCallGeneratedSubhutiMatchTokenFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedSubhutiMatchTokenResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedSubhutiMatchTokenResult;
            }
            Object generatedTokenCacheEntryResult = tryCallGeneratedTokenCacheEntryFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedTokenCacheEntryResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedTokenCacheEntryResult;
            }
            Object generatedRegexPatternResult = tryCallGeneratedJavaUtilRegexPatternFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedRegexPatternResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedRegexPatternResult;
            }
            Object generatedSubhutiLexerResult = tryCallGeneratedSubhutiLexerFastPath(
                    interpretedInstance,
                    name,
                    args);
            if (generatedSubhutiLexerResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedSubhutiLexerResult;
            }
            Object generatedJavaListResult = tryCallGeneratedJavaListFastPath(interpretedInstance, name, args);
            if (generatedJavaListResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return generatedJavaListResult;
            }
        }
        Object builtinResult = tryCallBuiltinNamespace(target, name, args);
        if (builtinResult != BUILTIN_MISS) {
            return builtinResult;
        }
        if (target instanceof CharSequence text && JavaEsmString.supports(name)) {
            return JavaEsmString.invoke(text, name, args);
        }
        if (target instanceof JavaEsmRegExp regexp && regexp.supports(name)) {
            return regexp.invoke(name, args);
        }
        if (target instanceof JavaEsmTypedArray typedArray) {
            Object value = typedArray.memberGet(methodName);
            if (value != null) {
                return callRuntimeMethodValue(target, value, args);
            }
        }
        if (target instanceof JavaEsmSetObject setObject && Objects.equals(methodName, JavaEsmSymbol.iterator())) {
            return setObject.values().iterator();
        }
        if (target instanceof JavaEsmMapObject mapObject && Objects.equals(methodName, JavaEsmSymbol.iterator())) {
            return mapObject.entries().iterator();
        }
        if (target instanceof Constructor<?> constructor) {
            Object javaConstructorResult = tryCallJavaConstructorReflectionFastPath(constructor, name, args);
            if (javaConstructorResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return javaConstructorResult;
            }
        }
        if (target instanceof Class<?> clazz) {
            Object javaClassResult = tryCallJavaClassReflectionFastPath(clazz, name, args);
            if (javaClassResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return javaClassResult;
            }
        }
        if (target instanceof CharSequence text
                && "String".contentEquals(text)
                && JavaEsmString.supportsStatic(name)) {
            return JavaEsmString.invokeStatic(name, args);
        }
        if (target instanceof Method method && "apply".equals(name)) {
            Object receiver = args.length > 0 ? args[0] : null;
            Object[] applyArgs = args.length > 1 ? runtimeSpreadValuesToArray(args[1]) : new Object[0];
            return callRuntimeMethodValue(receiver, method, applyArgs);
        }
        if (target instanceof Method method && "call".equals(name)) {
            Object receiver = args.length > 0 ? args[0] : null;
            Object[] callArgs = args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new Object[0];
            return callRuntimeMethodValue(receiver, method, callArgs);
        }
        if (target instanceof Method method && "bind".equals(name)) {
            Object receiver = args.length > 0 ? args[0] : null;
            Object[] boundArgs = args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new Object[0];
            return new NativeFunction(method.getName() + ".bound", callArgs -> {
                Object[] combined = Arrays.copyOf(boundArgs, boundArgs.length + callArgs.length);
                System.arraycopy(callArgs, 0, combined, boundArgs.length, callArgs.length);
                return callRuntimeMethodValue(receiver, method, trimExtraArgumentsForFixedArity(method, combined));
            });
        }
        if (target instanceof PrototypeMethodCallable prototypeMethod && "apply".equals(name)) {
            Object receiver = args.length > 0 ? args[0] : null;
            Object[] applyArgs = args.length > 1 ? runtimeSpreadValuesToArray(args[1]) : new Object[0];
            return invokePrototypeMethodCallable(receiver, prototypeMethod, applyArgs);
        }
        if (target instanceof PrototypeMethodCallable prototypeMethod && "call".equals(name)) {
            Object receiver = args.length > 0 ? args[0] : null;
            Object[] callArgs = args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new Object[0];
            return invokePrototypeMethodCallable(receiver, prototypeMethod, callArgs);
        }
        if (target instanceof PrototypeMethodCallable prototypeMethod && "bind".equals(name)) {
            Object receiver = args.length > 0 ? args[0] : null;
            Object[] boundArgs = args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new Object[0];
            return new NativeFunction(prototypeMethod.method().getName() + ".bound", callArgs -> {
                Object[] combined = Arrays.copyOf(boundArgs, boundArgs.length + callArgs.length);
                System.arraycopy(callArgs, 0, combined, boundArgs.length, callArgs.length);
                return invokePrototypeMethodCallable(
                        receiver,
                        prototypeMethod,
                        trimExtraArgumentsForFixedArity(prototypeMethod.method(), combined));
            });
        }
        if (target instanceof List<?> list && Objects.equals(methodName, JavaEsmSymbol.iterator())) {
            return list.iterator();
        }
        if (target instanceof Number number && JavaEsmNumber.supports(name)) {
            return JavaEsmNumber.invoke(number, name, args);
        }
        if (target instanceof List<?> list && JavaEsmArray.supports(name)) {
            return JavaEsmArray.invoke(list, name, args);
        }
        if (target instanceof Collection<?> collection) {
            Object javaCollectionResult = tryCallJavaCollectionFastPath(collection, name, args);
            if (javaCollectionResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return javaCollectionResult;
            }
        }
        if (target.getClass().isArray() && JavaEsmArray.supports(name)) {
            Object arrayLike = JavaEsmArray.from(target);
            if (arrayLike instanceof List<?> list) {
                return JavaEsmArray.invoke(list, name, args);
            }
        }
        if (target instanceof Map.Entry<?, ?> mapEntry) {
            Object mapEntryResult = tryCallJavaMapEntryFastPath(mapEntry, name, args);
            if (mapEntryResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return mapEntryResult;
            }
        }
        if (target instanceof Map<?, ?> map) {
            Object mapEntryRecordResult = tryCallGeneratedMapEntryRecordFastPath(map, name, args);
            if (mapEntryRecordResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return mapEntryRecordResult;
            }
            Object javaMapResult = tryCallJavaMapFastPath(map, name, args);
            if (javaMapResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return javaMapResult;
            }
        }
        if (target instanceof QinRuntimeObject runtimeObject) {
            if (target instanceof InterpretedInstance interpretedInstance) {
                Object generatedCaffeineResult = tryCallGeneratedCaffeineCacheFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedCaffeineResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedCaffeineResult;
                }
                Object generatedHashSetResult = tryCallGeneratedJavaHashSetFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedHashSetResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedHashSetResult;
                }
                Object generatedTreeSetResult = tryCallGeneratedJavaTreeSetFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedTreeSetResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedTreeSetResult;
                }
                Object generatedHashMapResult = tryCallGeneratedJavaHashMapFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedHashMapResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedHashMapResult;
                }
                Object generatedArrayDequeResult = tryCallGeneratedJavaArrayDequeFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedArrayDequeResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedArrayDequeResult;
                }
                Object generatedSubhutiCstResult = tryCallGeneratedSubhutiCstFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedSubhutiCstResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedSubhutiCstResult;
                }
                Object generatedSubhutiCreateTokenResult = tryCallGeneratedSubhutiCreateTokenFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedSubhutiCreateTokenResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedSubhutiCreateTokenResult;
                }
                Object generatedSubhutiMatchTokenResult = tryCallGeneratedSubhutiMatchTokenFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedSubhutiMatchTokenResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedSubhutiMatchTokenResult;
                }
                Object generatedTokenCacheEntryResult = tryCallGeneratedTokenCacheEntryFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedTokenCacheEntryResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedTokenCacheEntryResult;
                }
                Object generatedRegexPatternResult = tryCallGeneratedJavaUtilRegexPatternFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedRegexPatternResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedRegexPatternResult;
                }
                Object generatedSubhutiLexerResult = tryCallGeneratedSubhutiLexerFastPath(
                        interpretedInstance,
                        name,
                        args);
                if (generatedSubhutiLexerResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedSubhutiLexerResult;
                }
                Object generatedJavaListResult = tryCallGeneratedJavaListFastPath(interpretedInstance, name, args);
                if (generatedJavaListResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return generatedJavaListResult;
                }
                Object compatibilityResult = tryCallInterpretedInstanceCompatibilityMethod(
                        interpretedInstance,
                        name,
                        args);
                if (compatibilityResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return compatibilityResult;
                }
                if (isJavaFunctionalAdapterMethod(name, args.length)) {
                    Object adapterMethod = interpretedInstance.getOwnField(name);
                    if (isRuntimeCallableValue(adapterMethod)) {
                        return callRuntimeMethodValue(
                                target,
                                adapterMethod,
                                "apply".equals(name) ? args : new Object[0]);
                    }
                    Object alternativeCallable = interpretedInstance.get("alt");
                    if (isRuntimeCallableValue(alternativeCallable)) {
                        return callRuntimeMethodValue(
                                target,
                                alternativeCallable,
                                "apply".equals(name) ? args : new Object[0]);
                    }
                }
                Object methodValue = interpretedInstance.getMethod(name);
                if (methodValue != null) {
                    return callRuntimeMethodValue(target, methodValue, args);
                }
            }
            Object value = runtimeObject.get(methodName);
            if (value != null) {
                return callRuntimeMethodValue(target, value, args);
            }
            Object builtinObjectMethod = tryCallObjectPrototypeMethod(target, name, args);
            if (builtinObjectMethod != BUILTIN_MISS) {
                return builtinObjectMethod;
            }
            if (target instanceof InterpretedInstance interpretedInstance) {
                Object compatibilityResult = tryCallInterpretedInstanceCompatibilityMethod(
                        interpretedInstance,
                        name,
                        args);
                if (compatibilityResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return compatibilityResult;
                }
                Object fieldAccessorResult = tryCallInterpretedInstanceFieldAccessor(
                        interpretedInstance,
                        name,
                        args);
                if (fieldAccessorResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                    return fieldAccessorResult;
                }
                Object javaSuperInstance = interpretedInstance.javaSuperInstance();
                if (javaSuperInstance != null) {
                    return callMethod(javaSuperInstance, name, args);
                }
                throw new IllegalArgumentException(
                        "Unknown interpreted instance method: "
                                + name + "/" + args.length
                                + "; methods=" + interpretedInstance.methodNames()
                                + "; fields=" + interpretedInstance.fieldNames()
                                + "; accessors=" + interpretedInstance.accessorNames());
            }
        }
        if (target instanceof InterpretedFunction interpretedFunction
                && isJavaFunctionalAdapterMethod(name, args.length)) {
            Object receiver = interpretedFunction.recoverClassMemberFunctionalReceiver();
            InterpretedFunction callable = receiver == null ? interpretedFunction : interpretedFunction.bindThis(receiver);
            return callable.call("apply".equals(name) ? args : new Object[0]);
        }
        if (target instanceof Map<?, ?> map) {
            Object mapEntryRecordResult = tryCallGeneratedMapEntryRecordFastPath(map, name, args);
            if (mapEntryRecordResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                return mapEntryRecordResult;
            }
            Object javaUtilObjectsResult = tryCallJavaUtilObjectsMapMethod(map, name, args);
            if (javaUtilObjectsResult != BUILTIN_MISS) {
                return javaUtilObjectsResult;
            }
            Object javaLangStringResult = tryCallJavaLangStringMapMethod(map, name, args);
            if (javaLangStringResult != BUILTIN_MISS) {
                return javaLangStringResult;
            }
            if (isModuleNamespaceMap(map)) {
                Object recoveredReceiverResult = tryCallRecoveredInstanceReceiver(name, args);
                if (recoveredReceiverResult != RECOVERED_RECEIVER_MISS) {
                    return recoveredReceiverResult;
                }
            }
            Object value = JavaEsmObject.resolveStoredPropertyValue(castMap(map).get(propertyKey(methodName)));
            if (value != null) {
                return callRuntimeMethodValue(target, value, args);
            }
            if (isJavaFunctionalAdapterMethod(name, args.length)) {
                Object alternativeCallable = JavaEsmObject.resolveStoredPropertyValue(castMap(map).get(propertyKey("alt")));
                if (isRuntimeCallableValue(alternativeCallable)) {
                    return callRuntimeMethodValue(
                            target,
                            alternativeCallable,
                            "apply".equals(name) ? args : new Object[0]);
                }
            }
            Object structuralParamsResult = tryCallStructuralParamsMapMethod(map, name, args);
            if (structuralParamsResult != STRUCTURAL_PARAMS_MISS) {
                return structuralParamsResult;
            }
            Object recoveredReceiverResult = tryCallRecoveredInstanceReceiver(name, args);
            if (recoveredReceiverResult != RECOVERED_RECEIVER_MISS) {
                return recoveredReceiverResult;
            }
        }
        Object generatedUnmodifiableMapResult = tryCallGeneratedJavaUnmodifiableMapFacadeFastPath(target, name, args);
        if (generatedUnmodifiableMapResult != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return generatedUnmodifiableMapResult;
        }
        if (target instanceof Class<?> clazz) {
            Object classMethodResult = tryCallJavaClassInstanceMethod(clazz, name, args);
            if (classMethodResult != BUILTIN_MISS) {
                return classMethodResult;
            }
        }
        Object javaObjectIntrinsicResult = tryCallJavaObjectIntrinsicMethod(target, name, args);
        if (javaObjectIntrinsicResult != BUILTIN_MISS) {
            return javaObjectIntrinsicResult;
        }
        Class<?> ownerClass = target instanceof Class<?> clazz ? clazz : target.getClass();
        boolean staticOnly = target instanceof Class<?>;
        Method method = findCompatibleMethod(ownerClass, name, args, staticOnly);
        if (method == null) {
            throw new IllegalArgumentException(
                    "Unknown method: "
                            + ownerClass.getName() + "." + name + "/" + args.length
                            + "; target=" + summarizeRuntimeValue(target)
                            + "; args=" + describeArgs(args));
        }
        try {
            Object[] invokeArgs = method.isVarArgs()
                    ? adaptVarArgs(args, method.getParameterTypes(), method.getGenericParameterTypes())
                    : coerceArguments(args, method.getParameterTypes(), method.getGenericParameterTypes());
            return method.invoke(staticOnly ? null : target, invokeArgs);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException(
                    "Failed to adapt method arguments: "
                            + ownerClass.getName() + "." + name + "/" + args.length
                            + "; parameterTypes=" + Arrays.toString(method.getParameterTypes())
                            + "; args=" + describeArgs(args),
                    error);
        } catch (IllegalAccessException error) {
            throw new IllegalArgumentException(
                    "Failed to invoke method: "
                            + ownerClass.getName()
                            + "."
                            + name
                            + reflectionFailureSummary(error),
                    error);
        } catch (InvocationTargetException error) {
            Throwable cause = invocationCause(error);
            throw new IllegalArgumentException(
                    "Failed to invoke method: "
                            + ownerClass.getName()
                            + "."
                            + name
                            + reflectionFailureSummary(cause),
                    cause);
        }
    }

    private static Object tryCallJavaObjectIntrinsicMethod(Object target, String name, Object[] args) {
        return switch (name) {
            case "equals" -> {
                if (args.length != 1) {
                    yield BUILTIN_MISS;
                }
                yield target == args[0] || target.equals(args[0]);
            }
            case "hashCode" -> {
                if (args.length != 0) {
                    yield BUILTIN_MISS;
                }
                yield target.hashCode();
            }
            case "toString" -> {
                if (args.length != 0) {
                    yield BUILTIN_MISS;
                }
                yield String.valueOf(target);
            }
            default -> BUILTIN_MISS;
        };
    }

    private static Object tryCallGeneratedJsNoArgMethod(Object target, String name, Object[] args) {
        if (args.length != 0 || target instanceof InterpretedInstance || target instanceof Map<?, ?>) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Class<?> ownerClass = target instanceof Class<?> clazz ? clazz : target.getClass();
        if (!isGeneratedJsClass(ownerClass)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Method method = findCompatibleMethod(ownerClass, name, 0, target instanceof Class<?>);
        if (method == null) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        try {
            if (method.isVarArgs()) {
                return method.invoke(target instanceof Class<?> ? null : target, (Object) new Object[0]);
            }
            return method.invoke(target instanceof Class<?> ? null : target);
        } catch (IllegalAccessException | InvocationTargetException error) {
            throw new IllegalArgumentException("Failed to invoke generated JS no-arg method: "
                    + ownerClass.getName() + "." + name, error);
        }
    }

    private static Object tryCallJavaClassReflectionFastPath(Class<?> clazz, String name, Object[] args) {
        if (("getDeclaredConstructor".equals(name) || "getConstructor".equals(name)) && args.length == 0) {
            try {
                Constructor<?> constructor = "getConstructor".equals(name)
                        ? clazz.getConstructor()
                        : clazz.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor;
            } catch (ReflectiveOperationException error) {
                if (isGeneratedJsClass(clazz)) {
                    Constructor<?> generatedConstructor = generatedJsClassConstructorForArity(clazz, args.length);
                    if (generatedConstructor != null) {
                        generatedConstructor.setAccessible(true);
                        return generatedConstructor;
                    }
                }
                throw new IllegalArgumentException(
                    "Failed to resolve constructor: " + clazz.getName() + "." + name + "/" + args.length,
                    error);
            }
        }
        return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
    }

    private static Constructor<?> generatedJsClassConstructorForArity(Class<?> clazz, int arity) {
        Constructor<?> best = null;
        for (Constructor<?> constructor : clazz.getDeclaredConstructors()) {
            if (constructor.isVarArgs() || constructor.getParameterCount() < arity) {
                continue;
            }
            if (best == null || constructor.getParameterCount() < best.getParameterCount()) {
                best = constructor;
            }
        }
        return best;
    }

    private static Object tryCallJavaConstructorReflectionFastPath(
            Constructor<?> constructor,
            String name,
            Object[] args) {
        if (!"newInstance".equals(name)) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        try {
            constructor.setAccessible(true);
            if (isGeneratedJsClass(constructor.getDeclaringClass())) {
                if (constructor.getParameterCount() == 1
                        && constructor.getParameterTypes()[0].isArray()
                        && Object.class.equals(constructor.getParameterTypes()[0].getComponentType())) {
                    return constructor.newInstance((Object) args);
                }
                Object[] paddedArgs = Arrays.copyOf(args, constructor.getParameterCount());
                return constructor.newInstance(coerceArguments(paddedArgs, constructor.getParameterTypes()));
            }
            Object[] adaptedArgs = constructor.isVarArgs()
                    ? adaptVarArgs(args, constructor.getParameterTypes(), constructor.getGenericParameterTypes())
                    : coerceArguments(args, constructor.getParameterTypes());
            return constructor.newInstance(adaptedArgs);
        } catch (ReflectiveOperationException | IllegalArgumentException error) {
            throw new IllegalArgumentException(
                    "Failed to invoke constructor: " + constructor + "/" + args.length,
                    error);
        }
    }

    private static Object tryCallJavaCollectionFastPath(Collection<?> collection, String name, Object[] args) {
        return switch (name) {
            case "isEmpty" -> args.length == 0
                    ? collection.isEmpty()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "size" -> args.length == 0
                    ? collection.size()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "contains" -> args.length == 1
                    ? collection.contains(args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "iterator" -> args.length == 0
                    ? collection.iterator()
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    @SuppressWarnings("unchecked")
    private static Object tryCallJavaMapFastPath(Map<?, ?> map, String name, Object[] args) {
        Map<Object, Object> mutableView = (Map<Object, Object>) map;
        return switch (name) {
            case "get" -> args.length == 1 ? mutableView.get(args[0]) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getOrDefault" -> args.length == 2
                    ? mutableView.getOrDefault(args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "containsKey" -> args.length == 1
                    ? mutableView.containsKey(args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "put" -> args.length == 2
                    ? mutableView.put(args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "putIfAbsent" -> args.length == 2
                    ? mutableView.putIfAbsent(args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "remove" -> args.length == 1 ? mutableView.remove(args[0]) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "values" -> args.length == 0 ? new ArrayList<>(mutableView.values()) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "keySet", "keys" -> args.length == 0
                    ? new ArrayList<>(mutableView.keySet())
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "entrySet" -> args.length == 0
                    ? new ArrayList<>(mutableView.entrySet())
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "size" -> args.length == 0 ? (double) mutableView.size() : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "isEmpty" -> args.length == 0 ? mutableView.isEmpty() : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "clear" -> {
                if (args.length != 0) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                mutableView.clear();
                yield null;
            }
            case "forEach" -> {
                if (args.length != 1) {
                    yield INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                }
                for (Map.Entry<Object, Object> entry : mutableView.entrySet()) {
                    callAny(args[0], entry.getKey(), entry.getValue());
                }
                yield null;
            }
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static Object tryCallGeneratedMapEntryRecordFastPath(Map<?, ?> map, String name, Object[] args) {
        if (args.length != 0) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        if ("getKey".equals(name) && hasGeneratedMapEntrySlot(map, "0", "0.0")) {
            return generatedMapEntrySlot(map, "0", "0.0");
        }
        if ("getValue".equals(name) && hasGeneratedMapEntrySlot(map, "1", "1.0")) {
            return generatedMapEntrySlot(map, "1", "1.0");
        }
        return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
    }

    private static Object javaMapNativeMethod(Map<?, ?> map, String name) {
        return switch (name) {
            case "get",
                    "getOrDefault",
                    "containsKey",
                    "put",
                    "putIfAbsent",
                    "remove",
                    "values",
                    "keySet",
                    "keys",
                    "entrySet",
                    "size",
                    "isEmpty",
                    "clear",
                    "forEach" ->
                    new NativeFunction("java.util.Map." + name, args -> {
                        Object result = tryCallJavaMapFastPath(map, name, args);
                        if (result != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
                            return result;
                        }
                        throw new IllegalArgumentException("Unsupported Java Map method call: "
                                + name + "/" + args.length);
                    });
            default -> BUILTIN_MISS;
        };
    }

    private static Object tryCallJavaMapEntryFastPath(Map.Entry<?, ?> entry, String name, Object[] args) {
        if (args.length != 0) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        return switch (name) {
            case "getKey" -> entry.getKey();
            case "getValue" -> entry.getValue();
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static boolean hasGeneratedMapEntrySlot(Map<?, ?> map, String integerKey, String generatedKey) {
        return map.containsKey(integerKey) || map.containsKey(generatedKey);
    }

    private static Object generatedMapEntrySlot(Map<?, ?> map, String integerKey, String generatedKey) {
        return map.containsKey(integerKey) ? map.get(integerKey) : map.get(generatedKey);
    }

    private static Object tryCallGeneratedJavaUnmodifiableMapFacadeFastPath(Object target, String name, Object[] args) {
        if (target == null || !"__QinJavaUtilUnmodifiableMap".equals(target.getClass().getSimpleName())) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Object source = tryReadField(target, "__source");
        if (source == INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Map<Object, Object> map = runtimeMapCopy(JavaEsmObject.resolveStoredPropertyValue(source));
        return switch (name) {
            case "get" -> args.length == 1 ? map.get(args[0]) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "getOrDefault" -> args.length == 2
                    ? map.getOrDefault(args[0], args[1])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "containsKey" -> args.length == 1
                    ? map.containsKey(args[0])
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "values" -> args.length == 0
                    ? new ArrayList<>(map.values())
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "keySet", "keys" -> args.length == 0
                    ? new ArrayList<>(map.keySet())
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "entrySet" -> args.length == 0
                    ? new ArrayList<>(map.entrySet())
                    : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "size" -> args.length == 0 ? (double) map.size() : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            case "isEmpty" -> args.length == 0 ? map.isEmpty() : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        };
    }

    private static Object tryCallJavaClassInstanceMethod(Class<?> clazz, String name, Object[] args) {
        if (args.length == 0) {
            return switch (name) {
                case "getName" -> clazz.getName();
                case "getSimpleName" -> clazz.getSimpleName();
                case "getSuperclass" -> clazz.getSuperclass();
                case "toString" -> clazz.toString();
                default -> BUILTIN_MISS;
            };
        }
        if (args.length == 1) {
            return switch (name) {
                case "isInstance" -> clazz.isInstance(args[0]);
                case "cast" -> clazz.cast(args[0]);
                default -> BUILTIN_MISS;
            };
        }
        return BUILTIN_MISS;
    }

    private static Object tryCallInterpretedInstanceFieldAccessor(
            InterpretedInstance interpretedInstance,
            String name,
            Object[] args) {
        if (args.length == 1 && name.length() > 3 && name.startsWith("set")) {
            String fieldName = decapitalizeJavaBeanName(name.substring(3));
            if (interpretedInstance.hasOwnField(fieldName)) {
                interpretedInstance.set(fieldName, args[0]);
                return null;
            }
        }
        if (args.length == 0 && name.length() > 3 && name.startsWith("get")) {
            String fieldName = decapitalizeJavaBeanName(name.substring(3));
            if (interpretedInstance.hasOwnField(fieldName)) {
                return interpretedInstance.get(fieldName);
            }
        }
        if (args.length == 0 && name.length() > 2 && name.startsWith("is")) {
            String fieldName = decapitalizeJavaBeanName(name.substring(2));
            if (interpretedInstance.hasOwnField(fieldName)) {
                return interpretedInstance.get(fieldName);
            }
        }
        return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
    }

    private static Object tryCallJavaUtilObjectsMapMethod(Map<?, ?> rawMap, String name, Object[] args) {
        Map<String, Object> map = castMap(rawMap);
        if (!map.containsKey("hash")
                || !map.containsKey("hashCode")
                || !map.containsKey("equals")) {
            return BUILTIN_MISS;
        }
        return switch (name) {
            case "equals" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                yield javaValuesEqual(args[0], args[1]);
            }
            case "hash" -> javaObjectsHash(args);
            case "hashCode" -> {
                if (args.length != 1) {
                    yield BUILTIN_MISS;
                }
                yield javaValueHashCode(args[0]);
            }
            case "requireNonNull" -> {
                if (args.length < 1 || args.length > 2) {
                    yield BUILTIN_MISS;
                }
                if (args[0] == null) {
                    throw new IllegalArgumentException(args.length == 2 && args[1] != null
                            ? String.valueOf(args[1])
                            : "null");
                }
                yield args[0];
            }
            case "requireNonNullElse" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                if (args[0] != null) {
                    yield args[0];
                }
                if (args[1] == null) {
                    throw new IllegalArgumentException("defaultObj");
                }
                yield args[1];
            }
            case "toString" -> {
                if (args.length == 1) {
                    yield String.valueOf(args[0]);
                }
                if (args.length == 2) {
                    yield args[0] == null ? args[1] : String.valueOf(args[0]);
                }
                yield BUILTIN_MISS;
            }
            default -> BUILTIN_MISS;
        };
    }

    private static Object tryCallJavaLangStringMapMethod(Map<?, ?> rawMap, String name, Object[] args) {
        Map<String, Object> map = castMap(rawMap);
        if (!map.containsKey("__hashCode")
                || !map.containsKey("__objectMethod")
                || !map.containsKey("length")
                || !map.containsKey("equals")
                || !map.containsKey("isEmpty")) {
            return BUILTIN_MISS;
        }
        return switch (name) {
            case "length" -> {
                if (args.length != 1) {
                    yield BUILTIN_MISS;
                }
                if (args[0] == null) {
                    throw new IllegalArgumentException("NullPointerException: length()");
                }
                yield stringLength(args[0]);
            }
            case "equals" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                yield Objects.equals(String.valueOf(args[0]), String.valueOf(args[1]));
            }
            case "contains" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                yield String.valueOf(args[0]).contains(String.valueOf(args[1]));
            }
            case "isEmpty" -> {
                if (args.length != 1) {
                    yield BUILTIN_MISS;
                }
                yield String.valueOf(args[0]).isEmpty();
            }
            case "isBlank" -> {
                if (args.length != 1) {
                    yield BUILTIN_MISS;
                }
                yield String.valueOf(args[0]).isBlank();
            }
            case "hashCode", "__hashCode" -> {
                if (args.length != 1) {
                    yield BUILTIN_MISS;
                }
                yield String.valueOf(args[0]).hashCode();
            }
            case "regionMatches" -> {
                if (args.length == 5) {
                    yield String.valueOf(args[0]).regionMatches(
                            toInt(args[1]),
                            String.valueOf(args[2]),
                            toInt(args[3]),
                            toInt(args[4]));
                }
                if (args.length == 6) {
                    yield String.valueOf(args[0]).regionMatches(
                            Boolean.TRUE.equals(args[1]),
                            toInt(args[2]),
                            String.valueOf(args[3]),
                            toInt(args[4]),
                            toInt(args[5]));
                }
                yield BUILTIN_MISS;
            }
            case "startsWith" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                yield String.valueOf(args[0]).startsWith(String.valueOf(args[1]));
            }
            case "endsWith" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                yield String.valueOf(args[0]).endsWith(String.valueOf(args[1]));
            }
            case "charAt" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                String text = String.valueOf(args[0]);
                int index = toInt(args[1]);
                yield index < 0 || index >= text.length() ? "" : String.valueOf(text.charAt(index));
            }
            case "substring" -> {
                if (args.length < 2 || args.length > 3) {
                    yield BUILTIN_MISS;
                }
                String text = String.valueOf(args[0]);
                int start = Math.min(Math.max(toInt(args[1]), 0), text.length());
                if (args.length == 3 && args[2] != null) {
                    int end = Math.min(Math.max(toInt(args[2]), 0), text.length());
                    if (start > end) {
                        int tmp = start;
                        start = end;
                        end = tmp;
                    }
                    yield text.substring(start, end);
                }
                yield text.substring(start);
            }
            case "join" -> {
                if (args.length != 2) {
                    yield BUILTIN_MISS;
                }
                StringJoiner joiner = new StringJoiner(String.valueOf(args[0]));
                for (Object item : asIterableForOf(args[1])) {
                    joiner.add(String.valueOf(item));
                }
                yield joiner.toString();
            }
            case "format" -> {
                if (args.length < 1) {
                    yield BUILTIN_MISS;
                }
                yield javaStringFormat(String.valueOf(args[0]), Arrays.copyOfRange(args, 1, args.length));
            }
            default -> BUILTIN_MISS;
        };
    }

    private static int stringLength(Object value) {
        if (value instanceof CharSequence text) {
            return text.length();
        }
        if (value instanceof List<?> list) {
            return list.size();
        }
        return String.valueOf(value).length();
    }

    private static int toInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private static String javaStringFormat(String formatText, Object[] values) {
        Matcher matcher = Pattern.compile("%([csd])").matcher(formatText);
        StringBuilder out = new StringBuilder();
        int valueIndex = 0;
        while (matcher.find()) {
            Object value = valueIndex < values.length ? values[valueIndex++] : null;
            String replacement = switch (matcher.group(1)) {
                case "c" -> {
                    if (value instanceof Number number) {
                        yield String.valueOf((char) number.intValue());
                    }
                    String text = String.valueOf(value);
                    yield text.isEmpty() ? "" : text.substring(0, 1);
                }
                case "d" -> String.valueOf(value instanceof Number number
                        ? number.longValue()
                        : Long.parseLong(String.valueOf(value)));
                default -> String.valueOf(value);
            };
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private static boolean isBuiltinCallableName(Object value) {
        if (!(value instanceof String text)) {
            return false;
        }
        return switch (text) {
            case "String", "Number", "Boolean", "Symbol", "Array", "Object", "RegExp", "Date",
                    "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError" -> true;
            default -> false;
        };
    }

    private static boolean isJavaBooleanCompanion(Object value) {
        if (!(value instanceof Map<?, ?> rawMap)) {
            return false;
        }
        Map<String, Object> map = castMap(rawMap);
        return map.containsKey("TRUE")
                && map.containsKey("FALSE")
                && (isRuntimeCallableValue(map.get("valueOf")) || isRuntimeCallableValue(map.get("parseBoolean")));
    }

    private static String decapitalizeJavaBeanName(String name) {
        if (name == null || name.isEmpty()) {
            return "";
        }
        if (name.length() > 1
                && Character.isUpperCase(name.charAt(0))
                && Character.isUpperCase(name.charAt(1))) {
            return name;
        }
        return Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }

    private static final Object STRUCTURAL_PARAMS_MISS = new Object();

    private static Object tryCallStructuralParamsMapMethod(Map<?, ?> rawMap, String name, Object[] args) {
        Map<String, Object> map = castMap(rawMap);
        if (args.length == 0) {
            return switch (name) {
                case "in", "__qin_in" -> readStructuralParam(map, true, "In", "in", "__qin_in");
                case "yield", "__qin_yield" -> readStructuralParam(map, false, "Yield", "yield", "__qin_yield");
                case "await", "__qin_await" -> readStructuralParam(map, false, "Await", "await", "__qin_await");
                case "tagged" -> readStructuralParam(map, false, "Tagged", "tagged");
                case "returnAllowed" -> readStructuralParam(map, false, "Return", "ReturnAllowed", "returnAllowed");
                case "isDefault" -> readStructuralParam(map, false, "Default", "IsDefault", "isDefault", "default");
                case "expressionParams" -> structuralExpressionParams(map);
                default -> STRUCTURAL_PARAMS_MISS;
            };
        }
        if (args.length == 1) {
            return switch (name) {
                case "withIn" -> copyStructuralParam(map, "In", args[0]);
                case "withYield" -> copyStructuralParam(map, "Yield", args[0]);
                case "withAwait" -> copyStructuralParam(map, "Await", args[0]);
                default -> STRUCTURAL_PARAMS_MISS;
            };
        }
        return STRUCTURAL_PARAMS_MISS;
    }

    private static Map<String, Object> structuralExpressionParams(Map<String, Object> map) {
        Map<String, Object> expressionParams = new LinkedHashMap<>();
        expressionParams.put("In", readStructuralParam(map, true, "In", "in", "__qin_in"));
        expressionParams.put("Yield", readStructuralParam(map, false, "Yield", "yield", "__qin_yield"));
        expressionParams.put("Await", readStructuralParam(map, false, "Await", "await", "__qin_await"));
        return expressionParams;
    }

    private static Object coerceSlimeParserParams(Object value, Class<?> parameterType) {
        if (!isSlimeParserParamsType(parameterType) || parameterType.isInstance(value) || !canReadStructuralParams(value)) {
            return BUILTIN_MISS;
        }
        Map<String, Object> map = structuralParamsMap(value);
        String typeName = parameterType.getName();
        try {
            if (typeName.endsWith("$ExpressionParams")) {
                return newSlimeParserParams(
                        parameterType,
                        truthy(readStructuralParam(map, true, "In", "in", "__qin_in")),
                        truthy(readStructuralParam(map, false, "Yield", "yield", "__qin_yield")),
                        truthy(readStructuralParam(map, false, "Await", "await", "__qin_await")));
            }
            if (typeName.endsWith("$StatementParams")) {
                return newSlimeParserParams(
                        parameterType,
                        truthy(readStructuralParam(map, false, "Yield", "yield", "__qin_yield")),
                        truthy(readStructuralParam(map, false, "Await", "await", "__qin_await")),
                        truthy(readStructuralParam(map, false, "Return", "ReturnAllowed", "returnAllowed")));
            }
            if (typeName.endsWith("$DeclarationParams")) {
                return newSlimeParserParams(
                        parameterType,
                        truthy(readStructuralParam(map, false, "Yield", "yield", "__qin_yield")),
                        truthy(readStructuralParam(map, false, "Await", "await", "__qin_await")),
                        truthy(readStructuralParam(map, false, "Default", "IsDefault", "isDefault", "default")));
            }
            if (typeName.endsWith("$TemplateLiteralParams")) {
                return newSlimeParserParams(
                        parameterType,
                        truthy(readStructuralParam(map, true, "In", "in", "__qin_in")),
                        truthy(readStructuralParam(map, false, "Yield", "yield", "__qin_yield")),
                        truthy(readStructuralParam(map, false, "Await", "await", "__qin_await")),
                        truthy(readStructuralParam(map, false, "Tagged", "tagged")));
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("Failed to coerce structural parser params to "
                    + parameterType.getName(), error);
        }
        return BUILTIN_MISS;
    }

    public static Object __qin_coerce_slime_parser_params__(Object value, Class<?> parameterType) {
        if (!isSlimeParserParamsType(parameterType) || parameterType.isInstance(value)) {
            return value;
        }
        if (value == null) {
            try {
                return newSlimeParserParams(parameterType);
            } catch (ReflectiveOperationException error) {
                throw new IllegalArgumentException("Failed to create default parser params for "
                        + parameterType.getName(), error);
            }
        }
        Object coerced = coerceSlimeParserParams(value, parameterType);
        return coerced == BUILTIN_MISS ? value : coerced;
    }

    private static Object newSlimeParserParams(Class<?> parameterType, Object... args)
            throws ReflectiveOperationException {
        for (Constructor<?> constructor : parameterType.getDeclaredConstructors()) {
            if (constructor.isVarArgs() && constructor.getParameterCount() == 1) {
                constructor.setAccessible(true);
                return constructor.newInstance((Object) args);
            }
        }
        Class<?>[] booleanTypes = new Class<?>[args.length];
        Arrays.fill(booleanTypes, boolean.class);
        Constructor<?> constructor = parameterType.getDeclaredConstructor(booleanTypes);
        constructor.setAccessible(true);
        return constructor.newInstance(args);
    }

    private static boolean canReadStructuralParams(Object value) {
        if (value == null) {
            return false;
        }
        value = unwrapExportSlotValue(value);
        if (value instanceof InterpretedInstance interpretedInstance) {
            return isStructuralParamsInterpretedInstance(interpretedInstance);
        }
        if (value instanceof Map<?, ?> map) {
            return map.containsKey("Yield")
                    || map.containsKey("yield")
                    || map.containsKey("__qin_yield")
                    || map.containsKey("Await")
                    || map.containsKey("await")
                    || map.containsKey("__qin_await");
        }
        return hasZeroArgMethod(value.getClass(), "__qin_yield")
                && hasZeroArgMethod(value.getClass(), "__qin_await");
    }

    private static Map<String, Object> structuralParamsMap(Object value) {
        value = unwrapExportSlotValue(value);
        if (value instanceof InterpretedInstance interpretedInstance) {
            return structuralParamsMap(interpretedInstance);
        }
        if (value instanceof Map<?, ?> map) {
            return new LinkedHashMap<>(castMap(map));
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("In", readJavaStructuralParam(value, true, "__qin_in", "in"));
        map.put("Yield", readJavaStructuralParam(value, false, "__qin_yield", "yield"));
        map.put("Await", readJavaStructuralParam(value, false, "__qin_await", "await"));
        map.put("Return", readJavaStructuralParam(value, false, "returnAllowed"));
        map.put("Default", readJavaStructuralParam(value, false, "isDefault"));
        map.put("Tagged", readJavaStructuralParam(value, false, "tagged"));
        return map;
    }

    private static Object readJavaStructuralParam(Object value, Object defaultValue, String... methodNames) {
        for (String methodName : methodNames) {
            Method method = findCompatibleMethod(value.getClass(), methodName, new Object[0], false);
            if (method != null) {
                return invokeMethodCallable(value, method, new Object[0]);
            }
        }
        return defaultValue;
    }

    private static boolean hasZeroArgMethod(Class<?> ownerClass, String name) {
        return findCompatibleMethod(ownerClass, name, new Object[0], false) != null;
    }

    private static Object readStructuralParam(Map<String, Object> map, Object defaultValue, String... keys) {
        for (String key : keys) {
            if (map.containsKey(key)) {
                return JavaEsmObject.resolveStoredPropertyValue(map.get(key));
            }
        }
        return defaultValue;
    }

    private static Map<String, Object> copyStructuralParam(Map<String, Object> map, String key, Object value) {
        Map<String, Object> copy = new LinkedHashMap<>(map);
        copy.put(key, value);
        return copy;
    }

    private static final Object RECOVERED_RECEIVER_MISS = new Object();

    private static Object tryCallRecoveredInstanceReceiver(String name, Object[] args) {
        List<Object> thisStack = INTERPRETED_THIS_STACK.get();
        for (int i = thisStack.size() - 1; i >= 0; i--) {
            Object candidate = unwrapExportSlotValue(thisStack.get(i));
            if (candidate instanceof InterpretedInstance interpretedInstance
                    && interpretedInstance.hasCallableMember(name)) {
                return callMethod(interpretedInstance, name, args);
            }
        }
        return RECOVERED_RECEIVER_MISS;
    }

    private static Object recoverLexicalThis(Object value) {
        if (!(value instanceof Map<?, ?> map) || !isModuleNamespaceMap(map)) {
            return value;
        }
        List<Object> thisStack = INTERPRETED_THIS_STACK.get();
        for (int i = thisStack.size() - 1; i >= 0; i--) {
            Object candidate = unwrapExportSlotValue(thisStack.get(i));
            if (candidate instanceof InterpretedInstance) {
                return candidate;
            }
        }
        return value;
    }

    private static boolean isModuleNamespaceMap(Map<?, ?> map) {
        for (Object key : map.keySet()) {
            if (key instanceof String text && text.startsWith("__qesm_")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isJavaFunctionalAdapterMethod(String name, int argCount) {
        return switch (name) {
            case "get", "run", "execute" -> argCount <= 1;
            case "apply" -> true;
            default -> false;
        };
    }

    private static Object[] dropReceiverOnlyFunctionalAdapterArg(Object receiver, Object value, Object[] args) {
        if (args == null || args.length != 1 || args[0] != receiver) {
            return args == null ? new Object[0] : args;
        }
        String functionName = runtimeFunctionName(value);
        if ("get".equals(functionName) || "run".equals(functionName) || "execute".equals(functionName)) {
            return new Object[0];
        }
        return args;
    }

    private static String runtimeFunctionName(Object value) {
        if (value instanceof InterpretedFunction interpretedFunction) {
            Object name = interpretedFunction.definition.get("functionName");
            return name == null ? null : String.valueOf(name);
        }
        if (isFunctionDefinition(value)) {
            Object name = castMap((Map<?, ?>) value).get("functionName");
            return name == null ? null : String.valueOf(name);
        }
        return null;
    }

    private static String describeArgs(Object[] args) {
        if (args == null) {
            return "null";
        }
        List<String> parts = new ArrayList<>(args.length);
        for (Object arg : args) {
            parts.add(arg == null ? "null" : summarizeRuntimeValue(arg) + " (" + arg.getClass().getName() + ")");
        }
        return parts.toString();
    }

    private static Object unwrapExportSlotValue(Object value) {
        if (value instanceof ExportSlot) {
            return __qin_export_get__(value);
        }
        return value;
    }

    private static Object callRuntimeMethodValue(Object receiver, Object value, Object... args) {
        Object[] callArgs = dropReceiverOnlyFunctionalAdapterArg(receiver, value, args);
        if (value instanceof InterpretedFunction interpretedFunction) {
            return interpretedFunction.bindThis(receiver).call(callArgs);
        }
        if (isFunctionDefinition(value)) {
            return interpretedFunction(castMap((Map<?, ?>) value)).bindThis(receiver).call(callArgs);
        }
        if (value instanceof Method method) {
            return invokeMethodCallable(receiver, method, callArgs);
        }
        if (value instanceof PrototypeMethodCallable prototypeMethod) {
            return invokePrototypeMethodCallable(receiver, prototypeMethod, callArgs);
        }
        return callAny(value, callArgs);
    }

    private static Object callJavaSuperMethodOrMiss(
            Object receiver,
            Object property,
            Object[] args,
            Map<String, Object> definition) {
        receiver = unwrapExportSlotValue(receiver);
        if (receiver == null || receiver instanceof InterpretedInstance) {
            return BUILTIN_MISS;
        }
        Class<?> receiverClass;
        boolean staticOnly = false;
        if (receiver instanceof Class<?> clazz) {
            receiverClass = clazz;
            staticOnly = true;
        } else {
            receiverClass = receiver.getClass();
        }
        Class<?> lexicalOwnerClass = resolveJavaSuperLexicalOwnerClass(receiverClass, definition);
        Class<?> superClass = (lexicalOwnerClass == null ? receiverClass : lexicalOwnerClass).getSuperclass();
        if (superClass == null || superClass == Object.class) {
            return BUILTIN_MISS;
        }
        Object[] safeArgs = args == null ? new Object[0] : args;
        Method method = findCompatibleMethod(superClass, propertyKey(property), safeArgs, staticOnly);
        if (method == null) {
            return BUILTIN_MISS;
        }
        return invokePrototypeMethodCallable(receiver, new PrototypeMethodCallable(method), safeArgs);
    }

    private static Class<?> resolveJavaSuperLexicalOwnerClass(
            Class<?> receiverClass,
            Map<String, Object> definition) {
        if (definition == null) {
            return null;
        }
        String ownerClassName = javaSuperLexicalOwnerName(definition);
        if (ownerClassName == null || ownerClassName.isBlank()) {
            return null;
        }
        try {
            ClassLoader loader = receiverClass.getClassLoader();
            Class<?> ownerClass = loader == null
                    ? Class.forName(ownerClassName)
                    : Class.forName(ownerClassName, false, loader);
            if (ownerClass.isAssignableFrom(receiverClass) || receiverClass == Class.class) {
                return ownerClass;
            }
        } catch (ClassNotFoundException ignored) {
            // Generated local classes may only be named by their source/debug
            // owner, so fall through to hierarchy matching below.
        }
        for (Class<?> current = receiverClass; current != null && current != Object.class; current = current.getSuperclass()) {
            if (matchesJavaSuperLexicalOwnerName(current, ownerClassName)) {
                return current;
            }
        }
        return null;
    }

    private static String javaSuperLexicalOwnerName(Map<String, Object> definition) {
        Object ownerClassName = definition.get("ownerClassName");
        if (ownerClassName instanceof String owner && !owner.isBlank() && !"null".equals(owner)) {
            return owner;
        }
        Object rawDebugNode = definition.get("debugNode");
        if (!(rawDebugNode instanceof String debugNode)) {
            return null;
        }
        int lastDot = debugNode.lastIndexOf('.');
        if (lastDot <= 0) {
            return null;
        }
        return debugNode.substring(0, lastDot);
    }

    private static boolean matchesJavaSuperLexicalOwnerName(Class<?> candidate, String ownerClassName) {
        if (candidate == null || ownerClassName == null || ownerClassName.isBlank()) {
            return false;
        }
        String binaryName = candidate.getName();
        String simpleName = candidate.getSimpleName();
        if (ownerClassName.equals(binaryName) || ownerClassName.equals(simpleName)) {
            return true;
        }
        String flattenedBinaryName = binaryName.replace('.', '_').replace('$', '_');
        String flattenedOwnerName = ownerClassName.replace('.', '_').replace('$', '_');
        return flattenedOwnerName.equals(flattenedBinaryName)
                || flattenedBinaryName.endsWith("_" + flattenedOwnerName)
                || flattenedOwnerName.endsWith("_" + simpleName);
    }

    private static Object invokeMethodCallable(Object receiver, Method method, Object[] args) {
        try {
            boolean staticMethod = Modifier.isStatic(method.getModifiers());
            Object target = staticMethod ? null : resolveMethodCallableReceiver(receiver, method);
            if (!staticMethod && target == null) {
                throw new IllegalArgumentException("Unbound Java method callable: "
                        + method.getDeclaringClass().getName() + "." + method.getName());
            }
            Object[] invokeArgs = method.isVarArgs()
                    ? adaptVarArgs(args, method.getParameterTypes(), method.getGenericParameterTypes())
                    : coerceArguments(args, method.getParameterTypes(), method.getGenericParameterTypes());
            return method.invoke(target, invokeArgs);
        } catch (IllegalAccessException error) {
            throw new IllegalArgumentException("Failed to invoke method callable" + reflectionFailureSummary(error), error);
        } catch (InvocationTargetException error) {
            Throwable cause = invocationCause(error);
            throw new IllegalArgumentException("Failed to invoke method callable" + reflectionFailureSummary(cause), cause);
        }
    }

    private static Object resolveMethodCallableReceiver(Object receiver, Method method) {
        receiver = unwrapExportSlotValue(receiver);
        if (receiver == null) {
            return null;
        }
        if (method.getDeclaringClass().isInstance(receiver)) {
            return receiver;
        }
        if (receiver instanceof InterpretedInstance interpretedInstance) {
            Object javaSuperInstance = interpretedInstance.javaSuperInstance();
            if (javaSuperInstance != null && method.getDeclaringClass().isInstance(javaSuperInstance)) {
                return javaSuperInstance;
            }
        }
        return null;
    }

    private static Object invokePrototypeMethodCallable(
            Object receiver,
            PrototypeMethodCallable prototypeMethod,
            Object[] args) {
        Method method = prototypeMethod.method();
        if (Modifier.isStatic(method.getModifiers())) {
            return invokeMethodCallable(receiver, method, args);
        }
        Object target = resolveMethodCallableReceiver(receiver, method);
        if (target == null) {
            throw new IllegalArgumentException("Unbound Java prototype method callable: "
                    + method.getDeclaringClass().getName() + "." + method.getName());
        }
        try {
            MethodHandle handle = prototypeSpecialHandle(method);
            if (isObjectArrayVarArgsMethod(method)) {
                return handle.asFixedArity().invoke(target, args);
            }
            Object[] invokeArgs = method.isVarArgs()
                    ? adaptVarArgs(args, method.getParameterTypes(), method.getGenericParameterTypes())
                    : coerceArguments(args, method.getParameterTypes(), method.getGenericParameterTypes());
            return handle.bindTo(target).invokeWithArguments(invokeArgs);
        } catch (Throwable error) {
            throw new IllegalArgumentException(
                    "Failed to invoke prototype method callable" + reflectionFailureSummary(error),
                    error);
        }
    }

    private static MethodHandle prototypeSpecialHandle(Method method) {
        return PROTOTYPE_SPECIAL_HANDLE_CACHE.computeIfAbsent(method, key -> {
            try {
                MethodHandles.Lookup lookup =
                        MethodHandles.privateLookupIn(key.getDeclaringClass(), MethodHandles.lookup());
                return lookup.unreflectSpecial(key, key.getDeclaringClass());
            } catch (IllegalAccessException error) {
                throw new IllegalArgumentException("Failed to prepare prototype method callable", error);
            }
        });
    }

    private static boolean isObjectArrayVarArgsMethod(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        return method.isVarArgs()
                && parameterTypes.length == 1
                && parameterTypes[0] == Object[].class;
    }

    private static Method findCompatibleMethod(Class<?> ownerClass, String name, int argCount, boolean staticOnly) {
        MethodLookupKey cacheKey = new MethodLookupKey(ownerClass, name, argCount, staticOnly);
        Object cached = METHOD_LOOKUP_CACHE.get(cacheKey);
        if (cached != null) {
            return cached == METHOD_LOOKUP_MISS ? null : (Method) cached;
        }
        for (Method method : candidateMethods(ownerClass, name, argCount, staticOnly)) {
            METHOD_LOOKUP_CACHE.put(cacheKey, method);
            return method;
        }
        METHOD_LOOKUP_CACHE.put(cacheKey, METHOD_LOOKUP_MISS);
        return null;
    }

    private static Method findCompatibleMethod(Class<?> ownerClass, String name, Object[] args, boolean staticOnly) {
        TypedMethodLookupKey cacheKey = typedMethodLookupKey(ownerClass, name, args, staticOnly);
        Object cached = TYPED_METHOD_LOOKUP_CACHE.get(cacheKey);
        if (cached != null) {
            return cached == METHOD_LOOKUP_MISS ? null : (Method) cached;
        }
        if (staticOnly && !isGeneratedOverloadImplementationName(name)) {
            Method generatedOverload = findCompatibleGeneratedStaticOverload(ownerClass, name, args);
            if (generatedOverload != null) {
                if (isValueInsensitiveCompatibility(generatedOverload)) {
                    TYPED_METHOD_LOOKUP_CACHE.put(cacheKey, generatedOverload);
                }
                return generatedOverload;
            }
        }
        Method fallbackCandidate = null;
        boolean fallbackCandidateCacheable = false;
        int fallbackMissingParameters = Integer.MAX_VALUE;
        boolean cacheableMiss = true;
        List<Method> candidates = new ArrayList<>(candidateMethods(ownerClass, name, args.length, staticOnly));
        candidates.sort(Comparator.comparingInt(method -> runtimeArgumentPenalty(method, args)));
        for (Method method : candidates) {
            boolean cacheableCompatibility = isValueInsensitiveCompatibility(method);
            if (!cacheableCompatibility) {
                cacheableMiss = false;
            }
            if (!areCompatibleArguments(args, method)) {
                continue;
            }
            int fixedParameters = method.getParameterCount() - (method.isVarArgs() ? 1 : 0);
            if (!method.isVarArgs() && fixedParameters == args.length) {
                if (cacheableCompatibility) {
                    TYPED_METHOD_LOOKUP_CACHE.put(cacheKey, method);
                }
                return method;
            }
            int missingParameters = Math.max(0, fixedParameters - args.length);
            if (missingParameters < fallbackMissingParameters
                    || (missingParameters == fallbackMissingParameters
                            && fallbackCandidate != null && fallbackCandidate.isVarArgs() && !method.isVarArgs())) {
                fallbackCandidate = method;
                fallbackCandidateCacheable = cacheableCompatibility;
                fallbackMissingParameters = missingParameters;
            }
        }
        if (fallbackCandidate != null && fallbackCandidateCacheable) {
            TYPED_METHOD_LOOKUP_CACHE.put(cacheKey, fallbackCandidate);
        } else if (fallbackCandidate == null && cacheableMiss) {
            TYPED_METHOD_LOOKUP_CACHE.put(cacheKey, METHOD_LOOKUP_MISS);
        }
        return fallbackCandidate;
    }

    private static int functionalReturnPenalty(Executable method, Object[] args) {
        int penalty = 0;
        Class<?>[] parameters = method.getParameterTypes();
        for (int index = 0; index < Math.min(parameters.length, args.length); index++) {
            Method functional = functionalInterfaceMethod(parameters[index]);
            Object value = unwrapExportSlotValue(args[index]);
            if (value instanceof JavaFunctionalAdapter adapter) {
                value = adapter.callable();
            }
            if (functional != null && value instanceof InterpretedFunction function) {
                Object declaredShape = function.definition.get("__qin_function_value_shape");
                Map<String, Object> ast = function.ast();
                String shape = declaredShape == null
                        ? (Boolean.TRUE.equals(ast.get("expression"))
                                || containsValueReturn(ast.get("body")) ? "value" : "void")
                        : String.valueOf(declaredShape);
                if (("value".equals(shape) && functional.getReturnType() == void.class)
                        || ("void".equals(shape) && functional.getReturnType() != void.class)) {
                    penalty++;
                }
            }
        }
        return penalty;
    }

    private static int runtimeArgumentPenalty(Executable method, Object[] args) {
        int penalty = functionalReturnPenalty(method, args) * 100;
        Class<?>[] parameters = method.getParameterTypes();
        for (int index = 0; index < Math.min(parameters.length, args.length); index++) {
            Class<?> parameter = parameters[index];
            Class<?> boxed = parameter.isPrimitive() ? primitiveWrapperType(parameter) : parameter;
            Object value = args[index];
            if (value == null || boxed == value.getClass()) {
                continue;
            }
            if (parameter == Object.class) {
                penalty += 20;
            } else if (boxed.isInstance(value)) {
                penalty += 1;
            } else if (value instanceof Number && Number.class.isAssignableFrom(boxed)) {
                penalty += 2;
            } else if (isJavaFunctionalInterface(parameter) && isRuntimeCallableValue(value)) {
                penalty += 3;
            } else {
                penalty += 30;
            }
        }
        return penalty;
    }

    private static boolean containsValueReturn(Object node) {
        if (node instanceof List<?> nodes) {
            return nodes.stream().anyMatch(JavaEsmGlobal::containsValueReturn);
        }
        if (!(node instanceof Map<?, ?> ast)) {
            return false;
        }
        String type = String.valueOf(ast.get("type"));
        if ("ReturnStatement".equals(type)) {
            return ast.get("argument") != null;
        }
        if ("ArrowFunctionExpression".equals(type) || "FunctionExpression".equals(type)
                || "FunctionDeclaration".equals(type) || "ClassDeclaration".equals(type)) {
            return false;
        }
        return ast.values().stream().anyMatch(JavaEsmGlobal::containsValueReturn);
    }

    private static Method findCompatibleGeneratedStaticOverload(Class<?> ownerClass, String name, Object[] args) {
        if (ownerClass == null || name == null || name.isBlank() || args == null) {
            return null;
        }
        String prefix = "__qin_overload_" + name + "_" + args.length + "_";
        Method selected = null;
        int selectedIndex = Integer.MAX_VALUE;
        for (Method method : candidateMethods(ownerClass)) {
            if (!Modifier.isStatic(method.getModifiers())
                    || !method.getName().startsWith(prefix)
                    || !isCompatibleArity(method, args.length)
                    || !areCompatibleArguments(args, method)) {
                continue;
            }
            int overloadIndex = generatedOverloadImplementationIndex(method.getName(), prefix);
            if (selected == null || overloadIndex < selectedIndex) {
                selected = method;
                selectedIndex = overloadIndex;
            }
        }
        return selected;
    }

    private static boolean isGeneratedOverloadImplementationName(String name) {
        return name != null && name.startsWith("__qin_overload_");
    }

    private static int generatedOverloadImplementationIndex(String methodName, String prefix) {
        if (methodName == null || prefix == null || !methodName.startsWith(prefix)) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(methodName.substring(prefix.length()));
        } catch (NumberFormatException ignored) {
            return Integer.MAX_VALUE;
        }
    }

    private static TypedMethodLookupKey typedMethodLookupKey(
            Class<?> ownerClass,
            String name,
            Object[] args,
            boolean staticOnly) {
        Class<?>[] argTypes = new Class<?>[args.length];
        for (int i = 0; i < args.length; i++) {
            argTypes[i] = args[i] == null ? NullMethodArgument.class : args[i].getClass();
        }
        return new TypedMethodLookupKey(ownerClass, name, List.of(argTypes), staticOnly);
    }

    private static boolean isValueInsensitiveCompatibility(Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Type[] genericParameterTypes = method.getGenericParameterTypes();
        if (!method.isVarArgs()) {
            for (int i = 0; i < parameterTypes.length; i++) {
                Type genericParameterType = genericParameterTypes == null || i >= genericParameterTypes.length
                        ? parameterTypes[i]
                        : genericParameterTypes[i];
                if (isValueSensitiveCompatibility(parameterTypes[i], genericParameterType)) {
                    return false;
                }
            }
            return true;
        }
        int fixedCount = parameterTypes.length - 1;
        for (int i = 0; i < fixedCount; i++) {
            Type genericParameterType = genericParameterTypes == null || i >= genericParameterTypes.length
                    ? parameterTypes[i]
                    : genericParameterTypes[i];
            if (isValueSensitiveCompatibility(parameterTypes[i], genericParameterType)) {
                return false;
            }
        }
        Class<?> componentType = parameterTypes[fixedCount].getComponentType();
        return !isValueSensitiveCompatibility(componentType, componentType);
    }

    private static boolean isValueSensitiveCompatibility(Class<?> parameterType, Type genericParameterType) {
        return isJavaFunctionalInterface(parameterType)
                || parameterType.isRecord()
                || isSubhutiAlternativeType(parameterType)
                || (List.class.isAssignableFrom(parameterType)
                        && isSubhutiAlternativeType(listElementType(genericParameterType)));
    }

    private static List<Method> candidateMethods(Class<?> ownerClass) {
        return METHOD_CANDIDATE_CACHE.computeIfAbsent(ownerClass, JavaEsmGlobal::computeCandidateMethods);
    }

    private static List<Method> candidateMethods(Class<?> ownerClass, String name, int argCount, boolean staticOnly) {
        MethodCandidateKey cacheKey = new MethodCandidateKey(ownerClass, name, argCount, staticOnly);
        return METHOD_CANDIDATE_BY_NAME_CACHE.computeIfAbsent(cacheKey, key -> {
            List<Method> methods = new ArrayList<>();
            for (Method method : candidateMethods(key.ownerClass())) {
                if (!method.getName().equals(key.name()) || !isCompatibleArity(method, key.argCount())) {
                    continue;
                }
                if (key.staticOnly() && !Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                methods.add(method);
            }
            methods.sort(Comparator
                    .comparingInt(JavaEsmGlobal::methodBridgePriority)
                    .thenComparingInt(method -> methodArityDistance(method, key.argCount()))
                    .thenComparingInt(method -> declaringClassDistance(key.ownerClass(), method.getDeclaringClass()))
                    .thenComparing(Method::getName)
                    .thenComparing(method -> Arrays.toString(method.getParameterTypes())));
            return List.copyOf(methods);
        });
    }

    private static int methodBridgePriority(Method method) {
        return method != null && (method.isBridge() || method.isSynthetic()) ? 1 : 0;
    }

    private static int declaringClassDistance(Class<?> ownerClass, Class<?> declaringClass) {
        if (ownerClass == null || declaringClass == null) {
            return Integer.MAX_VALUE;
        }
        if (declaringClass == ownerClass) {
            return 0;
        }
        int distance = 0;
        for (Class<?> current = ownerClass; current != null; current = current.getSuperclass()) {
            if (current == declaringClass) {
                return distance;
            }
            distance++;
        }
        if (declaringClass.isInterface() && declaringClass.isAssignableFrom(ownerClass)) {
            return distance + 1024;
        }
        return Integer.MAX_VALUE;
    }

    private static List<Method> computeCandidateMethods(Class<?> ownerClass) {
        List<Method> methods = new ArrayList<>();
        for (Method method : ownerClass.getMethods()) {
            methods.add(publiclyAccessibleMethod(ownerClass, method));
        }
        for (Class<?> current = ownerClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                int modifiers = method.getModifiers();
                if (!Modifier.isPublic(modifiers) && !Modifier.isProtected(modifiers)) {
                    continue;
                }
                try {
                    method.setAccessible(true);
                } catch (RuntimeException ignored) {
                    continue;
                }
                methods.add(method);
            }
        }
        return List.copyOf(methods);
    }

    private static Method publiclyAccessibleMethod(Class<?> ownerClass, Method method) {
        if (isPublicApiClass(method.getDeclaringClass())) {
            return method;
        }
        for (Class<?> contract : ownerClass.getInterfaces()) {
            try {
                Method declared = contract.getMethod(method.getName(), method.getParameterTypes());
                Method accessible = publiclyAccessibleMethod(contract, declared);
                if (isPublicApiClass(accessible.getDeclaringClass())) {
                    return accessible;
                }
            } catch (NoSuchMethodException ignored) {
                // The method may belong to another interface or the superclass.
            }
        }
        Class<?> parent = ownerClass.getSuperclass();
        if (parent != null) {
            try {
                return publiclyAccessibleMethod(parent,
                        parent.getMethod(method.getName(), method.getParameterTypes()));
            } catch (NoSuchMethodException ignored) {
                // Keep the original declaration when no public contract declares it.
            }
        }
        return method;
    }

    private static boolean isPublicApiClass(Class<?> type) {
        return Modifier.isPublic(type.getModifiers())
                && type.getModule().isExported(type.getPackageName(), JavaEsmGlobal.class.getModule());
    }

    private static Object[] coerceArguments(Object[] args, Class<?>[] parameterTypes) {
        return coerceArguments(args, parameterTypes, parameterTypes);
    }

    private static Object[] coerceArguments(Object[] args, Class<?>[] parameterTypes, Type[] genericParameterTypes) {
        Object[] coerced = new Object[parameterTypes.length];
        for (int i = 0; i < coerced.length; i++) {
            Type genericParameterType = genericParameterTypes == null || i >= genericParameterTypes.length
                    ? parameterTypes[i]
                    : genericParameterTypes[i];
            Object value = args != null && i < args.length ? args[i] : null;
            coerced[i] = coerceArgument(value, parameterTypes[i], genericParameterType);
        }
        return coerced;
    }

    private static Object coerceArgument(Object value, Class<?> parameterType) {
        return coerceArgument(value, parameterType, parameterType);
    }

    private static Object coerceArgument(Object value, Class<?> parameterType, Type genericParameterType) {
        Object ffiValue = coerceTypedFfiArgument(value, parameterType, genericParameterType);
        if (ffiValue != value) {
            return ffiValue;
        }
        if (value == null || !parameterType.isPrimitive()) {
            if (parameterType == String.class && value != null) {
                return String.valueOf(value);
            }
            return value;
        }
        Double number = asNumber(value);
        if (parameterType == int.class) {
            return requireNumber(number, "int").intValue();
        }
        if (parameterType == byte.class) {
            return requireNumber(number, "byte").byteValue();
        }
        if (parameterType == short.class) {
            return requireNumber(number, "short").shortValue();
        }
        if (parameterType == long.class) {
            return requireNumber(number, "long").longValue();
        }
        if (parameterType == double.class) {
            return requireNumber(number, "double");
        }
        if (parameterType == float.class) {
            return requireNumber(number, "float").floatValue();
        }
        if (parameterType == boolean.class) {
            return truthy(value);
        }
        if (parameterType == char.class) {
            return (char) requireNumber(number, "char").intValue();
        }
        return value;
    }

    private static Object coerceTypedFfiArgument(Object value, Class<?> parameterType, Type genericParameterType) {
        if (value == null) {
            if (isSlimeParserParamsType(parameterType)) {
                try {
                    return newSlimeParserParams(parameterType);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalArgumentException("Failed to create default parser params for "
                            + parameterType.getName(), error);
                }
            }
            return null;
        }
        if (isSubhutiMatchTokenType(parameterType)) {
            Object token = coerceSubhutiMatchToken(value, parameterType);
            if (token != BUILTIN_MISS) {
                return token;
            }
        }
        if (parameterType.isArray()) {
            Object array = coerceRuntimeArrayArgument(value, parameterType);
            if (array != BUILTIN_MISS) {
                return array;
            }
        }
        Object slimeParserParams = coerceSlimeParserParams(value, parameterType);
        if (slimeParserParams != BUILTIN_MISS) {
            return slimeParserParams;
        }
        if (isJavaFunctionalInterface(parameterType)) {
            return coerceJavaFunctionalInterface(value, parameterType);
        }
        if (parameterType.isRecord()) {
            return coerceJavaRecord(value, parameterType);
        }
        if (isSubhutiAlternativeType(parameterType)) {
            return coerceSubhutiAlternative(value);
        }
        if (List.class.isAssignableFrom(parameterType) && isSubhutiAlternativeType(listElementType(genericParameterType))) {
            if (!(value instanceof List<?> list)) {
                throw new IllegalArgumentException("Expected List for typed Alternative FFI argument: " + simpleName(value));
            }
            List<Object> alternatives = new ArrayList<>(list.size());
            for (Object item : list) {
                alternatives.add(coerceSubhutiAlternative(item));
            }
            return alternatives;
        }
        if (List.class.isAssignableFrom(parameterType)) {
            List<Object> values = generatedJavaMutableListValues(value);
            if (values != null) {
                if (parameterType.isAssignableFrom(ArrayList.class)) {
                    return new ArrayList<>(values);
                }
                if (parameterType.isInterface()) {
                    return new ArrayList<>(values);
                }
            }
        }
        return value;
    }

    private static Object coerceRuntimeArrayArgument(Object value, Class<?> arrayType) {
        if (!arrayType.isArray()) {
            return BUILTIN_MISS;
        }
        if (value == null || arrayType.isInstance(value)) {
            return value;
        }
        List<?> values = runtimeArrayArgumentValues(value);
        if (values == null) {
            return BUILTIN_MISS;
        }
        Class<?> componentType = arrayType.getComponentType();
        Object array = Array.newInstance(componentType, values.size());
        for (int i = 0; i < values.size(); i++) {
            Array.set(array, i, coerceArgument(values.get(i), componentType, componentType));
        }
        return array;
    }

    private static List<?> runtimeArrayArgumentValues(Object value) {
        List<Object> generatedValues = generatedJavaMutableListValues(value);
        if (generatedValues != null) {
            return generatedValues;
        }
        if (value instanceof Collection<?> collection) {
            return new ArrayList<>(collection);
        }
        if (value instanceof JavaEsmSetObject setObject) {
            return setObject.values();
        }
        if (value != null && value.getClass().isArray()) {
            int length = Array.getLength(value);
            List<Object> values = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                values.add(Array.get(value, i));
            }
            return values;
        }
        return null;
    }

    public static Object __qin_java_functional_interface__(Object value, Class<?> parameterType) {
        return coerceJavaFunctionalInterface(value, parameterType);
    }

    public static Object __qin_coerce_java_value__(Object value, Class<?> targetType) {
        return coerceArgument(value, targetType, targetType);
    }

    public static String __qin_java_character_char__(Object value) {
        return new String(Character.toChars(qinJavaCharacterCodePoint(value)));
    }

    public static boolean __qin_java_character_is_whitespace__(Object value) {
        return Character.isWhitespace(qinJavaCharacterCodePoint(value));
    }

    public static boolean __qin_java_character_is_letter__(Object value) {
        return Character.isLetter(qinJavaCharacterCodePoint(value));
    }

    public static boolean __qin_java_character_is_letter_or_digit__(Object value) {
        return Character.isLetterOrDigit(qinJavaCharacterCodePoint(value));
    }

    public static boolean __qin_java_character_is_java_identifier_start__(Object value) {
        return Character.isJavaIdentifierStart(qinJavaCharacterCodePoint(value));
    }

    public static String __qin_java_character_to_upper_case__(Object value) {
        return new String(Character.toChars(Character.toUpperCase(qinJavaCharacterCodePoint(value))));
    }

    public static String __qin_java_character_to_lower_case__(Object value) {
        return new String(Character.toChars(Character.toLowerCase(qinJavaCharacterCodePoint(value))));
    }

    public static int __qin_java_character_char_count__(Object value) {
        return Character.charCount(qinJavaCharacterCodePoint(value));
    }

    private static int qinJavaCharacterCodePoint(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof Character character) {
            return character;
        }
        String text = String.valueOf(value);
        if (text.isEmpty()) {
            return 0;
        }
        return text.codePointAt(0);
    }

    private static Object coerceJavaRecord(Object value, Class<?> recordType) {
        if (recordType.isInstance(value)) {
            return value;
        }
        if (value != null && value.getClass().isRecord()) {
            return coerceJavaRecordFromMap(javaRecordEntries(value), recordType, false);
        }
        if (!(value instanceof Map<?, ?> rawMap)) {
            throw new IllegalArgumentException("Expected object literal for Java record "
                    + recordType.getName() + ", got: " + simpleName(value));
        }
        return coerceJavaRecordFromMap(castMap(rawMap), recordType, true);
    }

    private static Object coerceJavaRecordFromMap(Map<String, Object> map, Class<?> recordType, boolean validateUnknownKeys) {
        JavaRecordInfo recordInfo = javaRecordInfo(recordType);
        if (validateUnknownKeys) {
            validateJavaRecordKeys(map, recordInfo);
        }
        Object[] args = new Object[recordInfo.components().length];
        for (int i = 0; i < recordInfo.components().length; i++) {
            JavaRecordComponentInfo component = recordInfo.components()[i];
            Object componentValue = readJavaRecordComponentValue(map, component);
            args[i] = coerceArgument(componentValue, component.type(), component.genericType());
        }
        try {
            return recordInfo.constructor().newInstance(args);
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("Failed to lower object literal to Java record "
                    + recordType.getName(), error);
        }
    }

    private static JavaRecordInfo javaRecordInfo(Class<?> recordType) {
        return JAVA_RECORD_INFO_CACHE.computeIfAbsent(recordType, JavaEsmGlobal::computeJavaRecordInfo);
    }

    private static JavaRecordInfo computeJavaRecordInfo(Class<?> recordType) {
        try {
            RecordComponent[] recordComponents = recordType.getRecordComponents();
            JavaRecordComponentInfo[] components = new JavaRecordComponentInfo[recordComponents.length];
            Class<?>[] parameterTypes = new Class<?>[recordComponents.length];
            Object defaultRecord = instantiateDefaultRecord(recordType);
            for (int i = 0; i < recordComponents.length; i++) {
                RecordComponent component = recordComponents[i];
                Method accessor = component.getAccessor();
                accessor.setAccessible(true);
                Object defaultValue = NO_DEFAULT_RECORD_VALUE;
                if (defaultRecord != null) {
                    defaultValue = accessor.invoke(defaultRecord);
                }
                parameterTypes[i] = component.getType();
                components[i] = new JavaRecordComponentInfo(
                        component.getName(),
                        component.getType(),
                        component.getGenericType(),
                        accessor,
                        javaRecordComponentKeys(component),
                        javaRecordComponentSpreadKey(component),
                        defaultValue);
            }
            Constructor<?> canonicalConstructor = recordType.getDeclaredConstructor(parameterTypes);
            canonicalConstructor.setAccessible(true);
            return new JavaRecordInfo(recordType, components, canonicalConstructor, defaultRecord != null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("Failed to inspect Java record " + recordType.getName(), error);
        }
    }

    private static final Object NO_DEFAULT_RECORD_VALUE = new Object();

    private static Object instantiateDefaultRecord(Class<?> recordType) {
        try {
            Constructor<?> constructor = recordType.getDeclaredConstructor();
            constructor.setAccessible(true);
            return constructor.newInstance();
        } catch (NoSuchMethodException ignored) {
            return null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("Failed to instantiate default Java record "
                    + recordType.getName(), error);
        }
    }

    private static void validateJavaRecordKeys(
            Map<String, Object> map,
            JavaRecordInfo recordInfo) {
        for (String key : map.keySet()) {
            boolean matched = false;
            for (JavaRecordComponentInfo component : recordInfo.components()) {
                if (component.keys().contains(key)) {
                    matched = true;
                    break;
                }
            }
            if (!matched
                    && isSlimeParserParamsRecord(recordInfo.recordType())
                    && SLIME_PARSER_PARAM_BOUNDARY_KEYS.contains(key)) {
                matched = true;
            }
            if (!matched) {
                throw new IllegalArgumentException("Unknown key '" + key + "' for Java record "
                        + recordInfo.recordType().getName());
            }
        }
    }

    private static boolean isSlimeParserParamsRecord(Class<?> recordType) {
        return isSlimeParserParamsType(recordType);
    }

    private static boolean isSlimeParserParamsType(Class<?> type) {
        String name = type.getName();
        return (name.startsWith("com.slime.parser.base.SlimeJavascriptParserBase$")
                || name.startsWith("com_slime_parser_base_SlimeJavascriptParserBase$"))
                && type.getSimpleName().endsWith("Params");
    }

    private static boolean isSubhutiMatchTokenType(Class<?> type) {
        return isSubhutiMatchTokenClassName(type.getName());
    }

    private static boolean isSubhutiMatchTokenClassName(String name) {
        return SUBHUTI_MATCH_TOKEN_CLASS_NAME.equals(name)
                || GENERATED_SUBHUTI_MATCH_TOKEN_CLASS_NAME.equals(name)
                || "SubhutiMatchToken".equals(name);
    }

    private static Object coerceSubhutiMatchToken(Object value, Class<?> targetType) {
        if (targetType.isInstance(value)) {
            return value;
        }
        if (!isSubhutiMatchTokenShapeObject(value)) {
            return BUILTIN_MISS;
        }
        try {
            Constructor<?> constructor = targetType.getConstructor(
                    String.class,
                    String.class,
                    int.class,
                    Integer.class,
                    Integer.class,
                    Integer.class,
                    Integer.class,
                    Boolean.class);
            return constructor.newInstance(
                    String.valueOf(readRequiredSubhutiMatchTokenValue(value, "tokenName")),
                    String.valueOf(readRequiredSubhutiMatchTokenValue(value, "tokenValue")),
                    intOrDefault(readSubhutiMatchTokenValue(value, "tokenTypeId"), -1),
                    integerOrNull(readSubhutiMatchTokenValue(value, "rowNum")),
                    integerOrNull(readSubhutiMatchTokenValue(value, "columnStartNum")),
                    integerOrNull(readSubhutiMatchTokenValue(value, "columnEndNum")),
                    integerOrNull(readSubhutiMatchTokenValue(value, "index")),
                    booleanOrNull(readSubhutiMatchTokenValue(value, "hasLineBreakBefore")));
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("Failed to coerce generated SubhutiMatchToken to "
                    + targetType.getName(), error);
        }
    }

    private static boolean isSubhutiMatchTokenShapeObject(Object value) {
        if (value instanceof InterpretedInstance interpretedInstance) {
            return isGeneratedSubhutiMatchTokenShape(interpretedInstance);
        }
        if (value == null) {
            return false;
        }
        String className = value.getClass().getName();
        if (SUBHUTI_MATCH_TOKEN_CLASS_NAME.equals(className)
                || GENERATED_SUBHUTI_MATCH_TOKEN_CLASS_NAME.equals(className)) {
            return true;
        }
        return readSubhutiMatchTokenValue(value, "tokenName") != FIELD_LOOKUP_MISS
                && readSubhutiMatchTokenValue(value, "tokenValue") != FIELD_LOOKUP_MISS
                && readSubhutiMatchTokenValue(value, "index") != FIELD_LOOKUP_MISS
                && readSubhutiMatchTokenValue(value, "hasLineBreakBefore") != FIELD_LOOKUP_MISS;
    }

    private static Object readRequiredSubhutiMatchTokenValue(Object value, String name) {
        Object result = readSubhutiMatchTokenValue(value, name);
        if (result == FIELD_LOOKUP_MISS || result == null) {
            throw new IllegalArgumentException("Generated SubhutiMatchToken is missing " + name);
        }
        return result;
    }

    private static Object readSubhutiMatchTokenValue(Object value, String name) {
        if (value instanceof InterpretedInstance interpretedInstance) {
            return generatedJavaHashSetField(interpretedInstance, name);
        }
        Object field = tryReadFieldOrMiss(value, "__qin_field_" + name);
        if (field != FIELD_LOOKUP_MISS) {
            return field;
        }
        field = tryReadFieldOrMiss(value, name);
        if (field != FIELD_LOOKUP_MISS) {
            return field;
        }
        for (String methodName : subhutiMatchTokenMethodNames(name)) {
            Method method = findCompatibleMethod(value.getClass(), methodName, 0, false);
            if (method == null) {
                continue;
            }
            try {
                return method.invoke(value);
            } catch (IllegalAccessException | InvocationTargetException error) {
                throw new IllegalArgumentException("Failed to read SubhutiMatchToken." + methodName, error);
            }
        }
        return FIELD_LOOKUP_MISS;
    }

    private static List<String> subhutiMatchTokenMethodNames(String name) {
        return switch (name) {
            case "tokenName" -> List.of("getTokenName", "tokenName");
            case "tokenValue" -> List.of("getTokenValue", "tokenValue", "value");
            case "tokenTypeId" -> List.of("getTokenTypeId", "tokenTypeId");
            case "rowNum" -> List.of("getRowNum", "rowNum");
            case "columnStartNum" -> List.of("getColumnStartNum", "columnStartNum");
            case "columnEndNum" -> List.of("getColumnEndNum", "columnEndNum");
            case "index" -> List.of("getIndex", "index");
            case "hasLineBreakBefore" -> List.of("getHasLineBreakBefore", "hasLineBreakBefore");
            default -> List.of(name);
        };
    }

    private static Integer integerOrNull(Object value) {
        if (value == FIELD_LOOKUP_MISS || value == null) {
            return null;
        }
        Double number = asNumber(value);
        if (number == null) {
            throw new IllegalArgumentException("Expected integer-compatible value, got: " + simpleName(value));
        }
        return number.intValue();
    }

    private static int intOrDefault(Object value, int defaultValue) {
        Integer integer = integerOrNull(value);
        return integer == null ? defaultValue : integer;
    }

    private static Boolean booleanOrNull(Object value) {
        if (value == FIELD_LOOKUP_MISS || value == null) {
            return null;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        return truthy(value);
    }

    private static Object readJavaRecordComponentValue(
            Map<String, Object> map,
            JavaRecordComponentInfo component) {
        for (String key : component.keys()) {
            if (map.containsKey(key)) {
                return JavaEsmObject.resolveStoredPropertyValue(map.get(key));
            }
        }
        if (component.defaultValue() != NO_DEFAULT_RECORD_VALUE) {
            return component.defaultValue();
        }
        if (component.type().isPrimitive()) {
            throw new IllegalArgumentException("Missing required Java record component " + component.name());
        }
        return null;
    }

    private static Set<String> javaRecordComponentKeys(RecordComponent component) {
        String name = component.getName();
        LinkedHashSet<String> keys = new LinkedHashSet<>();
        keys.add(name);
        keys.add(javaRecordComponentSpreadKey(component));
        keys.add(upperCamel(name));
        if (name.endsWith("Allowed") && name.length() > "Allowed".length()) {
            keys.add(upperCamel(name.substring(0, name.length() - "Allowed".length())));
        }
        if (name.startsWith("is") && name.length() > 2 && Character.isUpperCase(name.charAt(2))) {
            keys.add(name.substring(2));
        }
        return keys;
    }

    private static String javaRecordComponentSpreadKey(RecordComponent component) {
        String name = component.getName();
        if (name.endsWith("Allowed") && name.length() > "Allowed".length()) {
            return upperCamel(name.substring(0, name.length() - "Allowed".length()));
        }
        if (name.startsWith("is") && name.length() > 2 && Character.isUpperCase(name.charAt(2))) {
            return name.substring(2);
        }
        return upperCamel(name);
    }

    private static Map<String, Object> javaRecordEntries(Object record) {
        LinkedHashMap<String, Object> entries = new LinkedHashMap<>();
        for (JavaRecordComponentInfo component : javaRecordInfo(record.getClass()).components()) {
            try {
                entries.put(component.spreadKey(), component.accessor().invoke(record));
            } catch (ReflectiveOperationException error) {
                throw new IllegalArgumentException("Failed to read Java record component "
                        + component.name(), error);
            }
        }
        return entries;
    }

    private static String upperCamel(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static Object coerceJavaFunctionalInterface(Object value, Class<?> parameterType) {
        if (parameterType.isInstance(value)) {
            return value;
        }
        Method functionalMethod = functionalInterfaceMethod(parameterType);
        if (functionalMethod == null) {
            return value;
        }
        Object callable = unwrapExportSlotValue(value);
        if (callable instanceof DirectMethodFunction directMethodFunction) {
            return Proxy.newProxyInstance(
                    parameterType.getClassLoader(),
                    new Class<?>[]{parameterType},
                    (proxy, method, args) -> {
                        if (method.getDeclaringClass() == Object.class) {
                            return switch (method.getName()) {
                                case "toString" -> "QinDirectMethodFunctionalInterfaceProxy("
                                        + parameterType.getName() + ")";
                                case "hashCode" -> System.identityHashCode(proxy);
                                case "equals" -> proxy == (args == null || args.length == 0 ? null : args[0]);
                                default -> throw new UnsupportedOperationException(method.getName());
                            };
                        }
                        Object result = directMethodFunction.invoke(args == null ? new Object[0] : args);
                        if (method.getReturnType() == void.class) {
                            return null;
                        }
                        return coerceArgument(result, method.getReturnType(), method.getGenericReturnType());
                    });
        }
        if (!isRuntimeCallable(callable)) {
            throw new IllegalArgumentException("Expected callable for Java functional interface "
                    + parameterType.getName() + ", got: " + simpleName(value));
        }
        return Proxy.newProxyInstance(
                parameterType.getClassLoader(),
                new Class<?>[]{parameterType},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (method.getName()) {
                            case "toString" -> "QinFunctionalInterfaceProxy(" + parameterType.getName() + ")";
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == (args == null || args.length == 0 ? null : args[0]);
                            default -> throw new UnsupportedOperationException(method.getName());
                        };
                    }
                    Object result = callAny(callable, args == null ? new Object[0] : args);
                    if (method.getReturnType() == void.class) {
                        return null;
                    }
                    return coerceArgument(result, method.getReturnType(), method.getGenericReturnType());
                });
    }

    private static boolean isJavaFunctionalInterface(Class<?> type) {
        return functionalInterfaceMethod(type) != null;
    }

    private static Method functionalInterfaceMethod(Class<?> type) {
        if (!type.isInterface()) {
            return null;
        }
        Method functionalMethod = null;
        for (Method method : type.getMethods()) {
            int modifiers = method.getModifiers();
            if (method.getDeclaringClass() == Object.class
                    || isObjectMethodSignature(method)
                    || Modifier.isStatic(modifiers)
                    || method.isDefault()
                    || !Modifier.isAbstract(modifiers)) {
                continue;
            }
            if (functionalMethod != null && !sameMethodSignature(functionalMethod, method)) {
                return null;
            }
            functionalMethod = method;
        }
        return functionalMethod;
    }

    private static Method functionalInterfaceMethodForCallable(Object callable) {
        if (callable == null) {
            return null;
        }
        Method functionalMethod = null;
        Class<?> type = callable.getClass();
        for (Class<?> candidate : type.getInterfaces()) {
            Method candidateMethod = functionalInterfaceMethod(candidate);
            if (candidateMethod == null) {
                continue;
            }
            if (functionalMethod != null && !sameMethodSignature(functionalMethod, candidateMethod)) {
                return null;
            }
            functionalMethod = candidateMethod;
        }
        return functionalMethod;
    }

    private static boolean isObjectMethodSignature(Method method) {
        try {
            Object.class.getMethod(method.getName(), method.getParameterTypes());
            return true;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }

    private static boolean sameMethodSignature(Method left, Method right) {
        return left.getName().equals(right.getName())
                && Arrays.equals(left.getParameterTypes(), right.getParameterTypes());
    }

    private static Type listElementType(Type genericParameterType) {
        if (!(genericParameterType instanceof ParameterizedType parameterizedType)) {
            return null;
        }
        Type rawType = parameterizedType.getRawType();
        if (!(rawType instanceof Class<?> rawClass) || !List.class.isAssignableFrom(rawClass)) {
            return null;
        }
        Type[] arguments = parameterizedType.getActualTypeArguments();
        return arguments.length == 1 ? arguments[0] : null;
    }

    private static boolean isSubhutiAlternativeType(Type type) {
        if (type instanceof Class<?> clazz) {
            return SUBHUTI_ALTERNATIVE_CLASS_NAME.equals(clazz.getName());
        }
        if (type instanceof ParameterizedType parameterizedType) {
            return isSubhutiAlternativeType(parameterizedType.getRawType());
        }
        return false;
    }

    private static Object coerceSubhutiAlternative(Object value) {
        try {
            Class<?> alternativeClass = Class.forName(SUBHUTI_ALTERNATIVE_CLASS_NAME);
            if (alternativeClass.isInstance(value)) {
                return value;
            }
            if (!(value instanceof Map<?, ?> rawMap)) {
                throw new IllegalArgumentException("Expected { alt: () => ... } for Alternative, got: "
                        + simpleName(value));
            }
            Map<String, Object> map = castMap(rawMap);
            if (map.size() != 1 || !map.containsKey("alt")) {
                throw new IllegalArgumentException("Alternative object literal must have exact shape { alt: callable }");
            }
            Object callable = JavaEsmObject.resolveStoredPropertyValue(map.get("alt"));
            Supplier<Object> supplier = () -> callAny(callable);
            Method ofMethod = alternativeClass.getMethod("of", Supplier.class);
            return ofMethod.invoke(null, supplier);
        } catch (ReflectiveOperationException error) {
            throw new IllegalArgumentException("Failed to lower JS Alternative object to "
                    + SUBHUTI_ALTERNATIVE_CLASS_NAME, error);
        }
    }

    private static Object construct(Object callee, Object... args) {
        return construct(callee, false, args);
    }

    private static Object construct(Object callee, boolean superCallContext, Object... args) {
        callee = unwrapExportSlotValue(callee);
        if (callee instanceof String text) {
            return switch (text) {
                case "Array" -> new ArrayList<>(List.of(args));
                case "Object" -> new LinkedHashMap<String, Object>();
                case "Map", "WeakMap" -> new JavaEsmMapObject(args.length == 0 ? null : args[0]);
                case "Set", "WeakSet" -> new JavaEsmSetObject(args.length == 0 ? null : args[0]);
                case "Proxy" -> createProxyObject(args);
                case "URLSearchParams" -> new JavaEsmUrlSearchParams(args.length == 0 ? null : args[0]);
                case "Date" -> JavaEsmDate.create(args);
                case "String" -> args.length == 0 ? "" : String.valueOf(args[0]);
                case "Boolean" -> args.length != 0 && truthy(args[0]);
                case "Number" -> args.length == 0 ? 0.0d : requireNumber(asNumber(args[0]), text);
                case "Uint8Array" -> JavaEsmTypedArray.uint8(args.length == 0 ? 0 : args[0]);
                case "Uint16Array" -> JavaEsmTypedArray.uint16(args.length == 0 ? 0 : args[0]);
                case "Uint32Array" -> JavaEsmTypedArray.uint32(args.length == 0 ? 0 : args[0]);
                case "TextDecoder" -> args.length == 0
                        ? new JavaEsmTextDecoder()
                        : new JavaEsmTextDecoder(args[0]);
                case "RegExp" -> new JavaEsmRegExp(
                        args.length == 0 ? "" : args[0],
                        args.length >= 2 ? args[1] : null);
                case "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError" -> createErrorObject(text, args);
                default -> throw new IllegalArgumentException("Unsupported constructor: " + text);
            };
        }
        if (callee instanceof Class<?> ownerClass) {
            Object generatedJavaSdkAliasValue = constructGeneratedJavaSdkAlias(ownerClass, args);
            if (generatedJavaSdkAliasValue != CONSTRUCT_MISS) {
                return generatedJavaSdkAliasValue;
            }
            List<String> constructorFailures = new ArrayList<>();
            List<Constructor<?>> constructors = new ArrayList<>(reflectedConstructorCandidates(ownerClass, superCallContext));
            constructors.sort(Comparator.comparingInt(constructor -> runtimeArgumentPenalty(constructor, args)));
            for (Constructor<?> constructor : constructors) {
                if (!constructor.isVarArgs() && constructor.getParameterCount() != args.length) {
                    continue;
                }
                if (constructor.isVarArgs() && args.length < constructor.getParameterCount() - 1) {
                    continue;
                }
                try {
                    constructor.setAccessible(true);
                    Object[] adaptedArgs = constructor.isVarArgs()
                            ? adaptVarArgs(args, constructor.getParameterTypes(), constructor.getGenericParameterTypes())
                            : coerceArguments(args, constructor.getParameterTypes());
                    return constructor.newInstance(adaptedArgs);
                } catch (ReflectiveOperationException | IllegalArgumentException error) {
                    constructorFailures.add(describeConstructorFailure(constructor, error));
                }
            }
            if (isGeneratedJsClass(ownerClass) && !superCallContext) {
                for (Constructor<?> constructor : ownerClass.getDeclaredConstructors()) {
                    if (constructor.isVarArgs()
                            || constructor.getParameterCount() < args.length) {
                        continue;
                    }
                    try {
                        constructor.setAccessible(true);
                        if (constructor.getParameterCount() == 1
                                && constructor.getParameterTypes()[0].isArray()
                                && Object.class.equals(constructor.getParameterTypes()[0].getComponentType())) {
                            return constructor.newInstance((Object) args);
                        }
                        Object[] paddedArgs = Arrays.copyOf(args, constructor.getParameterCount());
                        return constructor.newInstance(coerceArguments(paddedArgs, constructor.getParameterTypes()));
                    } catch (ReflectiveOperationException | IllegalArgumentException error) {
                        constructorFailures.add(describeConstructorFailure(constructor, error));
                    }
                }
            }
            throw new IllegalArgumentException("No compatible constructor: "
                    + ownerClass.getName()
                    + "/"
                    + args.length
                    + (constructorFailures.isEmpty() ? "" : "; failures=" + constructorFailures));
        }
        if (isFunctionDefinition(callee)) {
            return interpretedFunction(castMap((Map<?, ?>) callee)).construct(args);
        }
        if (callee instanceof InterpretedFunction interpretedFunction) {
            return interpretedFunction.construct(args);
        }
        if (callee instanceof QinCallable qinCallable) {
            return qinCallable.call(args);
        }
        if (callee instanceof Map<?, ?> rawMap) {
            throw new IllegalArgumentException("Unsupported constructor target: "
                    + simpleName(callee)
                    + "; keys="
                    + rawMap.keySet());
        }
        throw new IllegalArgumentException("Unsupported constructor target: " + simpleName(callee));
    }

    private static List<Constructor<?>> reflectedConstructorCandidates(Class<?> ownerClass, boolean superCallContext) {
        if (!superCallContext) {
            return List.of(ownerClass.getConstructors());
        }
        List<Constructor<?>> constructors = new ArrayList<>();
        for (Constructor<?> constructor : ownerClass.getDeclaredConstructors()) {
            int modifiers = constructor.getModifiers();
            if (Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers)) {
                constructors.add(constructor);
            }
        }
        return List.copyOf(constructors);
    }

    private static Object constructGeneratedJavaSdkAlias(Class<?> ownerClass, Object[] args) {
        String simpleName = ownerClass.getSimpleName();
        return switch (simpleName) {
            case "__QinJavaUtilArrayList" -> constructGeneratedJavaSdkArrayList(args);
            case "__QinJavaUtilUnmodifiableList" -> constructGeneratedJavaSdkUnmodifiableList(args);
            case "__QinJavaUtilArrayDeque" -> constructGeneratedJavaSdkArrayDeque(args);
            case "__QinJavaUtilHashSet" -> constructGeneratedJavaSdkHashSet(args);
            case "__QinJavaUtilUnmodifiableSet" -> constructGeneratedJavaSdkUnmodifiableSet(args);
            case "__QinJavaUtilHashMap" -> constructGeneratedJavaSdkHashMap(args);
            case "__QinJavaUtilLinkedHashMap" -> constructGeneratedJavaSdkLinkedHashMap(args);
            case "__QinJavaUtilIdentityHashMap" -> constructGeneratedJavaSdkIdentityHashMap(args);
            case "__QinJavaUtilUnmodifiableMap" -> constructGeneratedJavaSdkUnmodifiableMap(args);
            default -> CONSTRUCT_MISS;
        };
    }

    private static ArrayList<Object> constructGeneratedJavaSdkArrayList(Object[] args) {
        if (args.length == 0) {
            return new ArrayList<>();
        }
        if (args.length == 1 && args[0] instanceof Number number) {
            return new ArrayList<>(Math.max(0, number.intValue()));
        }
        if (args.length == 1) {
            return new ArrayList<>(generatedJavaListValues(args[0]));
        }
        throw new IllegalArgumentException("__QinJavaUtilArrayList constructor expects 0 or 1 argument, got: "
                + args.length);
    }

    private static List<Object> constructGeneratedJavaSdkUnmodifiableList(Object[] args) {
        if (args.length == 0) {
            return List.of();
        }
        if (args.length == 1) {
            return Collections.unmodifiableList(new ArrayList<>(generatedJavaListValues(args[0])));
        }
        throw new IllegalArgumentException("__QinJavaUtilUnmodifiableList constructor expects 0 or 1 argument, got: "
                + args.length);
    }

    private static ArrayDeque<Object> constructGeneratedJavaSdkArrayDeque(Object[] args) {
        if (args.length == 0) {
            return new ArrayDeque<>();
        }
        if (args.length == 1 && args[0] instanceof Number number) {
            return new ArrayDeque<>(Math.max(0, number.intValue()));
        }
        if (args.length == 1) {
            return new ArrayDeque<>(generatedJavaListValues(args[0]));
        }
        throw new IllegalArgumentException("__QinJavaUtilArrayDeque constructor expects 0 or 1 argument, got: "
                + args.length);
    }

    private static HashSet<Object> constructGeneratedJavaSdkHashSet(Object[] args) {
        if (args.length == 0) {
            return new HashSet<>();
        }
        if (args.length == 1) {
            return new HashSet<>(generatedJavaListValues(args[0]));
        }
        throw new IllegalArgumentException("__QinJavaUtilHashSet constructor expects 0 or 1 argument, got: "
                + args.length);
    }

    private static Set<Object> constructGeneratedJavaSdkUnmodifiableSet(Object[] args) {
        if (args.length == 0) {
            return Set.of();
        }
        if (args.length == 1) {
            return Collections.unmodifiableSet(new LinkedHashSet<>(generatedJavaListValues(args[0])));
        }
        throw new IllegalArgumentException("__QinJavaUtilUnmodifiableSet constructor expects 0 or 1 argument, got: "
                + args.length);
    }

    private static HashMap<Object, Object> constructGeneratedJavaSdkHashMap(Object[] args) {
        if (args.length == 0) {
            return new HashMap<>();
        }
        if (args.length == 1 && args[0] instanceof Number number) {
            return new HashMap<>(Math.max(0, number.intValue()));
        }
        if (args.length == 1) {
            return new HashMap<>(runtimeMapCopy(args[0]));
        }
        if (args.length == 2 && args[0] instanceof Number capacity && args[1] instanceof Number loadFactor) {
            return new HashMap<>(Math.max(0, capacity.intValue()), loadFactor.floatValue());
        }
        throw new IllegalArgumentException("__QinJavaUtilHashMap constructor expects 0, 1 numeric, or 2 numeric arguments, got: "
                + args.length);
    }

    private static LinkedHashMap<Object, Object> constructGeneratedJavaSdkLinkedHashMap(Object[] args) {
        if (args.length == 0) {
            return new LinkedHashMap<>();
        }
        if (args.length == 1 && args[0] instanceof Number number) {
            return new LinkedHashMap<>(Math.max(0, number.intValue()));
        }
        if (args.length == 2 && args[0] instanceof Number capacity && args[1] instanceof Number loadFactor) {
            return new LinkedHashMap<>(Math.max(0, capacity.intValue()), loadFactor.floatValue());
        }
        if (args.length == 3
                && args[0] instanceof Number capacity
                && args[1] instanceof Number loadFactor) {
            return new LinkedHashMap<>(
                    Math.max(0, capacity.intValue()),
                    loadFactor.floatValue(),
                    truthy(args[2]));
        }
        throw new IllegalArgumentException(
                "__QinJavaUtilLinkedHashMap constructor expects 0, 1 numeric, 2 numeric, or 3 arguments, got: "
                        + args.length);
    }

    private static IdentityHashMap<Object, Object> constructGeneratedJavaSdkIdentityHashMap(Object[] args) {
        if (args.length == 0) {
            return new IdentityHashMap<>();
        }
        if (args.length == 1 && args[0] instanceof Number number) {
            return new IdentityHashMap<>(Math.max(0, number.intValue()));
        }
        throw new IllegalArgumentException("__QinJavaUtilIdentityHashMap constructor expects 0 or 1 numeric argument, got: "
                + args.length);
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, Object> constructGeneratedJavaSdkUnmodifiableMap(Object[] args) {
        if (args.length == 0) {
            return Map.of();
        }
        if (args.length == 1) {
            return Collections.unmodifiableMap(runtimeMapCopy(args[0]));
        }
        throw new IllegalArgumentException("__QinJavaUtilUnmodifiableMap constructor expects 0 or 1 map argument, got: "
                + args.length);
    }

    private static Object createProxyObject(Object[] args) {
        if (args.length < 2) {
            throw new IllegalArgumentException("Proxy constructor expects target and handler");
        }
        return new ProxyObject(args[0], args[1]);
    }

    private static boolean isGeneratedJsClass(Class<?> ownerClass) {
        if (ownerClass == null) {
            return false;
        }
        Module ownerModule = ownerClass.getModule();
        if (ownerModule != null && ownerModule.isNamed() && ownerModule.getName().startsWith("java.")) {
            return false;
        }
        String name = ownerClass.getName();
        String simpleName = ownerClass.getSimpleName();
        return hasGeneratedDeclarationClassMarker(ownerClass)
                || hasGeneratedJsConstructor(ownerClass)
                || name.startsWith("__Qin")
                || name.startsWith("com_")
                || simpleName.startsWith("__Qin")
                || simpleName.startsWith("com_");
    }

    private static boolean hasGeneratedDeclarationClassMarker(Class<?> ownerClass) {
        try {
            Method marker = ownerClass.getDeclaredMethod("__qin_generated_declaration_class");
            return Modifier.isStatic(marker.getModifiers())
                    && (marker.getReturnType() == boolean.class || marker.getReturnType() == Boolean.class);
        } catch (NoSuchMethodException e) {
            return false;
        }
    }

    private static boolean hasGeneratedJsConstructor(Class<?> ownerClass) {
        for (Constructor<?> constructor : ownerClass.getDeclaredConstructors()) {
            if (constructor.getParameterCount() == 1
                    && constructor.getParameterTypes()[0].isArray()
                    && Object.class.equals(constructor.getParameterTypes()[0].getComponentType())) {
                return true;
            }
        }
        return false;
    }

    private static String describeConstructorFailure(Constructor<?> constructor, Exception error) {
        Throwable cause = error instanceof InvocationTargetException invocationTargetException
                && invocationTargetException.getCause() != null
                ? invocationTargetException.getCause()
                : error;
        return constructor
                + " -> "
                + cause.getClass().getSimpleName()
                + ": "
                + String.valueOf(cause.getMessage())
                + throwableCauseChain(cause, 6)
                + stackTraceSummary(cause, 32);
    }

    private static Throwable invocationCause(InvocationTargetException error) {
        Throwable cause = error.getCause();
        return cause == null ? error : cause;
    }

    private static String reflectionFailureSummary(Throwable error) {
        Throwable cause = error instanceof InvocationTargetException invocationTargetException
                ? invocationCause(invocationTargetException)
                : error;
        return "; rootCauseClass="
                + cause.getClass().getName()
                + "; rootCauseMessage="
                + boundedDiagnosticText(cause.getMessage(), 2048)
                + throwableCauseChain(cause, 6)
                + stackTraceSummary(cause, 24);
    }

    private static String throwableCauseChain(Throwable throwable, int limit) {
        StringBuilder builder = new StringBuilder();
        Throwable current = throwable.getCause();
        int depth = 0;
        while (current != null && depth < limit) {
            builder.append("; cause")
                    .append(depth + 1)
                    .append("=")
                    .append(current.getClass().getSimpleName())
                    .append(": ")
                    .append(boundedDiagnosticText(current.getMessage(), 2048));
            current = current.getCause();
            depth++;
        }
        return builder.toString();
    }

    private static String stackTraceSummary(Throwable throwable, int limit) {
        StackTraceElement[] stack = throwable.getStackTrace();
        if (stack == null || stack.length == 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder("; stack=");
        int count = Math.min(limit, stack.length);
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                builder.append(" <- ");
            }
            builder.append(stack[i].getClassName())
                    .append(".")
                    .append(stack[i].getMethodName())
                    .append(":")
                    .append(stack[i].getLineNumber());
        }
        if (stack.length > count) {
            builder.append(" <- ...");
        }
        return builder.toString();
    }

    private static String boundedDiagnosticText(Object value, int limit) {
        String text = String.valueOf(value);
        if (text.length() <= limit) {
            return text;
        }
        return text.substring(0, Math.max(0, limit))
                + "...(truncated "
                + (text.length() - limit)
                + " chars)";
    }

    private static Object tryReadField(Object target, String name) {
        Object value = tryReadFieldOrMiss(target, name);
        return value == FIELD_LOOKUP_MISS ? null : value;
    }

    private static Object tryReadFieldOrMiss(Object target, String name) {
        Class<?> ownerClass = target instanceof Class<?> clazz ? clazz : target.getClass();
        boolean staticOnly = target instanceof Class<?>;
        Field field = findAccessibleField(ownerClass, name, staticOnly);
        if (field == null) {
            return FIELD_LOOKUP_MISS;
        }
        try {
            return field.get(staticOnly ? null : target);
        } catch (IllegalAccessException ignored) {
            return FIELD_LOOKUP_MISS;
        }
    }

    private static boolean tryWriteField(Object target, String name, Object value) {
        Class<?> ownerClass = target instanceof Class<?> clazz ? clazz : target.getClass();
        boolean staticOnly = target instanceof Class<?>;
        Field field = findAccessibleField(ownerClass, name, staticOnly);
        if (field == null || Modifier.isFinal(field.getModifiers())) {
            return false;
        }
        try {
            Object coerced = coerceArgument(value, field.getType(), field.getGenericType());
            field.set(staticOnly ? null : target, coerced);
            if (staticOnly) {
                traceStaticFieldCoercion("field-write", ownerClass, name, value, field, coerced);
            }
            return true;
        } catch (IllegalAccessException | IllegalArgumentException e) {
            if (staticOnly) {
                traceStaticFieldCoercion("field-write-failed", ownerClass, name, value, field, e);
            }
            return false;
        }
    }

    private static void traceStaticFieldCoercion(
            String stage,
            Class<?> ownerClass,
            String name,
            Object value,
            Field field,
            Object detail) {
        if (!Boolean.getBoolean("qin.debug.staticFieldCoercion")) {
            return;
        }
        System.err.println("[JavaEsmGlobal] static-field-coercion stage=" + stage
                + " owner=" + (ownerClass == null ? "null" : ownerClass.getName())
                + " property=" + name
                + " fieldType=" + (field == null ? "null" : field.getType().getName())
                + " value=" + summarizeRuntimeValue(value)
                + " valueClass=" + (value == null ? "null" : value.getClass().getName())
                + " detail=" + summarizeRuntimeValue(detail)
                + " detailClass=" + (detail == null ? "null" : detail.getClass().getName()));
    }

    private static void traceGeneratedListExtraction(Object value, List<Object> items, String path) {
        if (!Boolean.getBoolean("qin.debug.staticFieldCoercion")) {
            return;
        }
        System.err.println("[JavaEsmGlobal] generated-list-extraction path=" + path
                + " value=" + summarizeRuntimeValue(value)
                + " valueClass=" + (value == null ? "null" : value.getClass().getName())
                + " items=" + summarizeRuntimeValue(items)
                + " size=" + (items == null ? "null" : items.size()));
    }

    private static Field findAccessibleField(Class<?> ownerClass, String name, boolean staticOnly) {
        FieldLookupKey cacheKey = new FieldLookupKey(ownerClass, name, staticOnly);
        Object cached = FIELD_LOOKUP_CACHE.get(cacheKey);
        if (cached != null) {
            return cached == FIELD_LOOKUP_MISS ? null : (Field) cached;
        }
        Field field = findAccessibleFieldUncached(ownerClass, name, staticOnly);
        FIELD_LOOKUP_CACHE.put(cacheKey, field == null ? FIELD_LOOKUP_MISS : field);
        return field;
    }

    private static Field findAccessibleFieldUncached(Class<?> ownerClass, String name, boolean staticOnly) {
        for (Field field : ownerClass.getFields()) {
            if (runtimeFieldNameMatches(field.getName(), name)
                    && (!staticOnly || Modifier.isStatic(field.getModifiers()))) {
                return field;
            }
        }
        for (Class<?> current = ownerClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                int modifiers = field.getModifiers();
                if (staticOnly && !Modifier.isStatic(modifiers)) {
                    continue;
                }
                if (!Modifier.isPublic(modifiers) && !Modifier.isProtected(modifiers)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                } catch (RuntimeException ignored) {
                    continue;
                }
                return field;
            } catch (NoSuchFieldException ignored) {
                // Continue searching the superclass chain.
            }
        }
        return null;
    }

    private static boolean runtimeFieldNameMatches(String actualFieldName, String requestedFieldName) {
        if (actualFieldName == null || requestedFieldName == null) {
            return false;
        }
        return actualFieldName.equals(requestedFieldName)
                || actualFieldName.equals("__qin_field_" + requestedFieldName)
                || requestedFieldName.equals("__qin_field_" + actualFieldName);
    }

    private record FieldLookupKey(Class<?> ownerClass, String name, boolean staticOnly) {
    }

    private record MethodLookupKey(Class<?> ownerClass, String name, int argCount, boolean staticOnly) {
    }

    private record MethodCandidateKey(Class<?> ownerClass, String name, int argCount, boolean staticOnly) {
    }

    private record TypedMethodLookupKey(Class<?> ownerClass, String name, List<Class<?>> argTypes, boolean staticOnly) {
    }

    private record PrototypeMethodCallable(Method method) {
    }

    private record GeneratedEnumMetadata(String name, Object ordinal) {
    }

    private static final class NullMethodArgument {
        private NullMethodArgument() {
        }
    }

    private record JavaRecordInfo(
            Class<?> recordType,
            JavaRecordComponentInfo[] components,
            Constructor<?> constructor,
            boolean hasDefaultRecord) {
    }

    private record JavaRecordComponentInfo(
            String name,
            Class<?> type,
            Type genericType,
            Method accessor,
            Set<String> keys,
            String spreadKey,
            Object defaultValue) {
    }

    private static int toIndex(Object value) {
        Double number = asNumber(value);
        return number == null ? -1 : number.intValue();
    }

    private static int arrayIndexOrMinusOne(String value) {
        if (value == null || value.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!isAsciiDigit(value.charAt(i))) {
                return -1;
            }
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static int toInt32(Object value) {
        Double number = asNumber(value);
        if (number == null || !Double.isFinite(number) || number == 0.0d) {
            return 0;
        }
        return number.intValue();
    }

    private static boolean looseEquals(Object left, Object right) {
        if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
            return strictEquals(leftNumber, rightNumber);
        }
        if (sameValueZero(left, right)) {
            return true;
        }
        Double leftNumber = asNumber(left);
        Double rightNumber = asNumber(right);
        return leftNumber != null && rightNumber != null && leftNumber.doubleValue() == rightNumber.doubleValue();
    }

    private static boolean isFloatingNaN(Number value) {
        return (value instanceof Float || value instanceof Double) && Double.isNaN(value.doubleValue());
    }

    static boolean sameValueZero(Object left, Object right) {
        if (left == right) {
            return true;
        }
        if (left instanceof Number && right instanceof Number) {
            return JavaEsmIdentityKey.of(left).equals(JavaEsmIdentityKey.of(right));
        }
        if (isObjectLike(left) || isObjectLike(right)) {
            return false;
        }
        return Objects.equals(left, right);
    }

    private static boolean generatedJavaEnumValueEquals(Object left, Object right) {
        if (left == null || right == null) {
            return false;
        }
        Object leftName = generatedJavaEnumMetadata(left, "__qinEnumName");
        Object rightName = generatedJavaEnumMetadata(right, "__qinEnumName");
        Object leftOrdinal = generatedJavaEnumMetadata(left, "__qinEnumOrdinal");
        Object rightOrdinal = generatedJavaEnumMetadata(right, "__qinEnumOrdinal");
        if (Boolean.getBoolean("qin.debug.generatedEnumEquality")) {
            System.err.println("[JavaEsmGlobal] generated-enum-equality"
                    + " left=" + summarizeRuntimeValue(left)
                    + " right=" + summarizeRuntimeValue(right)
                    + " leftClass=" + left.getClass().getName()
                    + " rightClass=" + right.getClass().getName()
                    + " sameClass=" + (left.getClass() == right.getClass())
                    + " leftName=" + summarizeRuntimeValue(leftName)
                    + " rightName=" + summarizeRuntimeValue(rightName)
                    + " leftOrdinal=" + summarizeRuntimeValue(leftOrdinal)
                    + " rightOrdinal=" + summarizeRuntimeValue(rightOrdinal));
        }
        if (leftName == FIELD_LOOKUP_MISS
                || rightName == FIELD_LOOKUP_MISS
                || leftOrdinal == FIELD_LOOKUP_MISS
                || rightOrdinal == FIELD_LOOKUP_MISS) {
            return false;
        }
        if (!Objects.equals(String.valueOf(leftName), String.valueOf(rightName))
                || !generatedJavaEnumOrdinalEquals(leftOrdinal, rightOrdinal)) {
            return false;
        }
        return true;
    }

    private static boolean generatedJavaEnumOrdinalEquals(Object leftOrdinal, Object rightOrdinal) {
        Double leftNumber = asNumber(leftOrdinal);
        Double rightNumber = asNumber(rightOrdinal);
        if (leftNumber != null && rightNumber != null) {
            return Double.compare(leftNumber, rightNumber) == 0;
        }
        return Objects.equals(String.valueOf(leftOrdinal), String.valueOf(rightOrdinal));
    }

    private static Object generatedJavaEnumMetadata(Object value, String name) {
        GeneratedEnumMetadata metadata = GENERATED_ENUM_METADATA.get(value);
        if (metadata != null) {
            if ("__qinEnumName".equals(name)) {
                return metadata.name();
            }
            if ("__qinEnumOrdinal".equals(name)) {
                return metadata.ordinal();
            }
        }
        try {
            Object memberMetadata = __qin_member_get__(value, name);
            return memberMetadata == null ? FIELD_LOOKUP_MISS : memberMetadata;
        } catch (RuntimeException | Error ignored) {
            return FIELD_LOOKUP_MISS;
        }
    }

    private static String generatedJavaEnumOwnerKey(Object value) {
        if (value instanceof InterpretedInstance interpretedInstance
                && interpretedInstance.constructorFunction instanceof InterpretedFunction classFunction) {
            return generatedJavaEnumOwnerName(classFunction.classDebugName());
        }
        return generatedJavaEnumOwnerName(value.getClass().getName());
    }

    private static String generatedJavaEnumOwnerName(String className) {
        int moduleSeparator = className.lastIndexOf('$');
        if (moduleSeparator >= 0 && moduleSeparator + 1 < className.length()) {
            return className.substring(moduleSeparator + 1);
        }
        return className;
    }

    private static boolean isObjectLike(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof CharSequence
                || value instanceof Number
                || value instanceof Boolean
                || value instanceof Character) {
            return false;
        }
        return true;
    }

    private static String typeOf(Object value) {
        if (value == null) {
            return "undefined";
        }
        if (value instanceof String) {
            return "string";
        }
        if (value instanceof Number) {
            return "number";
        }
        if (value instanceof Boolean) {
            return "boolean";
        }
        if (value instanceof JavaEsmSymbol.JavaSymbol) {
            return "symbol";
        }
        if (value instanceof QinCallable
                || value instanceof Method
                || value instanceof Class<?>
                || value instanceof PrototypeMethodCallable
                || isFunctionDefinition(value)) {
            return "function";
        }
        return "object";
    }

    private static Double asNumber(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String text) {
            String trimmed = text.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            if (!"NaN".equals(trimmed)
                    && !"Infinity".equals(trimmed)
                    && !"+Infinity".equals(trimmed)
                    && !"-Infinity".equals(trimmed)
                    && !isJsDecimalNumberLiteral(trimmed)) {
                return null;
            }
            return Double.parseDouble(trimmed);
        }
        return null;
    }

    private static boolean isJsDecimalNumberLiteral(String text) {
        int length = text.length();
        int index = 0;
        if (index < length && (text.charAt(index) == '+' || text.charAt(index) == '-')) {
            index++;
        }

        boolean digitsBeforeDot = false;
        while (index < length && isAsciiDigit(text.charAt(index))) {
            digitsBeforeDot = true;
            index++;
        }

        boolean digitsAfterDot = false;
        if (index < length && text.charAt(index) == '.') {
            index++;
            while (index < length && isAsciiDigit(text.charAt(index))) {
                digitsAfterDot = true;
                index++;
            }
        }

        if (!digitsBeforeDot && !digitsAfterDot) {
            return false;
        }

        if (index < length && (text.charAt(index) == 'e' || text.charAt(index) == 'E')) {
            index++;
            if (index < length && (text.charAt(index) == '+' || text.charAt(index) == '-')) {
                index++;
            }
            boolean exponentDigits = false;
            while (index < length && isAsciiDigit(text.charAt(index))) {
                exponentDigits = true;
                index++;
            }
            if (!exponentDigits) {
                return false;
            }
        }

        return index == length;
    }

    private static boolean isAsciiDigit(char ch) {
        return ch >= '0' && ch <= '9';
    }

    private static Double toJsNumber(Object value) {
        if (value == null) {
            return 0.0d;
        }
        if (value instanceof Boolean bool) {
            return bool ? 1.0d : 0.0d;
        }
        if (value instanceof String text && text.trim().isEmpty()) {
            return 0.0d;
        }
        Double number = asNumber(value);
        return number == null ? Double.NaN : number;
    }

    private static double jsNumericOperand(Object value) {
        return toJsNumber(value);
    }

    private static Double requireNumber(Double value, String operator) {
        if (value == null) {
            throw new IllegalArgumentException("Expected numeric operand for " + operator);
        }
        return value;
    }

    private static boolean truthy(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof Boolean bool) {
            return bool;
        }
        if (value instanceof Number number) {
            return number.doubleValue() != 0.0d && !Double.isNaN(number.doubleValue());
        }
        if (value instanceof String text) {
            return !text.isEmpty();
        }
        return true;
    }

    public static Iterable<?> __qin_for_of_iterable__(Object value) {
        return asIterableForOf(value);
    }

    static Iterable<?> asIterableForOf(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("for...of cannot iterate null");
        }
        if (value instanceof Iterable<?> iterable) {
            return iterable;
        }
        if (value instanceof InterpretedInstance interpretedInstance) {
            List<Object> javaListItems = interpretedInstance.interpretedJavaListItems();
            if (javaListItems != null) {
                return javaListItems;
            }
        }
        if (!(value instanceof String)
                && !(value instanceof Number)
                && !(value instanceof Boolean)
                && !(value instanceof Character)
                && !(value instanceof Class<?>)) {
            Object items = __qin_member_get__(value, "__items");
            if (items instanceof Iterable<?> iterable) {
                return iterable;
            }
            if (items != null && items.getClass().isArray()) {
                int length = Array.getLength(items);
                List<Object> arrayItems = new ArrayList<>(length);
                for (int i = 0; i < length; i++) {
                    arrayItems.add(Array.get(items, i));
                }
                return arrayItems;
            }
            Iterable<?> generatedCollectionIterable = generatedJavaCollectionFacadeIterable(value);
            if (generatedCollectionIterable != null) {
                return generatedCollectionIterable;
            }
        }
        if (value instanceof CharSequence text) {
            List<String> chars = new ArrayList<>(text.length());
            for (int i = 0; i < text.length(); i++) {
                chars.add(String.valueOf(text.charAt(i)));
            }
            return chars;
        }
        if (value instanceof JavaEsmSetObject setObject) {
            return setObject.values();
        }
        if (value instanceof JavaEsmMapObject mapObject) {
            return mapObject.entries();
        }
        if (value.getClass().isArray()) {
            int length = Array.getLength(value);
            List<Object> items = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                items.add(Array.get(value, i));
            }
            return items;
        }
        if (value instanceof Map<?, ?> map) {
            List<Object> entries = new ArrayList<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                entries.add(List.of(entry.getKey(), entry.getValue()));
            }
            return entries;
        }
        Object iteratorMethod = __qin_member_get__(value, JavaEsmSymbol.iterator());
        if (iteratorMethod != null) {
            Object iterator = callRuntimeMethodValue(value, iteratorMethod);
            return iterableFromJsIterator(iterator);
        }
        throw new IllegalArgumentException("Unsupported for...of target: " + simpleName(value));
    }

    private static Iterable<?> generatedJavaCollectionFacadeIterable(Object value) {
        if (value == null) {
            return null;
        }
        String simpleName = value.getClass().getSimpleName();
        if (!simpleName.startsWith("__QinJavaUtil")) {
            return null;
        }
        Method toArrayMethod = findCompatibleMethod(value.getClass(), "toArray", 0, false);
        if (toArrayMethod == null) {
            return null;
        }
        Object items;
        try {
            items = toArrayMethod.invoke(value);
        } catch (IllegalAccessException e) {
            return null;
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalArgumentException("Failed to iterate generated Java collection facade", cause);
        }
        if (items == value || items == null) {
            return null;
        }
        if (items instanceof Iterable<?> iterable) {
            return iterable;
        }
        if (items.getClass().isArray()) {
            int length = Array.getLength(items);
            List<Object> arrayItems = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                arrayItems.add(Array.get(items, i));
            }
            return arrayItems;
        }
        return null;
    }

    private static Iterable<Object> iterableFromJsIterator(Object iterator) {
        if (iterator == null) {
            throw new IllegalArgumentException("Iterator method returned null");
        }
        if (iterator instanceof Iterator<?> javaIterator) {
            return () -> new Iterator<>() {
                @Override
                public boolean hasNext() {
                    return javaIterator.hasNext();
                }

                @Override
                public Object next() {
                    return javaIterator.next();
                }
            };
        }
        return () -> new Iterator<>() {
            private Object nextValue;
            private boolean nextDone;
            private boolean loaded;

            @Override
            public boolean hasNext() {
                load();
                return !nextDone;
            }

            @Override
            public Object next() {
                load();
                if (nextDone) {
                    throw new NoSuchElementException();
                }
                Object value = nextValue;
                loaded = false;
                nextValue = null;
                return value;
            }

            private void load() {
                if (loaded) {
                    return;
                }
                Object nextFunction = __qin_member_get__(iterator, "next");
                if (nextFunction == null) {
                    throw new IllegalArgumentException("Iterator object does not expose next()");
                }
                Object result = callRuntimeMethodValue(iterator, nextFunction);
                nextDone = truthy(__qin_member_get__(result, "done"));
                nextValue = __qin_member_get__(result, "value");
                loaded = true;
            }
        };
    }

    private static Object createErrorObject(String name, Object[] args) {
        LinkedHashMap<String, Object> error = new LinkedHashMap<>();
        String message = args.length == 0 || args[0] == null ? "" : String.valueOf(args[0]);
        error.put("name", name);
        error.put("message", message);
        return error;
    }

    private static String jsString(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number number) {
            double doubleValue = number.doubleValue();
            if (Double.isNaN(doubleValue) || Double.isInfinite(doubleValue)) {
                return String.valueOf(doubleValue);
            }
            if (doubleValue == Math.rint(doubleValue)) {
                return Long.toString((long) doubleValue);
            }
            return String.valueOf(doubleValue);
        }
        if (value instanceof Double number) {
            if (number.isNaN() || number.isInfinite()) {
                return String.valueOf(number);
            }
            if (number == Math.rint(number)) {
                return Long.toString(number.longValue());
            }
            return String.valueOf(number);
        }
        if (value instanceof Float number) {
            if (number.isNaN() || number.isInfinite()) {
                return String.valueOf(number);
            }
            if (number == Math.rint(number)) {
                return Long.toString(number.longValue());
            }
            return String.valueOf(number);
        }
        return String.valueOf(value);
    }

    private static String simpleName(Object value) {
        return value == null ? "null" : value.getClass().getSimpleName();
    }

    private static String summarizeRuntimeValue(Object value) {
        return summarizeRuntimeValue(value, 0, new IdentityHashMap<>());
    }

    private static String runtimeStackHint() {
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        List<String> frames = new ArrayList<>();
        for (StackTraceElement frame : stack) {
            String className = frame.getClassName();
            if (className.startsWith("com.qin.runtime.generated.")
                    || className.startsWith("com.qin.lang.runtime.JavaEsmGlobal")) {
                frames.add(className + "." + frame.getMethodName());
            }
            if (frames.size() >= 8) {
                break;
            }
        }
        return frames.toString();
    }

    private static String summarizeRuntimeValue(Object value, int depth, IdentityHashMap<Object, Boolean> seen) {
        if (value == null) {
            return "null";
        }
        if (depth > 5) {
            return simpleName(value);
        }
        if (value instanceof String text) {
            return "\"" + truncateRuntimeSummary(text) + "\"";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (seen.containsKey(value)) {
            return "[Circular " + simpleName(value) + "]";
        }
        seen.put(value, Boolean.TRUE);
        if (value instanceof InterpretedInstance instance) {
            Map<String, Object> fields = instance.fieldSnapshot();
            Object name = fields.get("name");
            Object message = fields.get("message");
            return "InterpretedInstance(name="
                    + summarizeRuntimeValue(name, depth + 1, seen)
                    + ", message="
                    + summarizeRuntimeValue(message, depth + 1, seen)
                    + ", fields="
                    + summarizeRuntimeMap(fields, depth + 1, seen, 16)
                    + ", methods="
                    + summarizeRuntimeCollection(instance.methodNames(), depth + 1, seen, 12)
                    + ")";
        }
        if (value instanceof Map<?, ?> map) {
            Object name = safeMapLookup(map, "name");
            Object message = safeMapLookup(map, "message");
            if (name != null || message != null) {
                return "MapError(name="
                        + summarizeRuntimeValue(name, depth + 1, seen)
                        + ", message="
                        + summarizeRuntimeValue(message, depth + 1, seen)
                        + ", fields="
                        + summarizeRuntimeMap(map, depth + 1, seen, 16)
                        + ")";
            }
            return "Map" + summarizeRuntimeMap(map, depth + 1, seen, 10);
        }
        if (value instanceof Collection<?> collection) {
            return simpleName(value) + summarizeRuntimeCollection(collection, depth + 1, seen, 10);
        }
        String type = value.getClass().getName();
        String text = String.valueOf(value);
        text = truncateRuntimeSummary(text);
        return type + "(" + text + ")";
    }

    private static Object safeMapLookup(Map<?, ?> map, Object key) {
        try {
            return map.get(key);
        } catch (ClassCastException ex) {
            return null;
        }
    }

    private static String summarizeRuntimeMap(
            Map<?, ?> map,
            int depth,
            IdentityHashMap<Object, Boolean> seen,
            int limit) {
        StringBuilder builder = new StringBuilder("{");
        int index = 0;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (index > 0) {
                builder.append(", ");
            }
            if (index >= limit) {
                builder.append("... +").append(map.size() - index).append(" more");
                break;
            }
            builder.append(String.valueOf(entry.getKey()))
                    .append("=")
                    .append(summarizeRuntimeValue(entry.getValue(), depth + 1, seen));
            index++;
        }
        return builder.append("}").toString();
    }

    private static String summarizeRuntimeCollection(
            Collection<?> collection,
            int depth,
            IdentityHashMap<Object, Boolean> seen,
            int limit) {
        StringBuilder builder = new StringBuilder("[");
        int index = 0;
        for (Object item : collection) {
            if (index > 0) {
                builder.append(", ");
            }
            if (index >= limit) {
                builder.append("... +").append(collection.size() - index).append(" more");
                break;
            }
            builder.append(summarizeRuntimeValue(item, depth + 1, seen));
            index++;
        }
        return builder.append("]").toString();
    }

    private static String truncateRuntimeSummary(String text) {
        if (text.length() > 240) {
            return text.substring(0, 240) + "...";
        }
        return text;
    }

    private static final Object BUILTIN_MISS = new Object();

    private static Object tryCallBuiltinNamespace(Object target, String methodName, Object[] args) {
        if (!(target instanceof String builtinName)) {
            return BUILTIN_MISS;
        }
        return switch (builtinName) {
            case "Math" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "JSON" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "Number" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "Array" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "Object" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "Map" -> invokeJavaUtilMapNamespace(methodName, args);
            case "String" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "RegExp" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "Date" -> invokeBuiltinNamespace(builtinName, methodName, args);
            case "Symbol" -> invokeSymbolNamespace(methodName, args);
            case "Promise" -> invokePromiseNamespace(methodName, args);
            case "fs", "node:fs", "path", "node:path", "url", "node:url", "util", "node:util",
                    "process", "node:process", "module", "node:module", "crypto", "node:crypto",
                    "tty", "node:tty" -> invokeHostRuntimeNamespace(builtinName, methodName, args);
            default -> BUILTIN_MISS;
        };
    }

    private static Object tryReadBuiltinNamespaceMember(String builtinName, Object property) {
        String key = propertyKey(property);
        if ("Object".equals(builtinName) && "prototype".equals(key)) {
            return ObjectPrototype.INSTANCE;
        }
        Object method = tryReadBuiltinNamespaceMethod(builtinName, key);
        if (method != BUILTIN_MISS) {
            return method;
        }
        return switch (builtinName) {
            case "Number" -> {
                Object value = JavaEsmNumber.staticMemberGet(property);
                yield value == null ? BUILTIN_MISS : value;
            }
            case "Symbol" -> {
                if ("iterator".equals(key)) {
                    yield JavaEsmSymbol.iterator();
                }
                yield BUILTIN_MISS;
            }
            case "process", "node:process" -> {
                Object value = NodeHostRuntime.processMember(key);
                yield value == null ? BUILTIN_MISS : value;
            }
            default -> BUILTIN_MISS;
        };
    }

    private static Object tryReadGlobalObjectBuiltin(String key) {
        return switch (key) {
            case "Math", "JSON", "Number", "Object", "Array", "Map", "Set", "Proxy", "Promise", "Symbol",
                    "WeakMap", "WeakSet", "Date", "String", "Boolean",
                    "Uint8Array", "Uint16Array", "Uint32Array", "TextDecoder", "URLSearchParams",
                    "RegExp", "Error", "TypeError", "RangeError", "ReferenceError", "SyntaxError" -> key;
            case "Infinity" -> Double.POSITIVE_INFINITY;
            case "NaN", "undefined" -> null;
            default -> BUILTIN_MISS;
        };
    }

    private static Object tryReadBuiltinNamespaceMethod(String builtinName, String methodName) {
        Class<?> owner = switch (builtinName) {
            case "Math" -> JavaEsmMath.class;
            case "JSON" -> JavaEsmJson.class;
            case "Number" -> JavaEsmNumber.class;
            case "Array" -> JavaEsmArray.class;
            case "Object" -> JavaEsmObject.class;
            case "RegExp" -> JavaEsmRegExp.class;
            case "Date" -> JavaEsmDate.class;
            default -> null;
        };
        if (owner == null) {
            return BUILTIN_MISS;
        }
        for (Method method : owner.getMethods()) {
            if (Modifier.isStatic(method.getModifiers()) && method.getName().equals(methodName)) {
                return new NativeFunction(methodName, args -> invokeBuiltinNamespace(builtinName, methodName, args));
            }
        }
        return BUILTIN_MISS;
    }

    private static Object tryCallObjectPrototypeMethod(Object target, String methodName, Object[] args) {
        return switch (methodName) {
            case "hasOwnProperty" -> {
                if (args.length != 1) {
                    throw new IllegalArgumentException("Object.prototype.hasOwnProperty expects exactly 1 argument");
                }
                yield JavaEsmObject.hasOwn(target, args[0]);
            }
            default -> BUILTIN_MISS;
        };
    }

    private static Object invokeSymbolNamespace(String methodName, Object[] args) {
        return switch (methodName) {
            case "for" -> JavaEsmSymbol.for_(args.length == 0 ? "" : args[0]);
            case "keyFor" -> {
                if (args.length != 1) {
                    throw new IllegalArgumentException("Symbol.keyFor expects exactly 1 argument");
                }
                yield JavaEsmSymbol.keyFor(args[0]);
            }
            default -> BUILTIN_MISS;
        };
    }

    private static Object invokePromiseNamespace(String methodName, Object[] args) {
        return switch (methodName) {
            case "resolve" -> ImmediatePromise.resolved(args.length == 0 ? null : args[0]);
            case "reject" -> ImmediatePromise.rejected(args.length == 0 ? null : args[0]);
            default -> BUILTIN_MISS;
        };
    }

    private static Object invokeJavaUtilMapNamespace(String methodName, Object[] args) {
        return switch (methodName) {
            case "of" -> javaUtilMapOf(args);
            case "copyOf" -> {
                if (args.length != 1) {
                    yield BUILTIN_MISS;
                }
                yield Collections.unmodifiableMap(runtimeMapCopy(args[0]));
            }
            default -> BUILTIN_MISS;
        };
    }

    private static Map<Object, Object> javaUtilMapOf(Object[] args) {
        if (args.length % 2 != 0) {
            throw new IllegalArgumentException("Map.of expects key/value pairs, got " + args.length + " values");
        }
        LinkedHashMap<Object, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i += 2) {
            map.put(args[i], args[i + 1]);
        }
        return Collections.unmodifiableMap(map);
    }

    private static LinkedHashMap<Object, Object> runtimeMapCopy(Object source) {
        source = unwrapExportSlotValue(source);
        if (source == null) {
            throw new NullPointerException("Map.copyOf source");
        }
        LinkedHashMap<Object, Object> copy = new LinkedHashMap<>();
        if (source instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                copy.put(entry.getKey(), entry.getValue());
            }
            return copy;
        }
        if (source instanceof JavaEsmMapObject mapObject) {
            for (Map.Entry<Object, Object> entry : mapObject.rawEntryList()) {
                copy.put(entry.getKey(), entry.getValue());
            }
            return copy;
        }
        LinkedHashMap<Object, Object> generatedMapFacadeCopy = runtimeGeneratedJavaMapFacadeCopy(source);
        if (generatedMapFacadeCopy != null) {
            return generatedMapFacadeCopy;
        }
        if (source instanceof InterpretedInstance interpretedInstance) {
            if (isGeneratedJavaHashMapShape(interpretedInstance)) {
                for (Map.Entry<Object, Object> entry : generatedJavaHashMapEntries(interpretedInstance)) {
                    copy.put(entry.getKey(), entry.getValue());
                }
                return copy;
            }
            Object nestedSource = interpretedInstance.fields.get("__source");
            if (nestedSource != null || interpretedInstance.fields.containsKey("__source")) {
                return runtimeMapCopy(JavaEsmObject.resolveStoredPropertyValue(nestedSource));
            }
        }
        throw new IllegalArgumentException("Map.copyOf source is not map-like: " + simpleName(source));
    }

    private static LinkedHashMap<Object, Object> runtimeGeneratedJavaMapFacadeCopy(Object source) {
        if (!isGeneratedJavaMapFacade(source)) {
            return null;
        }
        Object entries = tryInvokeZeroArgumentMethod(source, "entrySet");
        if (entries == INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            Object nestedSource = tryReadField(source, "__source");
            if (nestedSource != null) {
                return runtimeMapCopy(JavaEsmObject.resolveStoredPropertyValue(nestedSource));
            }
            return null;
        }
        LinkedHashMap<Object, Object> copy = new LinkedHashMap<>();
        for (Object entry : generatedJavaListValues(entries)) {
            copy.put(runtimeMapEntryKey(entry), runtimeMapEntryValue(entry));
        }
        return copy;
    }

    private static boolean isGeneratedJavaMapFacade(Object source) {
        if (source == null
                || source instanceof String
                || source instanceof Number
                || source instanceof Boolean
                || source instanceof Character
                || source instanceof Class<?>) {
            return false;
        }
        String simpleName = source.getClass().getSimpleName();
        return "__QinJavaUtilHashMap".equals(simpleName)
                || "__QinJavaUtilLinkedHashMap".equals(simpleName)
                || "__QinJavaUtilIdentityHashMap".equals(simpleName)
                || "__QinJavaUtilUnmodifiableMap".equals(simpleName);
    }

    private static Object runtimeMapEntryKey(Object entry) {
        if (entry instanceof Map.Entry<?, ?> mapEntry) {
            return mapEntry.getKey();
        }
        if (entry instanceof Map<?, ?> map && hasGeneratedMapEntrySlot(map, "0", "0.0")) {
            return generatedMapEntrySlot(map, "0", "0.0");
        }
        Object key = tryInvokeZeroArgumentMethod(entry, "getKey");
        if (key != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return key;
        }
        Object namedKey = __qin_member_get__(entry, "key");
        if (namedKey != null) {
            return namedKey;
        }
        Object keyGetter = __qin_member_get__(entry, "getKey");
        if (isRuntimeCallableValue(keyGetter)) {
            Object callableKey = callAny(bindRuntimeCallableThis(keyGetter, entry));
            if (callableKey != null) {
                return callableKey;
            }
        }
        return runtimeMapEntrySlot(entry, 0.0d, "0.0", "0");
    }

    private static Object runtimeMapEntryValue(Object entry) {
        if (entry instanceof Map.Entry<?, ?> mapEntry) {
            return mapEntry.getValue();
        }
        if (entry instanceof Map<?, ?> map && hasGeneratedMapEntrySlot(map, "1", "1.0")) {
            return generatedMapEntrySlot(map, "1", "1.0");
        }
        Object value = tryInvokeZeroArgumentMethod(entry, "getValue");
        if (value != INTERPRETED_INSTANCE_COMPATIBILITY_MISS) {
            return value;
        }
        Object namedValue = __qin_member_get__(entry, "value");
        if (namedValue != null) {
            return namedValue;
        }
        Object valueGetter = __qin_member_get__(entry, "getValue");
        if (isRuntimeCallableValue(valueGetter)) {
            Object callableValue = callAny(bindRuntimeCallableThis(valueGetter, entry));
            if (callableValue != null) {
                return callableValue;
            }
        }
        return runtimeMapEntrySlot(entry, 1.0d, "1.0", "1");
    }

    private static Object runtimeMapEntrySlot(Object entry, double numericKey, String generatedKey, String integerKey) {
        if (entry instanceof Map<?, ?> map && hasGeneratedMapEntrySlot(map, integerKey, generatedKey)) {
            return generatedMapEntrySlot(map, integerKey, generatedKey);
        }
        Object numericValue = __qin_member_get__(entry, numericKey);
        if (numericValue != null) {
            return numericValue;
        }
        Object generatedValue = __qin_member_get__(entry, generatedKey);
        if (generatedValue != null) {
            return generatedValue;
        }
        return __qin_member_get__(entry, integerKey);
    }

    private static Object tryInvokeZeroArgumentMethod(Object target, String methodName) {
        if (target == null || target instanceof Class<?>) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        Method method = findCompatibleMethod(target.getClass(), methodName, 0, false);
        if (method == null || Modifier.isStatic(method.getModifiers())) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        }
        try {
            return method.invoke(target);
        } catch (IllegalAccessException | IllegalArgumentException ignored) {
            return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalArgumentException("Failed to invoke zero-arg method: " + methodName, cause);
        }
    }

    private static Object invokeBuiltinNamespace(String builtinName, String methodName, Object[] args) {
        try {
            Class<?> owner = switch (builtinName) {
                case "Math" -> JavaEsmMath.class;
                case "JSON" -> JavaEsmJson.class;
                case "Number" -> JavaEsmNumber.class;
                case "Array" -> JavaEsmArray.class;
                case "Object" -> JavaEsmObject.class;
                case "String" -> JavaEsmString.class;
                case "RegExp" -> JavaEsmRegExp.class;
                case "Date" -> JavaEsmDate.class;
                default -> null;
            };
            if (owner == null) {
                return BUILTIN_MISS;
            }
            Method method = findCompatibleMethod(owner, methodName, args.length, true);
            if (method == null) {
                return BUILTIN_MISS;
            }
            Object[] invokeArgs = method.isVarArgs()
                    ? adaptVarArgs(args, method.getParameterTypes())
                    : coerceArguments(args, method.getParameterTypes());
            return method.invoke(null, invokeArgs);
        } catch (InvocationTargetException error) {
            Throwable cause = error.getCause();
            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error failure) throw failure;
            throw new IllegalArgumentException("Failed to invoke " + builtinName + "." + methodName, cause);
        } catch (IllegalAccessException error) {
            throw new IllegalArgumentException("Cannot access " + builtinName + "." + methodName, error);
        }
    }

    private static Object invokeHostRuntimeNamespace(String builtinName, String methodName, Object[] args) {
        try {
            Method method = switch (builtinName) {
                case "fs", "node:fs" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of(
                                "readFileSync", args.length >= 2
                                        ? new Class<?>[] {Object.class, Object.class}
                                        : new Class<?>[] {Object.class},
                                "existsSync", new Class<?>[] {Object.class},
                                "writeFileSync", new Class<?>[] {Object.class, Object.class},
                                "appendFileSync", new Class<?>[] {Object.class, Object.class},
                                "mkdirSync", args.length >= 2
                                        ? new Class<?>[] {Object.class, Object.class}
                                        : new Class<?>[] {Object.class},
                                "createWriteStream", args.length >= 2
                                        ? new Class<?>[] {Object.class, Object.class}
                                        : new Class<?>[] {Object.class}
                        ));
                case "path", "node:path" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of(
                                "dirname", new Class<?>[] {Object.class},
                                "relative", new Class<?>[] {Object.class, Object.class},
                                "join", new Class<?>[] {Object[].class},
                                "resolve", new Class<?>[] {Object[].class}
                        ));
                case "url", "node:url" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of("fileURLToPath", new Class<?>[] {Object.class}));
                case "util", "node:util" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of(
                                "deprecate", new Class<?>[] {Object.class, Object.class},
                                "formatWithOptions", new Class<?>[] {Object.class, Object[].class},
                                "inspect", new Class<?>[] {Object.class}
                        ));
                case "process", "node:process" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of("cwd", new Class<?>[] {}));
                case "module", "node:module" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of("createRequire", new Class<?>[] {Object.class}));
                case "crypto", "node:crypto" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of("hash", new Class<?>[] {Object.class, Object.class, Object.class}));
                case "tty", "node:tty" -> findHostMethod(NodeHostRuntime.class, methodName, args,
                        Map.of("isatty", new Class<?>[] {Object.class}));
                default -> null;
            };
            if (method == null) {
                return BUILTIN_MISS;
            }
            if (method.isVarArgs()) {
                return method.invoke(null, adaptVarArgs(args, method.getParameterTypes()));
            }
            return method.invoke(null, coerceArguments(args, method.getParameterTypes()));
        } catch (IllegalAccessException | InvocationTargetException error) {
            throw new IllegalArgumentException(
                    "Failed to invoke host runtime namespace method: " + builtinName + "." + methodName,
                    error);
        }
    }

    private static Method findHostMethod(
            Class<?> owner,
            String methodName,
            Object[] args,
            Map<String, Class<?>[]> signatures) {
        Class<?>[] parameterTypes = signatures.get(methodName);
        if (parameterTypes == null) {
            return null;
        }
        try {
            Method method = owner.getDeclaredMethod(methodName, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException error) {
            return null;
        }
    }

    private static Object[] adaptVarArgs(Object[] args, Class<?>[] parameterTypes) {
        return adaptVarArgs(args, parameterTypes, parameterTypes);
    }

    private static Object[] adaptVarArgs(Object[] args, Class<?>[] parameterTypes, Type[] genericParameterTypes) {
        int varArgIndex = parameterTypes.length - 1;
        if (varArgIndex < 0 || !parameterTypes[varArgIndex].isArray()) {
            return coerceArguments(args, parameterTypes, genericParameterTypes);
        }
        Object[] adapted = new Object[parameterTypes.length];
        for (int i = 0; i < varArgIndex; i++) {
            Type genericParameterType = genericParameterTypes == null || i >= genericParameterTypes.length
                    ? parameterTypes[i]
                    : genericParameterTypes[i];
            adapted[i] = coerceArgument(i < args.length ? args[i] : null, parameterTypes[i], genericParameterType);
        }
        Class<?> componentType = parameterTypes[varArgIndex].getComponentType();
        int varArgLength = Math.max(0, args.length - varArgIndex);
        Object packed = Array.newInstance(componentType, varArgLength);
        for (int i = 0; i < varArgLength; i++) {
            Array.set(packed, i, coerceArgument(args[varArgIndex + i], componentType, componentType));
        }
        adapted[varArgIndex] = packed;
        return adapted;
    }

    private static boolean isCompatibleArity(Method method, int argCount) {
        if (!method.isVarArgs()) {
            return argCount <= method.getParameterCount()
                    && missingTrailingParametersCanBeNull(method, argCount);
        }
        int fixedCount = method.getParameterCount() - 1;
        return argCount >= fixedCount
                || missingTrailingParametersCanBeNull(method, argCount);
    }

    private static int methodArityDistance(Method method, int argCount) {
        if (method.isVarArgs()) {
            int fixedCount = method.getParameterCount() - 1;
            return argCount >= fixedCount ? 10_000 + Math.max(0, argCount - fixedCount) : fixedCount - argCount;
        }
        return method.getParameterCount() - argCount;
    }

    private static boolean missingTrailingParametersCanBeNull(Method method, int argCount) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        int lastFixedParameter = method.isVarArgs() ? parameterTypes.length - 1 : parameterTypes.length;
        if (argCount > lastFixedParameter) {
            return method.isVarArgs();
        }
        for (int i = Math.max(0, argCount); i < lastFixedParameter; i++) {
            if (parameterTypes[i].isPrimitive()) {
                return false;
            }
        }
        return true;
    }

    private static boolean areCompatibleArguments(Object[] args, Method method) {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Type[] genericParameterTypes = method.getGenericParameterTypes();
        if (!method.isVarArgs()) {
            if (args.length > parameterTypes.length
                    || !missingTrailingParametersCanBeNull(method, args.length)) {
                return false;
            }
            for (int i = 0; i < args.length; i++) {
                Type genericParameterType = genericParameterTypes == null || i >= genericParameterTypes.length
                        ? parameterTypes[i]
                        : genericParameterTypes[i];
                if (!canCoerceArgument(args[i], parameterTypes[i], genericParameterType)) {
                    return false;
                }
            }
            return true;
        }
        int fixedCount = parameterTypes.length - 1;
        if (args.length < fixedCount && !missingTrailingParametersCanBeNull(method, args.length)) {
            return false;
        }
        for (int i = 0; i < Math.min(args.length, fixedCount); i++) {
            Type genericParameterType = genericParameterTypes == null || i >= genericParameterTypes.length
                    ? parameterTypes[i]
                    : genericParameterTypes[i];
            if (!canCoerceArgument(args[i], parameterTypes[i], genericParameterType)) {
                return false;
            }
        }
        Class<?> componentType = parameterTypes[fixedCount].getComponentType();
        for (int i = fixedCount; i < args.length; i++) {
            if (!canCoerceArgument(args[i], componentType, componentType)) {
                return false;
            }
        }
        return true;
    }

    private static boolean canCoerceArgument(Object value, Class<?> parameterType) {
        return canCoerceArgument(value, parameterType, parameterType);
    }

    private static boolean canCoerceArgument(Object value, Class<?> parameterType, Type genericParameterType) {
        if (value == null) {
            return !parameterType.isPrimitive();
        }
        if (canCoerceTypedFfiArgument(value, parameterType, genericParameterType)) {
            return true;
        }
        if (parameterType.isInstance(value)) {
            return true;
        }
        if (parameterType == String.class) {
            return true;
        }
        if (parameterType.isPrimitive()) {
            return primitiveWrapperType(parameterType).isInstance(value)
                    || (parameterType != boolean.class && parameterType != char.class && value instanceof Number);
        }
        return false;
    }

    private static boolean canCoerceTypedFfiArgument(Object value, Class<?> parameterType, Type genericParameterType) {
        if (isSubhutiMatchTokenType(parameterType) && isSubhutiMatchTokenShapeObject(value)) {
            return true;
        }
        if (parameterType.isArray() && canCoerceRuntimeArrayArgument(value, parameterType)) {
            return true;
        }
        if (isSlimeParserParamsType(parameterType) && canReadStructuralParams(value)) {
            return true;
        }
        if (isJavaFunctionalInterface(parameterType)) {
            return parameterType.isInstance(value) || isRuntimeCallableValue(value);
        }
        if (parameterType.isRecord()) {
            return isJavaRecordObjectShape(value, parameterType);
        }
        if (isSubhutiAlternativeType(parameterType)) {
            return isSubhutiAlternativeShape(value);
        }
        if (List.class.isAssignableFrom(parameterType) && isSubhutiAlternativeType(listElementType(genericParameterType))) {
            if (!(value instanceof List<?> list)) {
                return false;
            }
            for (Object item : list) {
                if (!isSubhutiAlternativeShape(item)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    private static boolean canCoerceRuntimeArrayArgument(Object value, Class<?> arrayType) {
        if (!arrayType.isArray()) {
            return false;
        }
        if (value == null || arrayType.isInstance(value)) {
            return true;
        }
        List<?> values = runtimeArrayArgumentValues(value);
        if (values == null) {
            return false;
        }
        Class<?> componentType = arrayType.getComponentType();
        for (Object item : values) {
            if (!canCoerceArgument(item, componentType, componentType)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isJavaRecordObjectShape(Object value, Class<?> recordType) {
        if (recordType.isInstance(value)) {
            return true;
        }
        if (value != null && value.getClass().isRecord()) {
            return true;
        }
        if (!(value instanceof Map<?, ?> rawMap)) {
            return false;
        }
        Map<String, Object> map = castMap(rawMap);
        JavaRecordInfo recordInfo = javaRecordInfo(recordType);
        for (String key : map.keySet()) {
            boolean matched = false;
            for (JavaRecordComponentInfo component : recordInfo.components()) {
                if (component.keys().contains(key)) {
                    matched = true;
                    break;
                }
            }
            if (!matched
                    && isSlimeParserParamsRecord(recordType)
                    && SLIME_PARSER_PARAM_BOUNDARY_KEYS.contains(key)) {
                matched = true;
            }
            if (!matched) {
                return false;
            }
        }
        if (recordInfo.hasDefaultRecord()) {
            return true;
        }
        for (JavaRecordComponentInfo component : recordInfo.components()) {
            boolean present = false;
            for (String key : component.keys()) {
                if (map.containsKey(key)) {
                    present = true;
                    break;
                }
            }
            if (!present && component.type().isPrimitive()) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSubhutiAlternativeShape(Object value) {
        if (value == null) {
            return false;
        }
        try {
            Class<?> alternativeClass = Class.forName(SUBHUTI_ALTERNATIVE_CLASS_NAME);
            if (alternativeClass.isInstance(value)) {
                return true;
            }
        } catch (ClassNotFoundException ignored) {
            return false;
        }
        if (!(value instanceof Map<?, ?> rawMap)) {
            return false;
        }
        Map<String, Object> map = castMap(rawMap);
        return map.size() == 1
                && map.containsKey("alt")
                && isRuntimeCallableValue(JavaEsmObject.resolveStoredPropertyValue(map.get("alt")));
    }

    private static Class<?> primitiveWrapperType(Class<?> primitiveType) {
        if (primitiveType == boolean.class) {
            return Boolean.class;
        }
        if (primitiveType == byte.class) {
            return Byte.class;
        }
        if (primitiveType == short.class) {
            return Short.class;
        }
        if (primitiveType == int.class) {
            return Integer.class;
        }
        if (primitiveType == long.class) {
            return Long.class;
        }
        if (primitiveType == float.class) {
            return Float.class;
        }
        if (primitiveType == double.class) {
            return Double.class;
        }
        if (primitiveType == char.class) {
            return Character.class;
        }
        return Void.class;
    }

    private static Method methodHandle(Class<?> owner, String name, Class<?>... parameterTypes) {
        try {
            Method method = owner.getDeclaredMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException error) {
            throw new IllegalStateException("Missing runtime method: " + owner.getName() + "." + name, error);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castMap(Map<?, ?> raw) {
        return (Map<String, Object>) raw;
    }

    private static String propertyKey(Object property) {
        if (property instanceof JavaEsmSymbol.JavaSymbol symbol) {
            return "\u0000symbol:" + symbol.id();
        }
        if (property instanceof Number number) {
            double value = number.doubleValue();
            if (Double.isFinite(value) && value == Math.rint(value)) {
                long integer = (long) value;
                return String.valueOf(integer);
            }
        }
        return String.valueOf(property);
    }

    private static boolean isFunctionDefinition(Object value) {
        if (!(value instanceof Map<?, ?> raw)) {
            return false;
        }
        Map<String, Object> definition = castMap(raw);
        return definition.containsKey("__qin_function_model")
                && (definition.get("ast") instanceof Map<?, ?> || definition.get("astRef") != null)
                && definition.get("closure") instanceof Map<?, ?>;
    }

    private interface QinCallable {
        Object call(Object... args);
    }

    public interface JavaFunctionalObject {
        Object apply(Object value);

        Object apply(Object left, Object right);

        Object get();

        void run();

        void accept(Object value);

        void accept(Object left, Object right);

        boolean test(Object value);

        boolean test(Object left, Object right);

        Object compare(Object left, Object right);
    }

    private interface QinRuntimeObject {
        Object get(Object property);

        Object set(Object property, Object value);

        boolean has(Object property);

        default boolean isGeneratedClassInstance(String className) {
            return false;
        }
    }

    private static boolean tryWritePropertySetter(Object target, String name, Object value) {
        if (target instanceof Class<?>) {
            return false;
        }
        String setterName = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (Method method : candidateMethods(target.getClass(), setterName, 1, false)) {
            if (Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 1) {
                continue;
            }
            try {
                method.invoke(target, coerceArgument(value, method.getParameterTypes()[0], method.getGenericParameterTypes()[0]));
                return true;
            } catch (IllegalAccessException | IllegalArgumentException ignored) {
                // Try the next compatible setter.
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                if (cause instanceof Error error) {
                    throw error;
                }
                throw new IllegalArgumentException("Failed to write property via setter: " + setterName, cause);
            }
        }
        return false;
    }

    static boolean isRuntimeHiddenObjectKey(String key) {
        return key != null && key.startsWith(RUNTIME_HIDDEN_KEY_PREFIX);
    }

    static Object runtimePrototypeOf(Object value) {
        value = __qin_value__(value);
        if (value instanceof InterpretedInstance instance) {
            return instance.prototypeChain.isEmpty() ? null : instance.prototypeChain.get(0);
        }
        if (value instanceof Map<?, ?> map) {
            return castMap(map).get(PROTOTYPE_PARENT_KEY);
        }
        return null;
    }

    static void setRuntimePrototypeOf(Map<String, Object> object, Object prototype) {
        if (prototype instanceof Map<?, ?> rawPrototype) {
            object.put(PROTOTYPE_PARENT_KEY, castMap(rawPrototype));
            return;
        }
        object.remove(PROTOTYPE_PARENT_KEY);
    }

    private static Object mapPrototypeChainValue(Map<String, Object> object, String key) {
        if (isRuntimeHiddenObjectKey(key)) {
            return BUILTIN_MISS;
        }
        Object prototype = object.get(PROTOTYPE_PARENT_KEY);
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        while (prototype instanceof Map<?, ?> rawPrototype && !seen.containsKey(prototype)) {
            seen.put(prototype, Boolean.TRUE);
            Map<String, Object> prototypeMap = castMap(rawPrototype);
            if (prototypeMap.containsKey(key) && !isRuntimeHiddenObjectKey(key)) {
                return normalizeRuntimeMemberValue(
                        JavaEsmObject.resolveStoredPropertyValue(prototypeMap.get(key)));
            }
            prototype = prototypeMap.get(PROTOTYPE_PARENT_KEY);
        }
        return BUILTIN_MISS;
    }

    private static boolean mapPrototypeChainHas(Map<String, Object> object, String key) {
        if (isRuntimeHiddenObjectKey(key)) {
            return false;
        }
        Object prototype = object.get(PROTOTYPE_PARENT_KEY);
        IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
        while (prototype instanceof Map<?, ?> rawPrototype && !seen.containsKey(prototype)) {
            seen.put(prototype, Boolean.TRUE);
            Map<String, Object> prototypeMap = castMap(rawPrototype);
            if (prototypeMap.containsKey(key) && !isRuntimeHiddenObjectKey(key)) {
                return true;
            }
            prototype = prototypeMap.get(PROTOTYPE_PARENT_KEY);
        }
        return false;
    }

    private static Object objectPrototypeMember(Object receiver, String name) {
        return switch (name) {
            case "hasOwnProperty" -> new NativeFunction("hasOwnProperty", args ->
                    JavaEsmObject.hasOwn(receiver, args.length == 0 ? null : args[0]));
            case "propertyIsEnumerable" -> new NativeFunction("propertyIsEnumerable", args ->
                    JavaEsmObject.hasOwn(receiver, args.length == 0 ? null : args[0]));
            case "toString" -> new NativeFunction("toString", args -> objectToStringTag(receiver));
            default -> BUILTIN_MISS;
        };
    }

    private static Object objectToStringTag(Object receiver) {
        Object value = __qin_value__(receiver);
        String tag;
        if (value == null) {
            tag = "Null";
        } else if (value instanceof String || value instanceof CharSequence) {
            tag = "String";
        } else if (value instanceof Number) {
            tag = "Number";
        } else if (value instanceof Boolean) {
            tag = "Boolean";
        } else if (value instanceof List<?> || value instanceof JavaEsmArrayObject || value.getClass().isArray()) {
            tag = "Array";
        } else if (value instanceof JavaEsmMapObject) {
            tag = "Map";
        } else if (value instanceof JavaEsmSetObject) {
            tag = "Set";
        } else {
            tag = "Object";
        }
        return "[object " + tag + "]";
    }

    private static final class JavaRuntimeClass implements QinRuntimeObject {
        private final InterpretedFunction classFunction;
        private final JavaRuntimeClass superClass;
        private final String simpleName;
        private final String binaryName;

        private JavaRuntimeClass(InterpretedFunction classFunction, JavaRuntimeClass superClass) {
            this.classFunction = classFunction;
            this.superClass = superClass;
            this.simpleName = classFunction.classDebugName();
            this.binaryName = simpleName;
        }

        @Override
        public Object get(Object property) {
            String key = propertyKey(property);
            return switch (key) {
                case "getName" -> new NativeFunction("Class.getName", args -> binaryName);
                case "getSimpleName" -> new NativeFunction("Class.getSimpleName", args -> simpleName);
                case "getSuperclass" -> new NativeFunction("Class.getSuperclass", args -> superClass);
                case "getMethod", "getDeclaredMethod" -> new NativeFunction("Class." + key, args -> {
                    if (args.length == 0) {
                        throw new IllegalArgumentException("Class.getDeclaredMethod requires a method name");
                    }
                    String methodName = String.valueOf(args[0]);
                    InterpretedFunction method = "getDeclaredMethod".equals(key)
                            ? classFunction.findDeclaredInstanceMethod(methodName)
                            : classFunction.findInstanceMethod(methodName);
                    if (method == null) {
                        throw noSuchMethod(binaryName + "." + methodName);
                    }
                    return new JavaRuntimeMethod(binaryName, methodName, method);
                });
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof JavaRuntimeClass runtimeClass && classFunction == runtimeClass.classFunction;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(classFunction);
        }

        @Override
        public String toString() {
            return "class " + binaryName;
        }
    }

    private static Object optionalCallMethod(Object target, Object methodName, Object... args) {
        target = unwrapExportSlotValue(target);
        if (target == null || !hasCallableMember(target, methodName)) {
            return null;
        }
        return callMethod(target, methodName, args);
    }

    private static boolean hasCallableMember(Object target, Object property) {
        target = unwrapExportSlotValue(target);
        if (target == null) {
            return false;
        }
        String name = propertyKey(property);
        if (target instanceof QinRuntimeObject runtimeObject) {
            return runtimeObject.has(property)
                    || tryCallObjectPrototypeMethod(target, name, new Object[0]) != BUILTIN_MISS;
        }
        if (target instanceof Map<?, ?> map) {
            return JavaEsmObject.resolveStoredPropertyValue(castMap(map).get(name)) != null;
        }
        if (target instanceof CharSequence && JavaEsmString.supports(name)) {
            return true;
        }
        if (target instanceof Number && JavaEsmNumber.supports(name)) {
            return true;
        }
        if (target instanceof List<?> && JavaEsmArray.supports(name)) {
            return true;
        }
        if (target.getClass().isArray() && JavaEsmArray.supports(name)) {
            return true;
        }
        if (target instanceof JavaEsmRegExp regexp && regexp.supports(name)) {
            return true;
        }
        Class<?> ownerClass = target instanceof Class<?> clazz ? clazz : target.getClass();
        return findCompatibleMethod(ownerClass, name, new Object[0], target instanceof Class<?>) != null;
    }

    private static ThrownValue noSuchMethod(String message) {
        return new ThrownValue(new JavaRuntimeThrowable(
                "__QinJavaLangNoSuchMethodException",
                message,
                List.of(
                        "__QinJavaLangNoSuchMethodException",
                        "__QinJavaLangReflectiveOperationException",
                        "__QinJavaLangException",
                        "__QinJavaLangThrowable")));
    }

    private static final class JavaRuntimeThrowable implements QinRuntimeObject {
        private final String name;
        private final String message;
        private final List<String> typeNames;

        private JavaRuntimeThrowable(String name, String message, List<String> typeNames) {
            this.name = name;
            this.message = message;
            this.typeNames = List.copyOf(typeNames);
        }

        private boolean isInstanceOf(String constructorName) {
            return typeNames.contains(constructorName);
        }

        @Override
        public Object get(Object property) {
            return switch (propertyKey(property)) {
                case "name" -> name;
                case "message" -> message;
                case "getMessage" -> new NativeFunction("Throwable.getMessage", args -> message);
                case "getCause" -> new NativeFunction("Throwable.getCause", args -> null);
                case "toString" -> new NativeFunction("Throwable.toString", args -> toString());
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }

        @Override
        public String toString() {
            return message == null || message.isBlank() ? name : name + ": " + message;
        }
    }

    private static final class JavaRuntimeMethod implements QinRuntimeObject {
        private final String ownerName;
        private final String name;
        private final InterpretedFunction method;

        private JavaRuntimeMethod(String ownerName, String name, InterpretedFunction method) {
            this.ownerName = ownerName;
            this.name = name;
            this.method = method;
        }

        @Override
        public Object get(Object property) {
            return switch (propertyKey(property)) {
                case "getName" -> new NativeFunction("Method.getName", args -> name);
                case "setAccessible" -> new NativeFunction("Method.setAccessible", args -> null);
                case "invoke" -> new NativeFunction("Method.invoke", args -> {
                    if (args.length == 0) {
                        throw new IllegalArgumentException("Method.invoke requires a receiver");
                    }
                    Object receiver = unwrapExportSlotValue(args[0]);
                    Object[] invokeArgs = args.length <= 1 ? new Object[0] : Arrays.copyOfRange(args, 1, args.length);
                    return method.bindThis(receiver).call(invokeArgs);
                });
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }

        @Override
        public String toString() {
            return ownerName + "." + name + "()";
        }
    }

    private static final class ObjectPrototype implements QinRuntimeObject {
        private static final ObjectPrototype INSTANCE = new ObjectPrototype();

        @Override
        public Object get(Object property) {
            Object value = objectPrototypeMember(GLOBAL_OBJECT, propertyKey(property));
            return value == BUILTIN_MISS ? null : value;
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return objectPrototypeMember(GLOBAL_OBJECT, propertyKey(property)) != BUILTIN_MISS;
        }
    }

    private static final class NativeFunction implements QinCallable, QinRuntimeObject {
        private final String name;
        private final QinCallable callable;
        private final Map<String, Object> ownProperties = new LinkedHashMap<>();

        private NativeFunction(String name, QinCallable callable) {
            this.name = name;
            this.callable = callable;
        }

        @Override
        public Object call(Object... args) {
            return callable.call(args);
        }

        @Override
        public Object get(Object property) {
            String key = propertyKey(property);
            if (ownProperties.containsKey(key)) {
                return ownProperties.get(key);
            }
            if ("name".equals(key)) {
                return name;
            }
            if ("call".equals(key)) {
                return new NativeFunction(name + ".call", args -> {
                    Object receiver = args.length == 0 ? GLOBAL_OBJECT : args[0];
                    Object[] callArgs = args.length <= 1 ? new Object[0] : Arrays.copyOfRange(args, 1, args.length);
                    if ("hasOwnProperty".equals(name)) {
                        return JavaEsmObject.hasOwn(receiver, callArgs.length == 0 ? null : callArgs[0]);
                    }
                    if ("propertyIsEnumerable".equals(name)) {
                        return JavaEsmObject.hasOwn(receiver, callArgs.length == 0 ? null : callArgs[0]);
                    }
                    return callable.call(callArgs);
                });
            }
            if ("apply".equals(key)) {
                return new NativeFunction(name + ".apply", args -> {
                    List<Object> applyArgs = new ArrayList<>();
                    if (args.length > 1) {
                        addRuntimeSpreadValues(applyArgs, args[1]);
                    }
                    return callable.call(applyArgs.toArray());
                });
            }
            if ("bind".equals(key)) {
                return new NativeFunction(name + ".bind", args -> {
                    Object[] boundArgs = args.length <= 1 ? new Object[0] : Arrays.copyOfRange(args, 1, args.length);
                    return new NativeFunction(name + ".bound", callArgs -> {
                        Object[] combined = Arrays.copyOf(boundArgs, boundArgs.length + callArgs.length);
                        System.arraycopy(callArgs, 0, combined, boundArgs.length, callArgs.length);
                        return callable.call(combined);
                    });
                });
            }
            return null;
        }

        @Override
        public Object set(Object property, Object value) {
            ownProperties.put(propertyKey(property), value);
            return value;
        }

        @Override
        public boolean has(Object property) {
            String key = propertyKey(property);
            return ownProperties.containsKey(key)
                    || "name".equals(key)
                    || "call".equals(key)
                    || "apply".equals(key)
                    || "bind".equals(key);
        }
    }

    private static void addRuntimeSpreadValues(List<Object> target, Object spreadValue) {
        if (spreadValue == null) {
            return;
        }
        if (spreadValue instanceof Collection<?> collection) {
            target.addAll(collection);
            return;
        }
        if (spreadValue instanceof JavaEsmSetObject setObject) {
            target.addAll(setObject.values());
            return;
        }
        if (spreadValue.getClass().isArray()) {
            int length = Array.getLength(spreadValue);
            for (int i = 0; i < length; i++) {
                target.add(Array.get(spreadValue, i));
            }
            return;
        }
        throw new IllegalArgumentException(
                "Spread element expects an array-like value; got=" + summarizeRuntimeValue(spreadValue));
    }

    private static Object[] runtimeSpreadValuesToArray(Object spreadValue) {
        if (spreadValue == null) {
            return new Object[0];
        }
        if (spreadValue instanceof Object[] array) {
            return array;
        }
        if (spreadValue instanceof Collection<?> collection) {
            return collection.toArray();
        }
        if (spreadValue instanceof JavaEsmSetObject setObject) {
            return setObject.values().toArray();
        }
        if (spreadValue.getClass().isArray()) {
            int length = Array.getLength(spreadValue);
            Object[] values = new Object[length];
            for (int i = 0; i < length; i++) {
                values[i] = Array.get(spreadValue, i);
            }
            return values;
        }
        throw new IllegalArgumentException(
                "Spread element expects an array-like value; got=" + summarizeRuntimeValue(spreadValue));
    }

    private static final class ImmediatePromise implements QinRuntimeObject {
        private final Object value;
        private final Object error;
        private final boolean rejected;

        private ImmediatePromise(Object value, Object error, boolean rejected) {
            this.value = value;
            this.error = error;
            this.rejected = rejected;
        }

        private static ImmediatePromise resolved(Object value) {
            return new ImmediatePromise(value, null, false);
        }

        private static ImmediatePromise rejected(Object error) {
            return new ImmediatePromise(null, error, true);
        }

        @Override
        public Object get(Object property) {
            return switch (propertyKey(property)) {
                case "then" -> new NativeFunction("Promise.then", args -> then(args.length == 0 ? null : args[0]));
                case "catch" -> new NativeFunction("Promise.catch", args -> catchError(args.length == 0 ? null : args[0]));
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            throw new IllegalArgumentException("Promise properties are read-only in Qin immediate Promise shim");
        }

        @Override
        public boolean has(Object property) {
            String key = propertyKey(property);
            return "then".equals(key) || "catch".equals(key);
        }

        private ImmediatePromise then(Object onFulfilled) {
            if (rejected || onFulfilled == null) {
                return this;
            }
            try {
                return resolved(callAny(onFulfilled, value));
            } catch (Throwable throwable) {
                return rejected(throwable);
            }
        }

        private ImmediatePromise catchError(Object onRejected) {
            if (!rejected || onRejected == null) {
                return this;
            }
            try {
                return resolved(callAny(onRejected, error));
            } catch (Throwable throwable) {
                return rejected(throwable);
            }
        }
    }

    private static final class JavaEsmUrlSearchParams implements QinRuntimeObject, Iterable<Object> {
        private final List<List<Object>> entries = new ArrayList<>();

        private JavaEsmUrlSearchParams(Object init) {
            if (init == null) {
                return;
            }
            String query = String.valueOf(init);
            if (query.startsWith("?")) {
                query = query.substring(1);
            }
            if (query.isBlank()) {
                return;
            }
            for (String pair : query.split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                int eq = pair.indexOf('=');
                String key = eq >= 0 ? pair.substring(0, eq) : pair;
                String value = eq >= 0 ? pair.substring(eq + 1) : "";
                entries.add(new ArrayList<>(List.of(decodeUrlComponent(key), decodeUrlComponent(value))));
            }
        }

        @Override
        public Iterator<Object> iterator() {
            return new ArrayList<Object>(entries).iterator();
        }

        @Override
        public Object get(Object property) {
            return switch (propertyKey(property)) {
                case "entries" -> new NativeFunction("URLSearchParams.entries", args -> entries());
                case "get" -> new NativeFunction("URLSearchParams.get", args -> getParam(args.length == 0 ? null : args[0]));
                case "has" -> new NativeFunction("URLSearchParams.has", args -> hasParam(args.length == 0 ? null : args[0]));
                case "forEach" -> new NativeFunction("URLSearchParams.forEach", args -> forEach(args.length == 0 ? null : args[0]));
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            String key = propertyKey(property);
            return "entries".equals(key) || "get".equals(key) || "has".equals(key) || "forEach".equals(key);
        }

        private Object entries() {
            return new ArrayList<Object>(entries);
        }

        private Object getParam(Object key) {
            String target = String.valueOf(key);
            for (List<Object> entry : entries) {
                if (entry.size() >= 2 && Objects.equals(String.valueOf(entry.get(0)), target)) {
                    return entry.get(1);
                }
            }
            return null;
        }

        private Object hasParam(Object key) {
            String target = String.valueOf(key);
            for (List<Object> entry : entries) {
                if (!entry.isEmpty() && Objects.equals(String.valueOf(entry.get(0)), target)) {
                    return true;
                }
            }
            return false;
        }

        private Object forEach(Object callback) {
            if (callback == null) {
                return null;
            }
            for (List<Object> entry : entries) {
                Object key = entry.isEmpty() ? null : entry.get(0);
                Object value = entry.size() < 2 ? "" : entry.get(1);
                callAny(callback, value, key, this);
            }
            return null;
        }

        private static String decodeUrlComponent(String value) {
            return java.net.URLDecoder.decode(
                    value.replace("+", "%20"),
                    java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private static final class ProxyObject implements QinRuntimeObject {
        private final Object target;
        private final Object handler;

        private ProxyObject(Object target, Object handler) {
            this.target = target;
            this.handler = handler;
        }

        @Override
        public Object get(Object property) {
            Object trap = __qin_member_get__(handler, "get");
            if (trap != null) {
                return callAny(trap, target, property);
            }
            return __qin_member_get__(target, property);
        }

        @Override
        public Object set(Object property, Object value) {
            Object trap = __qin_member_get__(handler, "set");
            if (trap != null) {
                return callAny(trap, target, property, value);
            }
            return __qin_member_set__(target, property, value);
        }

        @Override
        public boolean has(Object property) {
            Object trap = __qin_member_get__(handler, "has");
            if (trap != null) {
                return truthy(callAny(trap, target, property));
            }
            return jsIn(property, target);
        }
    }

    private static final class JavaUtilRegexMatcherObject implements QinRuntimeObject {
        private final Pattern pattern;
        private String input;
        private int regionStart;
        private int regionEnd;
        private int searchIndex;
        private int appendPosition;
        private Matcher lastMatch;
        private final Map<String, Object> nativeMethods = new HashMap<>();

        private JavaUtilRegexMatcherObject(Pattern pattern, String input) {
            this.pattern = pattern;
            this.input = input == null ? "null" : input;
            this.regionStart = 0;
            this.regionEnd = this.input.length();
            this.searchIndex = 0;
            this.appendPosition = 0;
        }

        @Override
        public Object get(Object property) {
            String name = propertyKey(property);
            return switch (name) {
                case "region",
                        "reset",
                        "lookingAt",
                        "matches",
                        "find",
                        "group",
                        "groupCount",
                        "start",
                        "end",
                        "replaceAll",
                        "appendReplacement",
                        "appendTail" ->
                        nativeMethods.computeIfAbsent(
                                name,
                                key -> new NativeFunction(
                                        "__QinJavaUtilRegexMatcher." + key,
                                        args -> invoke(key, args)));
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            String name = propertyKey(property);
            switch (name) {
                case "__regionStart" -> regionStart = clampIndex(toInt32(value), 0, input.length());
                case "__regionEnd" -> regionEnd = clampIndex(toInt32(value), regionStart, input.length());
                case "__searchIndex" -> searchIndex = clampIndex(toInt32(value), regionStart, regionEnd);
                case "__appendPosition" -> appendPosition = clampIndex(toInt32(value), 0, input.length());
                default -> {
                    // Native matcher state is intentionally closed over by methods above.
                }
            }
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }

        private Object invoke(String name, Object[] args) {
            return switch (name) {
                case "region" -> region(args);
                case "reset" -> reset(args);
                case "lookingAt" -> args.length == 0 ? matchAtRegionStart(false) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                case "matches" -> args.length == 0 ? matchAtRegionStart(true) : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                case "find" -> find(args);
                case "group" -> group(args);
                case "groupCount" -> args.length == 0 ? groupCount() : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                case "start" -> args.length == 0 ? (double) requireLastMatch().start() : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                case "end" -> args.length == 0 ? (double) requireLastMatch().end() : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                case "replaceAll" -> args.length == 1
                        ? pattern.matcher(input).replaceAll(String.valueOf(args[0]))
                        : INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
                case "appendReplacement" -> appendReplacement(args);
                case "appendTail" -> appendTail(args);
                default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            };
        }

        private Object region(Object[] args) {
            if (args.length != 2) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            regionStart = Math.max(0, toInt32(args[0]));
            regionEnd = Math.min(input.length(), Math.max(regionStart, toInt32(args[1])));
            searchIndex = regionStart;
            lastMatch = null;
            return this;
        }

        private Object reset(Object[] args) {
            if (args.length > 1) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            if (args.length == 1) {
                input = String.valueOf(args[0]);
            }
            regionStart = 0;
            regionEnd = input.length();
            searchIndex = 0;
            appendPosition = 0;
            lastMatch = null;
            return this;
        }

        private Object matchAtRegionStart(boolean requireFullRegion) {
            Matcher matcher = pattern.matcher(input);
            matcher.region(regionStart, regionEnd);
            if (!matcher.lookingAt()) {
                lastMatch = null;
                return false;
            }
            lastMatch = matcher;
            return !requireFullRegion || matcher.end() == regionEnd;
        }

        private Object find(Object[] args) {
            if (args.length > 1) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            int from = args.length == 0 ? searchIndex : Math.max(regionStart, toInt32(args[0]));
            int boundedFrom = clampIndex(from, regionStart, regionEnd);
            Matcher matcher = pattern.matcher(input);
            matcher.region(boundedFrom, regionEnd);
            if (!matcher.find()) {
                lastMatch = null;
                searchIndex = regionEnd;
                return false;
            }
            lastMatch = matcher;
            searchIndex = matcher.end() == matcher.start()
                    ? Math.min(matcher.end() + 1, regionEnd)
                    : matcher.end();
            return true;
        }

        private Object group(Object[] args) {
            if (args.length > 1) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            int index = args.length == 0 ? 0 : toInt32(args[0]);
            String value = requireLastMatch().group(index);
            return value == null ? null : value;
        }

        private Object groupCount() {
            return lastMatch == null ? 0.0d : (double) Math.max(0, lastMatch.groupCount());
        }

        private Object appendReplacement(Object[] args) {
            if (args.length != 2) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            Matcher matcher = requireLastMatch();
            String text = input.substring(appendPosition, matcher.start()) + String.valueOf(args[1]);
            callMethod(args[0], "append", text);
            appendPosition = matcher.end();
            return this;
        }

        private Object appendTail(Object[] args) {
            if (args.length != 1) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            callMethod(args[0], "append", input.substring(appendPosition));
            appendPosition = input.length();
            return args[0];
        }

        private Matcher requireLastMatch() {
            if (lastMatch == null) {
                throw new IllegalStateException("No match available");
            }
            return lastMatch;
        }

        private static int clampIndex(int value, int min, int max) {
            return Math.min(Math.max(value, min), max);
        }
    }

    private static final class MatchedTokenInfoObject implements QinRuntimeObject {
        private final MatchTokenObject token;
        private final boolean skip;

        private MatchedTokenInfoObject(MatchTokenObject token, boolean skip) {
            this.token = token;
            this.skip = skip;
        }

        @Override
        public Object get(Object property) {
            return switch (propertyKey(property)) {
                case "__qin_field_token", "token" -> token;
                case "__qin_field_skip", "skip" -> skip;
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }
    }

    private static final class TokenCacheEntryObject implements QinRuntimeObject {
        private final Object token;
        private final int nextCodeIndex;
        private final int nextLine;
        private final int nextColumn;
        private final String lastTokenName;
        private final int tokenEndCodeIndex;

        private TokenCacheEntryObject(
                Object token,
                int nextCodeIndex,
                int nextLine,
                int nextColumn,
                String lastTokenName,
                int tokenEndCodeIndex) {
            this.token = token;
            this.nextCodeIndex = nextCodeIndex;
            this.nextLine = nextLine;
            this.nextColumn = nextColumn;
            this.lastTokenName = lastTokenName;
            this.tokenEndCodeIndex = tokenEndCodeIndex;
        }

        @Override
        public Object get(Object property) {
            String name = propertyKey(property);
            return switch (name) {
                case "__qin_field_token", "token" -> token;
                case "__qin_field_nextCodeIndex", "nextCodeIndex" -> (double) nextCodeIndex;
                case "__qin_field_nextLine", "nextLine" -> (double) nextLine;
                case "__qin_field_nextColumn", "nextColumn" -> (double) nextColumn;
                case "__qin_field_lastTokenName", "lastTokenName" -> lastTokenName;
                case "__qin_field_tokenEndCodeIndex", "tokenEndCodeIndex" -> (double) tokenEndCodeIndex;
                case "getToken" -> new NativeFunction("TokenCacheEntry.getToken", args -> token);
                case "getNextCodeIndex" -> new NativeFunction("TokenCacheEntry.getNextCodeIndex", args -> (double) nextCodeIndex);
                case "getNextLine" -> new NativeFunction("TokenCacheEntry.getNextLine", args -> (double) nextLine);
                case "getNextColumn" -> new NativeFunction("TokenCacheEntry.getNextColumn", args -> (double) nextColumn);
                case "getLastTokenName" -> new NativeFunction("TokenCacheEntry.getLastTokenName", args -> lastTokenName);
                case "getTokenEndCodeIndex" -> new NativeFunction("TokenCacheEntry.getTokenEndCodeIndex", args -> (double) tokenEndCodeIndex);
                default -> null;
            };
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }
    }

    private static final class MatchTokenObject implements QinRuntimeObject {
        private final String name;
        private final String value;
        private final int rowNum;
        private final int columnStartNum;
        private final int columnEndNum;
        private final int index;
        private final boolean hasLineBreakBefore;

        private MatchTokenObject(
                String name,
                String value,
                int rowNum,
                int columnStartNum,
                int columnEndNum,
                int index,
                boolean hasLineBreakBefore) {
            this.name = name;
            this.value = value;
            this.rowNum = rowNum;
            this.columnStartNum = columnStartNum;
            this.columnEndNum = columnEndNum;
            this.index = index;
            this.hasLineBreakBefore = hasLineBreakBefore;
        }

        @Override
        public Object get(Object property) {
            String name = propertyKey(property);
            if (Set.of(
                    "getTokenName",
                    "getTokenValue",
                    "getRowNum",
                    "getColumnStartNum",
                    "getColumnEndNum",
                    "getIndex",
                    "getHasLineBreakBefore",
                    "getLength",
                    "tokenName",
                    "tokenValue",
                    "value",
                    "index",
                    "rowNum",
                    "columnStartNum",
                    "columnEndNum",
                    "hasLineBreakBefore",
                    "isEof",
                    "endOffset",
                    "startPosition",
                    "endPosition",
                    "toString").contains(name)) {
                return new NativeFunction("SubhutiMatchToken." + name, args -> invoke(name, args));
            }
            Object value = switch (name) {
                case "__qin_field_tokenName" -> this.name;
                case "__qin_field_tokenValue" -> this.value;
                case "__qin_field_rowNum" -> (double) rowNum;
                case "__qin_field_columnStartNum" -> (double) columnStartNum;
                case "__qin_field_columnEndNum" -> (double) columnEndNum;
                case "__qin_field_index" -> (double) index;
                case "__qin_field_hasLineBreakBefore" -> hasLineBreakBefore;
                default -> null;
            };
            if (value != null || switch (name) {
                case "__qin_field_tokenName", "__qin_field_tokenValue", "__qin_field_rowNum",
                        "__qin_field_columnStartNum", "__qin_field_columnEndNum", "__qin_field_index",
                        "__qin_field_hasLineBreakBefore" -> true;
                default -> false;
            }) {
                return value;
            }
            return null;
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }

        @Override
        public boolean isGeneratedClassInstance(String className) {
            return "com_subhuti_struct_SubhutiPosition".equals(className)
                    || "com.subhuti.struct.SubhutiPosition".equals(className)
                    || "SubhutiPosition".equals(className);
        }

        private Object invoke(String name, Object[] args) {
            if (args.length != 0) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            return switch (name) {
                case "getTokenName", "tokenName" -> this.name;
                case "getTokenValue", "tokenValue", "value" -> this.value;
                case "getRowNum", "rowNum" -> (double) rowNum;
                case "getColumnStartNum", "columnStartNum" -> (double) columnStartNum;
                case "getColumnEndNum", "columnEndNum" -> (double) columnEndNum;
                case "getIndex", "index" -> (double) index;
                case "getHasLineBreakBefore", "hasLineBreakBefore" -> hasLineBreakBefore;
                case "getLength" -> (double) value.length();
                case "isEof" -> "EOF".equals(this.name);
                case "endOffset" -> (double) (index + value.length());
                case "startPosition" -> new PositionObject(rowNum, columnStartNum, index);
                case "endPosition" -> new PositionObject(rowNum, columnEndNum, index + value.length());
                case "toString" -> this.name + "(\"" + this.value + "\")";
                default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            };
        }
    }

    private static final class PositionObject implements QinRuntimeObject {
        private final int line;
        private final int column;
        private final int index;

        private PositionObject(int line, int column, int index) {
            this.line = line;
            this.column = column;
            this.index = index;
        }

        @Override
        public Object get(Object property) {
            String name = propertyKey(property);
            Object value = switch (name) {
                case "__qin_field_line" -> (double) line;
                case "__qin_field_column" -> (double) column;
                case "__qin_field_index" -> (double) index;
                default -> null;
            };
            if (value != null || switch (name) {
                case "__qin_field_line", "__qin_field_column", "__qin_field_index" -> true;
                default -> false;
            }) {
                return value;
            }
            if (Set.of("getLine", "getColumn", "getIndex", "line", "column", "index", "toString").contains(name)) {
                return new NativeFunction("SubhutiPosition." + name, args -> invoke(name, args));
            }
            return null;
        }

        @Override
        public Object set(Object property, Object value) {
            return value;
        }

        @Override
        public boolean has(Object property) {
            return get(property) != null;
        }

        @Override
        public boolean isGeneratedClassInstance(String className) {
            return "com_subhuti_struct_SubhutiPosition".equals(className)
                    || "com.subhuti.struct.SubhutiPosition".equals(className)
                    || "SubhutiPosition".equals(className);
        }

        private Object invoke(String name, Object[] args) {
            if (args.length != 0) {
                return INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            }
            return switch (name) {
                case "getLine", "line" -> (double) line;
                case "getColumn", "column" -> (double) column;
                case "getIndex", "index" -> (double) index;
                case "toString" -> line + ":" + column;
                default -> INTERPRETED_INSTANCE_COMPATIBILITY_MISS;
            };
        }
    }

    private static final class InterpretedInstance implements QinRuntimeObject {
        private final Map<String, Object> fields = new LinkedHashMap<>();
        private final Map<String, InterpretedFunction> methods;
        private final Map<String, AccessorProperty> accessors;
        private final Map<String, InterpretedFunction> superMethods;
        private final Map<String, AccessorProperty> superAccessors;
        private final Map<String, Object> prototypeProperties;
        private final List<Object> prototypeChain;
        private final Set<String> ownMethodNames;
        private final Set<String> ownAccessorNames;
        private Object javaSuperInstance;
        private Object constructorFunction;

        private InterpretedInstance(Map<String, InterpretedFunction> methods, Map<String, AccessorProperty> accessors) {
            this(methods, accessors, Map.of(), Map.of(), Map.of(), List.of());
        }

        private InterpretedInstance(
                Map<String, InterpretedFunction> methods,
                Map<String, AccessorProperty> accessors,
                Map<String, InterpretedFunction> superMethods,
                Map<String, AccessorProperty> superAccessors) {
            this(methods, accessors, superMethods, superAccessors, Map.of(), List.of());
        }

        private InterpretedInstance(
                Map<String, InterpretedFunction> methods,
                Map<String, AccessorProperty> accessors,
                Map<String, InterpretedFunction> superMethods,
                Map<String, AccessorProperty> superAccessors,
                Map<String, Object> prototypeProperties,
                List<Object> prototypeChain) {
            this(
                    methods,
                    accessors,
                    superMethods,
                    superAccessors,
                    prototypeProperties,
                    prototypeChain,
                    methods.keySet(),
                    accessors.keySet());
        }

        private InterpretedInstance(
                Map<String, InterpretedFunction> methods,
                Map<String, AccessorProperty> accessors,
                Map<String, InterpretedFunction> superMethods,
                Map<String, AccessorProperty> superAccessors,
                Map<String, Object> prototypeProperties,
                List<Object> prototypeChain,
                Collection<String> ownMethodNames,
                Collection<String> ownAccessorNames) {
            this.methods = methods;
            this.accessors = accessors;
            this.superMethods = superMethods;
            this.superAccessors = superAccessors;
            this.prototypeProperties = prototypeProperties;
            this.prototypeChain = List.copyOf(prototypeChain);
            this.ownMethodNames = Set.copyOf(ownMethodNames);
            this.ownAccessorNames = Set.copyOf(ownAccessorNames);
        }

        @Override
        public Object get(Object property) {
            String name = propertyKey(property);
            List<Object> javaListItems = interpretedJavaListItems();
            if (javaListItems != null) {
                if ("length".equals(name)) {
                    return (double) javaListItems.size();
                }
                int index = arrayIndexOrMinusOne(name);
                if (index >= 0 && index < javaListItems.size()) {
                    return javaListItems.get(index);
                }
            }
            if (fields.containsKey(name)) {
                return JavaEsmObject.resolveStoredPropertyValue(fields.get(name), this);
            }
            String javaFieldName = javaFieldAliasName(name);
            if (fields.containsKey(javaFieldName)) {
                return JavaEsmObject.resolveStoredPropertyValue(fields.get(javaFieldName), this);
            }
            AccessorProperty accessor = accessors.get(name);
            if (accessor != null && accessor.getter != null) {
                return accessor.getter.bindThis(this).call();
            }
            AccessorProperty superAccessor = superAccessors.get(name);
            if (superAccessor != null && superAccessor.getter != null) {
                return superAccessor.getter.bindThis(this).call();
            }
            if ("__qin_structural_object__".equals(name) && isStructuralParamsInterpretedInstance(this)) {
                return true;
            }
            if ("constructor".equals(name) && isStructuralParamsInterpretedInstance(this)) {
                return null;
            }
            if ("constructor".equals(name) && constructorFunction != null) {
                return constructorFunction;
            }
            if ("getClass".equals(name) && constructorFunction instanceof InterpretedFunction classFunction) {
                return new NativeFunction("Object.getClass", args -> classFunction.javaRuntimeClass());
            }
            if ("_markParseFail".equals(name) && methods.containsKey("setParseFail")) {
                return methods.get("setParseFail").bindThis(this);
            }
            Object generatedCaffeineMethod = generatedCaffeineCacheNativeMethod(this, name);
            if (generatedCaffeineMethod != null) {
                return generatedCaffeineMethod;
            }
            Object generatedJavaHashSetMethod = generatedJavaHashSetNativeMethod(this, name);
            if (generatedJavaHashSetMethod != null) {
                return generatedJavaHashSetMethod;
            }
            Object generatedJavaTreeSetMethod = generatedJavaTreeSetNativeMethod(this, name);
            if (generatedJavaTreeSetMethod != null) {
                return generatedJavaTreeSetMethod;
            }
            Object generatedJavaHashMapMethod = generatedJavaHashMapNativeMethod(this, name);
            if (generatedJavaHashMapMethod != null) {
                return generatedJavaHashMapMethod;
            }
            Object generatedJavaArrayDequeMethod = generatedJavaArrayDequeNativeMethod(this, name);
            if (generatedJavaArrayDequeMethod != null) {
                return generatedJavaArrayDequeMethod;
            }
            Object generatedSubhutiCstMethod = generatedSubhutiCstNativeMethod(this, name);
            if (generatedSubhutiCstMethod != null) {
                return generatedSubhutiCstMethod;
            }
            Object generatedSubhutiCreateTokenMethod = generatedSubhutiCreateTokenNativeMethod(this, name);
            if (generatedSubhutiCreateTokenMethod != null) {
                return generatedSubhutiCreateTokenMethod;
            }
            Object generatedSubhutiMatchTokenMethod = generatedSubhutiMatchTokenNativeMethod(this, name);
            if (generatedSubhutiMatchTokenMethod != null) {
                return generatedSubhutiMatchTokenMethod;
            }
            Object generatedTokenCacheEntryMethod = generatedTokenCacheEntryNativeMethod(this, name);
            if (generatedTokenCacheEntryMethod != null) {
                return generatedTokenCacheEntryMethod;
            }
            Object generatedRegexPatternMethod = generatedJavaUtilRegexPatternNativeMethod(this, name);
            if (generatedRegexPatternMethod != null) {
                return generatedRegexPatternMethod;
            }
            Object generatedSubhutiLexerMethod = generatedSubhutiLexerNativeMethod(this, name);
            if (generatedSubhutiLexerMethod != null) {
                return generatedSubhutiLexerMethod;
            }
            Object generatedJavaListMethod = generatedJavaListNativeMethod(this, name);
            if (generatedJavaListMethod != null) {
                return generatedJavaListMethod;
            }
            InterpretedFunction method = methods.get(name);
            if (method != null) {
                return method.bindThis(this);
            }
            Object prototypeValue = prototypeProperties.get(name);
            if (prototypeValue instanceof InterpretedFunction prototypeFunction) {
                return prototypeFunction.bindThis(this);
            }
            if (isFunctionDefinition(prototypeValue)) {
                return interpretedFunction(castMap((Map<?, ?>) prototypeValue)).bindThis(this);
            }
            if (prototypeValue != null || prototypeProperties.containsKey(name)) {
                return prototypeValue;
            }
            Object prototypeChainValue = getPrototypeChainValue(name);
            if (prototypeChainValue != null || hasPrototypeChainProperty(name)) {
                return bindPrototypeValue(prototypeChainValue);
            }
            if (javaSuperInstance != null) {
                return __qin_member_get__(javaSuperInstance, name);
            }
            return null;
        }

        @Override
        public Object set(Object property, Object value) {
            String name = propertyKey(property);
            List<Object> javaListItems = interpretedJavaListItems();
            if (javaListItems != null) {
                int index = arrayIndexOrMinusOne(name);
                if (index >= 0) {
                    while (javaListItems.size() <= index) {
                        javaListItems.add(null);
                    }
                    javaListItems.set(index, value);
                    return value;
                }
            }
            String storageName = fields.containsKey(name) ? name : javaFieldAliasName(name);
            if (fields.containsKey(name) && JavaEsmObject.writeStoredPropertyValue(fields.get(name), this, value)) {
                return value;
            }
            if (!fields.containsKey(name)
                    && fields.containsKey(storageName)
                    && JavaEsmObject.writeStoredPropertyValue(fields.get(storageName), this, value)) {
                return value;
            }
            if (!fields.containsKey(name) && !fields.containsKey(storageName)) {
                AccessorProperty accessor = accessors.get(name);
                if (accessor != null && accessor.setter != null) {
                    accessor.setter.bindThis(this).call(value);
                    return value;
                }
            }
            fields.put(fields.containsKey(storageName) ? storageName : name, value);
            return value;
        }

        @Override
        public boolean has(Object property) {
            String name = propertyKey(property);
            List<Object> javaListItems = interpretedJavaListItems();
            if (javaListItems != null) {
                if ("length".equals(name)) {
                    return true;
                }
                int index = toIndex(name);
                if (index >= 0 && index < javaListItems.size()) {
                    return true;
                }
            }
            return fields.containsKey(name)
                    || fields.containsKey(javaFieldAliasName(name))
                    || accessors.containsKey(name)
                    || superAccessors.containsKey(name)
                    || methods.containsKey(name)
                    || superMethods.containsKey(name)
                    || prototypeProperties.containsKey(name)
                    || hasPrototypeChainProperty(name)
                    || (javaSuperInstance != null && __qin_member_get__(javaSuperInstance, name) != null);
        }

        private Object javaSuperInstance() {
            return javaSuperInstance;
        }

        private void setJavaSuperInstance(Object javaSuperInstance) {
            this.javaSuperInstance = javaSuperInstance;
        }

        @SuppressWarnings("unchecked")
        private List<Object> interpretedJavaListItems() {
            Object items = fields.get("__items");
            if (items == null && fields.containsKey("__items")) {
                ArrayList<Object> initialized = new ArrayList<>();
                fields.put("__items", initialized);
                return initialized;
            }
            if (items instanceof List<?> list) {
                return (List<Object>) list;
            }
            Object source = fields.get("__source");
            if (source instanceof List<?> list) {
                return (List<Object>) list;
            }
            if (source instanceof InterpretedInstance interpretedInstance) {
                return interpretedInstance.interpretedJavaListItems();
            }
            return null;
        }

        private Object getPrototypeChainValue(String name) {
            for (Object prototype : prototypeChain) {
                if (prototype instanceof Map<?, ?> rawPrototype) {
                    Map<String, Object> map = castMap(rawPrototype);
                    if (map.containsKey(name)) {
                        return map.get(name);
                    }
                }
            }
            return null;
        }

        private boolean hasPrototypeChainProperty(String name) {
            for (Object prototype : prototypeChain) {
                if (prototype instanceof Map<?, ?> rawPrototype
                        && castMap(rawPrototype).containsKey(name)) {
                    return true;
                }
            }
            return false;
        }

        private Object bindPrototypeValue(Object value) {
            if (value instanceof InterpretedFunction prototypeFunction) {
                return prototypeFunction.bindThis(this);
            }
            if (isFunctionDefinition(value)) {
                return interpretedFunction(castMap((Map<?, ?>) value)).bindThis(this);
            }
            return value;
        }

        private boolean hasCallableMember(String name) {
            Object method = getMethod(name);
            if (method != null) {
                return true;
            }
            Object value = get(name);
            return isRuntimeCallableValue(value);
        }

        private Object getOwnField(String name) {
            if (fields.containsKey(name)) {
                return JavaEsmObject.resolveStoredPropertyValue(fields.get(name), this);
            }
            String javaFieldName = javaFieldAliasName(name);
            if (fields.containsKey(javaFieldName)) {
                return JavaEsmObject.resolveStoredPropertyValue(fields.get(javaFieldName), this);
            }
            return null;
        }

        private void putOwnField(String name, Object value) {
            fields.put(name, value);
        }

        private boolean hasOwnField(String name) {
            return fields.containsKey(name) || fields.containsKey(javaFieldAliasName(name));
        }

        private boolean hasOwnProperty(String name) {
            return hasOwnField(name)
                    || ownAccessorNames.contains(name)
                    || ownMethodNames.contains(name)
                    || prototypeProperties.containsKey(name);
        }

        private String javaFieldAliasName(String name) {
            return "__qin_field_" + name;
        }

        private Set<String> methodNames() {
            LinkedHashSet<String> names = new LinkedHashSet<>(methods.keySet());
            names.addAll(superMethods.keySet());
            return names;
        }

        private Object getMethod(String name) {
            Object generatedCaffeineMethod = generatedCaffeineCacheNativeMethod(this, name);
            if (generatedCaffeineMethod != null) {
                return generatedCaffeineMethod;
            }
            Object generatedJavaHashSetMethod = generatedJavaHashSetNativeMethod(this, name);
            if (generatedJavaHashSetMethod != null) {
                return generatedJavaHashSetMethod;
            }
            Object generatedJavaTreeSetMethod = generatedJavaTreeSetNativeMethod(this, name);
            if (generatedJavaTreeSetMethod != null) {
                return generatedJavaTreeSetMethod;
            }
            Object generatedJavaHashMapMethod = generatedJavaHashMapNativeMethod(this, name);
            if (generatedJavaHashMapMethod != null) {
                return generatedJavaHashMapMethod;
            }
            Object generatedJavaArrayDequeMethod = generatedJavaArrayDequeNativeMethod(this, name);
            if (generatedJavaArrayDequeMethod != null) {
                return generatedJavaArrayDequeMethod;
            }
            Object generatedSubhutiCstMethod = generatedSubhutiCstNativeMethod(this, name);
            if (generatedSubhutiCstMethod != null) {
                return generatedSubhutiCstMethod;
            }
            Object generatedJavaListMethod = generatedJavaListNativeMethod(this, name);
            if (generatedJavaListMethod != null) {
                return generatedJavaListMethod;
            }
            InterpretedFunction method = methods.get(name);
            if (method != null) {
                return method.bindThis(this);
            }
            InterpretedFunction superMethod = superMethods.get(name);
            if (superMethod != null) {
                return superMethod.bindThis(this);
            }
            Object prototypeValue = prototypeProperties.get(name);
            if (prototypeValue instanceof InterpretedFunction prototypeFunction) {
                return prototypeFunction.bindThis(this);
            }
            if (isFunctionDefinition(prototypeValue)) {
                return interpretedFunction(castMap((Map<?, ?>) prototypeValue)).bindThis(this);
            }
            Object prototypeChainValue = getPrototypeChainValue(name);
            Object boundPrototypeChainValue = bindPrototypeValue(prototypeChainValue);
            if (boundPrototypeChainValue instanceof InterpretedFunction interpretedFunction) {
                return interpretedFunction;
            }
            return null;
        }

        private Set<String> fieldNames() {
            return fields.keySet();
        }

        private Map<String, Object> fieldSnapshot() {
            return new LinkedHashMap<>(fields);
        }

        private Map<String, Object> ownEnumerableProperties() {
            return new LinkedHashMap<>(fields);
        }

        private boolean hasPrototypeObject(Object prototype) {
            if (prototype == null) {
                return false;
            }
            for (Object candidate : prototypeChain) {
                if (candidate == prototype) {
                    return true;
                }
            }
            return false;
        }

        private Set<String> ownEnumerablePropertyNames() {
            return new LinkedHashSet<>(fields.keySet());
        }

        private Set<String> accessorNames() {
            LinkedHashSet<String> names = new LinkedHashSet<>(accessors.keySet());
            names.addAll(superAccessors.keySet());
            return names;
        }

        private void setConstructorFunction(Object constructorFunction) {
            this.constructorFunction = constructorFunction;
        }
    }

    private static final class AccessorProperty {
        private InterpretedFunction getter;
        private InterpretedFunction setter;
    }

    private record ArrayLiteralSegment(boolean spread, Object value) {
    }

    private record ReturnSignal(Object value) {
    }

    private record BreakSignal() {
    }

    private record ContinueSignal() {
    }

    private static final class ExportSlot {
        private Object value;
    }

    /** Preserves the original Qin value through a JVM exception table. */
    public static Throwable __qin_throwable__(Object value) {
        return value instanceof Throwable throwable ? throwable : new ThrownValue(value);
    }

    public static Object __qin_caught_value__(Throwable throwable) {
        return throwable instanceof ThrownValue thrown ? thrown.value() : throwable;
    }

    public static String __qin_error_property__(Object value, String name) {
        if (value instanceof Throwable throwable) {
            return "message".equals(name) ? throwable.getMessage() : throwable.getClass().getSimpleName();
        }
        Object field = __qin_member_get__(value, name);
        return field == null ? null : String.valueOf(field);
    }

    private static final class ThrownValue extends RuntimeException {
        private final Object value;

        private ThrownValue(Object value) {
            super(summarizeRuntimeValue(value), null, false, false);
            this.value = value;
        }

        private Object value() {
            return value;
        }
    }

    private static final class InterpretedFunction implements QinCallable, QinRuntimeObject {
        private static final Object OPTIONAL_SHORT_CIRCUIT = new Object();
        private static final String LOCAL_BINDINGS_KEY = "__qin_runtime_local_bindings__";
        private static final String PARENT_CLOSURE_KEY = "__qin_runtime_parent_closure__";
        private static final int MAX_LEXICAL_ENV_CHAIN_DEPTH =
                Integer.getInteger("qin.runtime.maxLexicalEnvChainDepth", 4096);
        private final Map<String, Object> definition;
        private final ClassLoader moduleLoader;
        private Map<String, Object> ast;
        private final Map<String, Object> closure;
        private final Object thisValue;
        private final Map<String, Object> ownProperties;
        private boolean initialized;
        private boolean initializing;
        private boolean prototypeMembersInstalled;
        private boolean prototypeMembersInstalling;
        private InterpretedFunction cachedSuperClassFunction;
        private boolean superClassFunctionResolved;
        private Map<String, InterpretedFunction> cachedInstanceMethods;
        private Map<String, InterpretedFunction> cachedInheritedInstanceMethods;
        private Map<String, AccessorProperty> cachedInstanceAccessors;
        private Map<String, AccessorProperty> cachedInheritedInstanceAccessors;
        private List<String> cachedHoistedVarBindings;

        private InterpretedFunction(Map<String, Object> definition, Map<String, Object> ownProperties,
                                    ClassLoader moduleLoader) {
            this.definition = definition;
            this.moduleLoader = moduleLoader;
            if (definition.get("ast") instanceof Map<?, ?>) {
                this.ast = resolveFunctionAst(definition);
            }
            Object rawClosure = definition.get("closure");
            this.closure = rawClosure instanceof Map<?, ?> closureMap
                    ? castMap(closureMap)
                    : new LinkedHashMap<>();
            this.thisValue = definition.getOrDefault("thisValue", GLOBAL_OBJECT);
            this.ownProperties = ownProperties;
        }

        private Map<String, Object> ast() {
            if (ast == null) {
                ast = resolveFunctionAst(definition);
            }
            return ast;
        }

        private void ensureInitialized() {
            if (initialized || initializing) {
                return;
            }
            initializing = true;
            try {
                ast();
                bindSelfName();
                installClassStaticMembers();
                applyLegacyClassDecorators();
                initialized = true;
            } finally {
                initializing = false;
            }
        }

        private void ensureClassPrototypeMembersInstalled() {
            ensureInitialized();
            if (prototypeMembersInstalled || prototypeMembersInstalling) {
                return;
            }
            prototypeMembersInstalling = true;
            try {
                String type = String.valueOf(ast().get("type"));
                if ("ClassDeclaration".equals(type) || "ClassExpression".equals(type)) {
                    installClassPrototypeMembers();
                }
                prototypeMembersInstalled = true;
            } finally {
                prototypeMembersInstalling = false;
            }
        }

        private Map<String, Object> resolveFunctionAst(Map<String, Object> definition) {
            Object ast = definition.get("ast");
            if (ast instanceof Map<?, ?> rawAst) {
                return castMap(rawAst);
            }
            Object astRef = definition.get("astRef");
            if (astRef != null) {
                return QinFunctionModelRegistry.resolve(moduleLoader, astRef);
            }
            throw new IllegalArgumentException("Function definition is missing ast/astRef");
        }

        private void bindSelfName() {
            String type = String.valueOf(ast().get("type"));
            if ("FunctionExpression".equals(type) || "ClassExpression".equals(type)) {
                return;
            }
            Object idNode = ast().get("id");
            if (!(idNode instanceof Map<?, ?> rawId)) {
                return;
            }
            String name = extractPropertyName(rawId);
            if (name != null && !name.isBlank() && !"null".equals(name)) {
                closure.put(name, this);
            }
        }

        @Override
        public Object call(Object... args) {
            ensureInitialized();
            enterInterpretedCall(functionDebugName());
            Map<String, Object> env = new LinkedHashMap<>();
            try {
                installLocalBindings(env);
                installClosureBindings(env);
                bindParameters(env, args);
                env.put("this", thisValue);
                pushInterpretedThis(thisValue);
                bindExpressionSelfName(env);
                Object result = evalFunctionBody(ast(), env);
                if (result instanceof ReturnSignal signal) return signal.value();
                return "ArrowFunctionExpression".equals(ast().get("type"))
                        && Boolean.TRUE.equals(ast().get("expression")) ? result : null;
            } finally {
                popInterpretedThis();
                exitInterpretedCall();
            }
        }

        private Object callConstructor(Object... args) {
            ensureInitialized();
            enterInterpretedCall(functionDebugName() + ".constructor");
            Map<String, Object> env = new LinkedHashMap<>();
            try {
                installLocalBindings(env);
                installClosureBindings(env);
                bindParameters(env, args);
                env.put("this", thisValue);
                bindConstructorParameterProperties(args);
                pushInterpretedThis(thisValue);
                bindExpressionSelfName(env);
                return evalFunctionBody(ast(), env);
            } finally {
                popInterpretedThis();
                exitInterpretedCall();
            }
        }

        private static void pushInterpretedThis(Object value) {
            INTERPRETED_THIS_STACK.get().add(value);
        }

        private static void popInterpretedThis() {
            List<Object> stack = INTERPRETED_THIS_STACK.get();
            if (!stack.isEmpty()) {
                stack.remove(stack.size() - 1);
            }
        }

        private static void enterInterpretedCall(String label) {
            List<String> stack = INTERPRETED_CALL_STACK.get();
            stack.add(label == null || label.isBlank() ? "<anonymous>" : label);
            long callLimit = interpretedCallCountLimit;
            if (callLimit > 0L) {
                long callCount = INTERPRETED_CALL_COUNT.get() + 1L;
                INTERPRETED_CALL_COUNT.set(callCount);
                if (callCount > callLimit) {
                    int from = Math.max(0, stack.size() - 48);
                    throw new IllegalStateException(
                            "Interpreted JS call count exceeded "
                                    + callLimit
                                    + "; count="
                                    + callCount
                                    + "; recentCalls="
                                    + stack.subList(from, stack.size()));
                }
            }
            if (stack.size() > MAX_INTERPRETED_CALL_DEPTH) {
                int from = Math.max(0, stack.size() - 48);
                throw new IllegalStateException(
                        "Interpreted JS call depth exceeded "
                                + MAX_INTERPRETED_CALL_DEPTH
                                + "; recentCalls=" + stack.subList(from, stack.size()));
            }
        }

        private static void exitInterpretedCall() {
            List<String> stack = INTERPRETED_CALL_STACK.get();
            if (!stack.isEmpty()) {
                stack.remove(stack.size() - 1);
            }
            if (stack.isEmpty()) {
                if (interpretedCallCountLimit <= 0L) {
                    INTERPRETED_CALL_COUNT.remove();
                }
            }
        }

        @Override
        public Object get(Object property) {
            ensureInitialized();
            String name = propertyKey(property);
            if (ownProperties.containsKey(name)) {
                Object value = ownProperties.get(name);
                if (value instanceof AccessorProperty accessor && accessor.getter != null) {
                    return accessor.getter.bindThis(this).call();
                }
                return value;
            }
            if ("name".equals(name)) {
                Object explicitName = definition.get("functionName");
                if (explicitName != null) {
                    return explicitName;
                }
                return isClassFunction() ? classDebugName() : functionDebugName();
            }
            if ("length".equals(name)) {
                return (double) asList(ast.get("params")).size();
            }
            if ("bind".equals(name)) {
                return new NativeFunction(functionDebugName() + ".bind", args -> {
                    Object boundThis = args.length == 0 ? GLOBAL_OBJECT : args[0];
                    Object[] boundArgs = args.length <= 1 ? new Object[0] : Arrays.copyOfRange(args, 1, args.length);
                    InterpretedFunction rebound = bindThis(boundThis);
                    return new NativeFunction(functionDebugName() + ".bound", callArgs -> {
                        Object[] combined = Arrays.copyOf(boundArgs, boundArgs.length + callArgs.length);
                        System.arraycopy(callArgs, 0, combined, boundArgs.length, callArgs.length);
                        return rebound.call(combined);
                    });
                });
            }
            if ("call".equals(name)) {
                return new NativeFunction(functionDebugName() + ".call", args -> {
                    Object boundThis = args.length == 0 ? GLOBAL_OBJECT : args[0];
                    Object[] callArgs = args.length <= 1 ? new Object[0] : Arrays.copyOfRange(args, 1, args.length);
                    return bindThis(boundThis).call(callArgs);
                });
            }
            if ("apply".equals(name)) {
                return new NativeFunction(functionDebugName() + ".apply", args -> {
                    Object boundThis = args.length == 0 ? GLOBAL_OBJECT : args[0];
                    Object arrayLikeArgs = args.length <= 1 ? List.of() : args[1];
                    List<Object> applyArgs = new ArrayList<>();
                    addSpreadValues(applyArgs, arrayLikeArgs);
                    return bindThis(boundThis).call(applyArgs.toArray());
                });
            }
            if ("prototype".equals(name) && isPrototypeBearingFunction()) {
                Map<String, Object> prototype = prototypeObject();
                if (isClassFunction()) {
                    ensureClassPrototypeMembersInstalled();
                }
                return prototype;
            }
            return null;
        }

        @Override
        public Object set(Object property, Object value) {
            ensureInitialized();
            String name = propertyKey(property);
            Object existing = ownProperties.get(name);
            if (existing instanceof AccessorProperty accessor && accessor.setter != null) {
                accessor.setter.bindThis(this).call(value);
                return value;
            }
            ownProperties.put(name, value);
            return value;
        }

        @Override
        public boolean has(Object property) {
            ensureInitialized();
            String name = propertyKey(property);
            return ownProperties.containsKey(name)
                    || "name".equals(name)
                    || "length".equals(name)
                    || ("prototype".equals(name) && isPrototypeBearingFunction());
        }

        private InterpretedFunction bindThis(Object value) {
            ensureInitialized();
            if (Boolean.TRUE.equals(definition.get("__qin_arrow_lexical_this"))
                    && !Boolean.TRUE.equals(definition.get("__qin_class_member_function"))) {
                return this;
            }
            LinkedHashMap<String, Object> rebound = new LinkedHashMap<>(definition);
            rebound.put("thisValue", value);
            if (ast != null) {
                rebound.put("ast", ast);
            }
            return new InterpretedFunction(rebound, ownProperties, moduleLoader);
        }

        private InterpretedFunction asClassMemberFunction() {
            ensureInitialized();
            if (Boolean.TRUE.equals(definition.get("__qin_class_member_function"))) {
                return this;
            }
            LinkedHashMap<String, Object> marked = new LinkedHashMap<>(definition);
            marked.put("__qin_class_member_function", true);
            if (ast != null) {
                marked.put("ast", ast);
            }
            return new InterpretedFunction(marked, ownProperties, moduleLoader);
        }

        private InterpretedFunction asClassMemberFunctionWithOwnerFrom(InterpretedFunction ownerSource) {
            InterpretedFunction classMemberFunction = asClassMemberFunction();
            if (ownerSource == null) {
                return classMemberFunction;
            }
            LinkedHashMap<String, Object> marked = new LinkedHashMap<>(classMemberFunction.definition);
            copyIfMissing(marked, ownerSource.definition, "ownerSuperClass");
            copyIfMissing(marked, ownerSource.definition, "ownerSuperClassFunction");
            copyIfMissing(marked, ownerSource.definition, "ownerSuperClassValue");
            if (classMemberFunction.ast != null) {
                marked.put("ast", classMemberFunction.ast);
            }
            return new InterpretedFunction(marked, classMemberFunction.ownProperties, moduleLoader);
        }

        private void copyIfMissing(Map<String, Object> target, Map<String, Object> source, String key) {
            if (!target.containsKey(key) && source.containsKey(key)) {
                target.put(key, source.get(key));
            }
        }

        private Object recoverClassMemberFunctionalReceiver() {
            if (!Boolean.TRUE.equals(definition.get("__qin_class_member_function"))) {
                return null;
            }
            if (unwrapExportSlotValue(thisValue) instanceof InterpretedInstance) {
                return null;
            }
            List<Object> thisStack = INTERPRETED_THIS_STACK.get();
            for (int i = thisStack.size() - 1; i >= 0; i--) {
                Object candidate = unwrapExportSlotValue(thisStack.get(i));
                if (candidate instanceof InterpretedInstance) {
                    return candidate;
                }
            }
            return null;
        }

        private boolean isPrototypeBearingFunction() {
            Object type = ast().get("type");
            return !"ArrowFunctionExpression".equals(type) && !"MethodDefinition".equals(type);
        }

        private boolean isClassFunction() {
            Object type = ast().get("type");
            return "ClassDeclaration".equals(type) || "ClassExpression".equals(type);
        }

        private boolean isStaticClassMember(Map<String, Object> member) {
            return Boolean.TRUE.equals(member.get("static")) || Boolean.TRUE.equals(member.get("isStatic"));
        }

        private void applyLegacyClassDecorators() {
            if (!isClassFunction()) {
                return;
            }
            List<?> decorators = asList(ast().get("decorators"));
            if (decorators.isEmpty()) {
                return;
            }
            List<?> reversed = new ArrayList<>(decorators);
            Collections.reverse(reversed);
            for (Object decoratorNode : reversed) {
                Object decorator = evalDecoratorExpression(decoratorNode);
                Object result = callAny(decorator, this);
                if (result instanceof InterpretedFunction replacement) {
                    ownProperties.putAll(replacement.ownProperties);
                }
            }
        }

        private void installClassStaticMembers() {
            String type = String.valueOf(ast().get("type"));
            if (!"ClassDeclaration".equals(type) && !"ClassExpression".equals(type)) {
                return;
            }
            Map<String, Object> body = castMap(asMap(ast().get("body")));
            for (Object memberNode : asList(body.get("body"))) {
                Map<String, Object> member = castMap(asMap(memberNode));
                if (!isStaticClassMember(member)) {
                    continue;
                }
                String name = classMemberKey(member);
                if (name == null) {
                    continue;
                }
                if (ownProperties.containsKey(propertyKey(name))) {
                    Object existing = ownProperties.get(propertyKey(name));
                    if (!(existing instanceof AccessorProperty)) {
                        continue;
                    }
                }
                if ("MethodDefinition".equals(member.get("type"))) {
                    Object valueNode = member.get("value");
                    if (!(valueNode instanceof Map<?, ?> rawValue)) {
                        continue;
                    }
                    InterpretedFunction memberFunction = createMemberFunction(name, castMap(rawValue));
                    Object decoratedFunction = applyLegacyMethodDecorators(member, name, memberFunction, this);
                    InterpretedFunction loweredFunction =
                            toInterpretedFunction(decoratedFunction, memberFunction).asClassMemberFunction();
                    String kind = String.valueOf(member.get("kind"));
                    if ("get".equals(kind) || "set".equals(kind)) {
                        installAccessor(ownProperties, name, loweredFunction, kind);
                    } else {
                        set(name, loweredFunction);
                    }
                    continue;
                }
                if (isClassField(member)) {
                    set(name, evalClassFieldInitializer(member, this));
                }
            }
        }

        private void installClassPrototypeMembers() {
            String type = String.valueOf(ast().get("type"));
            if (!"ClassDeclaration".equals(type) && !"ClassExpression".equals(type)) {
                return;
            }
            Map<String, Object> prototype = prototypeObject();
            InterpretedFunction parent = resolveSuperClassFunction();
            if (parent != null) {
                Object parentPrototype = parent.get("prototype");
                if (parentPrototype instanceof Map<?, ?> rawParentPrototype) {
                    prototype.put(PROTOTYPE_PARENT_KEY, castMap(rawParentPrototype));
                }
            }
            Map<String, Object> body = castMap(asMap(ast().get("body")));
            for (Object memberNode : asList(body.get("body"))) {
                Map<String, Object> member = castMap(asMap(memberNode));
                if (!"MethodDefinition".equals(member.get("type"))
                        || isStaticClassMember(member)
                        || isAccessorMember(member)) {
                    continue;
                }
                String name = classMemberKey(member);
                Object valueNode = member.get("value");
                if (name == null || !(valueNode instanceof Map<?, ?> rawValue)) {
                    continue;
                }
                prototype.put(propertyKey(name), createMemberFunction(name, castMap(rawValue)));
            }
        }

        private Object construct(Object... args) {
            ensureInitialized();
            String type = String.valueOf(ast().get("type"));
            if (!"ClassDeclaration".equals(type) && !"ClassExpression".equals(type)) {
                return constructFunction(args);
            }
            List<String> stack = CONSTRUCT_STACK.get();
            String label = classDebugName();
            stack.add(label);
            try {
                if (stack.size() > 64) {
                    throw new IllegalStateException("Recursive interpreted class construction: " + stack);
                }
                InterpretedFunction parent = resolveSuperClassFunction();
                List<Object> prototypeChain = prototypeChain();
                Map<String, InterpretedFunction> declaredMethods = collectInstanceMethods();
                Map<String, AccessorProperty> declaredAccessors = collectInstanceAccessors();
                InterpretedInstance instance = new InterpretedInstance(
                        collectInheritedInstanceMethods(),
                        collectInheritedInstanceAccessors(),
                        parent == null ? Map.of() : parent.collectInheritedInstanceMethods(),
                        parent == null ? Map.of() : parent.collectInheritedInstanceAccessors(),
                        functionPrototypeProperties(),
                        prototypeChain,
                        declaredMethods.keySet(),
                        declaredAccessors.keySet());
                instance.setConstructorFunction(this);
                if (parent != null) {
                    parent.installInheritedInstanceFields(instance);
                }
                installInstanceFields(instance);
                InterpretedFunction constructor = instance.methods.get("constructor");
                if (constructor != null) {
                    Object constructed = constructor.bindThis(instance).callConstructor(args);
                    if (constructed instanceof ReturnSignal signal) {
                        Object returned = signal.value();
                        if (returned instanceof Map<?, ?> || returned instanceof QinRuntimeObject) {
                            return returned;
                        }
                    }
                }
                installConstructorAssignedInstanceFields(instance, args);
                return instance;
            } finally {
                stack.remove(stack.size() - 1);
                if (stack.isEmpty()) {
                    CONSTRUCT_STACK.remove();
                }
            }
        }

        private Object constructFunction(Object... args) {
            ensureInitialized();
            if ("ArrowFunctionExpression".equals(ast().get("type"))) {
                throw new IllegalArgumentException("Arrow function is not constructible");
            }
            List<String> stack = CONSTRUCT_STACK.get();
            String label = functionDebugName();
            stack.add(label);
            try {
                if (stack.size() > 64) {
                    throw new IllegalStateException("Recursive interpreted function construction: " + stack);
                }
                InterpretedInstance instance = new InterpretedInstance(
                        Map.of(),
                        Map.of(),
                        Map.of(),
                        Map.of(),
                        functionPrototypeProperties(),
                        prototypeChain());
                instance.setConstructorFunction(this);
                Object constructed = bindThis(instance).callConstructor(args);
                if (constructed instanceof ReturnSignal signal) {
                    Object returned = signal.value();
                    if (returned instanceof Map<?, ?> || returned instanceof QinRuntimeObject) {
                        return returned;
                    }
                }
                return instance;
            } finally {
                stack.remove(stack.size() - 1);
                if (stack.isEmpty()) {
                    CONSTRUCT_STACK.remove();
                }
            }
        }

        private Map<String, Object> functionPrototypeProperties() {
            Object prototype = get("prototype");
            if (prototype instanceof Map<?, ?> rawPrototype) {
                return castMap(rawPrototype);
            }
            return Map.of();
        }

        private List<Object> prototypeChain() {
            List<Object> chain = new ArrayList<>();
            Object prototype = get("prototype");
            if (prototype != null) {
                chain.add(prototype);
            }
            InterpretedFunction parent = resolveSuperClassFunction();
            if (parent != null) {
                chain.addAll(parent.prototypeChain());
            }
            return chain;
        }

        private void installInheritedInstanceFields(InterpretedInstance instance) {
            InterpretedFunction parent = resolveSuperClassFunction();
            if (parent != null) {
                parent.installInheritedInstanceFields(instance);
            }
            installInstanceFields(instance);
        }

        private String functionDebugName() {
            Object explicitName = definition.get("functionName");
            if (explicitName != null) {
                Object ownerClassName = definition.get("ownerClassName");
                if (ownerClassName != null) {
                    return ownerClassName + "." + explicitName;
                }
                return String.valueOf(explicitName);
            }
            Object idNode = ast().get("id");
            String name = idNode instanceof Map<?, ?> rawId
                    ? extractPropertyName(rawId)
                    : null;
            if (name == null || name.isBlank() || "null".equals(name)) {
                Object debug = definition.get("debugNode");
                return debug == null ? String.valueOf(ast().get("type")) : String.valueOf(debug);
            }
            return name;
        }

        private String classDebugName() {
            Object idNode = ast().get("id");
            String name = idNode instanceof Map<?, ?> rawId
                    ? extractPropertyName(rawId)
                    : null;
            if (name == null || name.isBlank() || "null".equals(name)) {
                Object debug = definition.get("debugNode");
                return debug == null ? String.valueOf(ast().get("type")) : String.valueOf(debug);
            }
            return name;
        }

        private JavaRuntimeClass javaRuntimeClass() {
            InterpretedFunction parent = resolveSuperClassFunction();
            return new JavaRuntimeClass(this, parent == null ? null : parent.javaRuntimeClass());
        }

        private InterpretedFunction findInstanceMethod(String name) {
            return reflectedInstanceMethod(collectInheritedInstanceMethods(), name);
        }

        private InterpretedFunction findDeclaredInstanceMethod(String name) {
            return reflectedInstanceMethod(collectInstanceMethods(), name);
        }

        private InterpretedFunction reflectedInstanceMethod(Map<String, InterpretedFunction> methods, String name) {
            String key = propertyKey(name);
            InterpretedFunction method = methods.get(key);
            if (method != null) {
                return method;
            }
            if ("_markParseFail".equals(key)) {
                return methods.get("setParseFail");
            }
            return null;
        }

        private Map<String, InterpretedFunction> collectInstanceMethods() {
            if (cachedInstanceMethods != null) {
                return cachedInstanceMethods;
            }
            LinkedHashMap<String, InterpretedFunction> methods = new LinkedHashMap<>();
            Map<String, Object> body = castMap(asMap(ast.get("body")));
            for (Object memberNode : asList(body.get("body"))) {
                Map<String, Object> member = castMap(asMap(memberNode));
                if (!"MethodDefinition".equals(member.get("type"))
                        || isStaticClassMember(member)
                        || isAccessorMember(member)) {
                    continue;
                }
                String name = methodDefinitionName(member);
                Object valueNode = member.get("value");
                if (!(valueNode instanceof Map<?, ?> rawValue)) {
                    continue;
                }
                InterpretedFunction memberFunction = createMemberFunction(name, castMap(rawValue));
                Object decoratedFunction = applyLegacyMethodDecorators(member, name, memberFunction, null);
                InterpretedFunction loweredFunction =
                        toInterpretedFunction(decoratedFunction, memberFunction).asClassMemberFunction();
                if (!"constructor".equals(name) && asList(member.get("decorators")).isEmpty()) {
                    InterpretedFunction prototypeFunction = toInterpretedFunction(
                            prototypeObjectForDecorator().get(propertyKey(name)),
                            null);
                    if (prototypeFunction != null) {
                        loweredFunction = prototypeFunction.asClassMemberFunctionWithOwnerFrom(memberFunction);
                    }
                }
                methods.put(name, loweredFunction);
            }
            cachedInstanceMethods = Map.copyOf(methods);
            return cachedInstanceMethods;
        }

        private Map<String, InterpretedFunction> collectInheritedInstanceMethods() {
            if (cachedInheritedInstanceMethods != null) {
                return cachedInheritedInstanceMethods;
            }
            LinkedHashMap<String, InterpretedFunction> methods = new LinkedHashMap<>();
            InterpretedFunction parent = resolveSuperClassFunction();
            if (parent != null) {
                methods.putAll(parent.collectInheritedInstanceMethods());
            }
            methods.putAll(collectInstanceMethods());
            cachedInheritedInstanceMethods = Map.copyOf(methods);
            return cachedInheritedInstanceMethods;
        }

        private Map<String, AccessorProperty> collectInstanceAccessors() {
            if (cachedInstanceAccessors != null) {
                return cachedInstanceAccessors;
            }
            LinkedHashMap<String, AccessorProperty> accessors = new LinkedHashMap<>();
            Map<String, Object> body = castMap(asMap(ast.get("body")));
            for (Object memberNode : asList(body.get("body"))) {
                Map<String, Object> member = castMap(asMap(memberNode));
                if (!"MethodDefinition".equals(member.get("type"))
                        || isStaticClassMember(member)
                        || !isAccessorMember(member)) {
                    continue;
                }
                String name = methodDefinitionName(member);
                Object valueNode = member.get("value");
                if (name == null || !(valueNode instanceof Map<?, ?> rawValue)) {
                    continue;
                }
                InterpretedFunction memberFunction = createMemberFunction(name, castMap(rawValue));
                Object decoratedFunction = applyLegacyMethodDecorators(member, name, memberFunction, null);
                installAccessor(
                        accessors,
                        name,
                        toInterpretedFunction(decoratedFunction, memberFunction).asClassMemberFunction(),
                        String.valueOf(member.get("kind")));
            }
            cachedInstanceAccessors = Map.copyOf(accessors);
            return cachedInstanceAccessors;
        }

        private Map<String, AccessorProperty> collectInheritedInstanceAccessors() {
            if (cachedInheritedInstanceAccessors != null) {
                return cachedInheritedInstanceAccessors;
            }
            LinkedHashMap<String, AccessorProperty> accessors = new LinkedHashMap<>();
            InterpretedFunction parent = resolveSuperClassFunction();
            if (parent != null) {
                accessors.putAll(parent.collectInheritedInstanceAccessors());
            }
            accessors.putAll(collectInstanceAccessors());
            cachedInheritedInstanceAccessors = Map.copyOf(accessors);
            return cachedInheritedInstanceAccessors;
        }

        private InterpretedFunction resolveSuperClassFunction() {
            if (superClassFunctionResolved) {
                return cachedSuperClassFunction;
            }
            Object capturedSuperClassValue = definition.get("ownerSuperClassFunction");
            if (capturedSuperClassValue == null) {
                capturedSuperClassValue = definition.get("ownerSuperClassValue");
            }
            Object superClassNode = ast.get("superClass");
            if (!(superClassNode instanceof Map<?, ?>)) {
                superClassNode = definition.get("ownerSuperClass");
            }
            if (!(superClassNode instanceof Map<?, ?> rawSuperClass)) {
                capturedSuperClassValue = unwrapExportSlotValue(capturedSuperClassValue);
                if (isFunctionDefinition(capturedSuperClassValue)) {
                    cachedSuperClassFunction = interpretedFunction(castMap((Map<?, ?>) capturedSuperClassValue));
                    superClassFunctionResolved = true;
                    return cachedSuperClassFunction;
                }
                if (capturedSuperClassValue instanceof InterpretedFunction interpretedFunction) {
                    cachedSuperClassFunction = interpretedFunction;
                    superClassFunctionResolved = true;
                    return cachedSuperClassFunction;
                }
                superClassFunctionResolved = true;
                return null;
            }
            String superName = extractPropertyName(rawSuperClass);
            if (superName == null || superName.isBlank() || "null".equals(superName)) {
                superClassFunctionResolved = true;
                return null;
            }
            Object value = capturedSuperClassValue;
            if (value == null) {
                value = resolveIdentifier(superName, resolveClosure());
            }
            if (value == null) {
                value = __qin_global__(superName);
            }
            value = unwrapExportSlotValue(value);
            if (isFunctionDefinition(value)) {
                cachedSuperClassFunction = interpretedFunction(castMap((Map<?, ?>) value));
                superClassFunctionResolved = true;
                return cachedSuperClassFunction;
            }
            cachedSuperClassFunction = value instanceof InterpretedFunction interpretedFunction ? interpretedFunction : null;
            Object ownerClassName = definition.get("ownerClassName");
            if (cachedSuperClassFunction != null
                    && ownerClassName != null
                    && String.valueOf(ownerClassName).equals(cachedSuperClassFunction.classDebugName())) {
                cachedSuperClassFunction = cachedSuperClassFunction.resolveSuperClassFunction();
            }
            superClassFunctionResolved = true;
            return cachedSuperClassFunction;
        }

        private String classMemberKey(Map<String, Object> member) {
            if (Boolean.TRUE.equals(member.get("computed"))) {
                return propertyKey(evalNode(member.get("key"), closure));
            }
            return extractPropertyName(member.get("key"));
        }

        private String methodDefinitionName(Map<String, Object> member) {
            if ("constructor".equals(String.valueOf(member.get("kind")))) {
                return "constructor";
            }
            return classMemberKey(member);
        }

        private InterpretedFunction createMemberFunction(Map<String, Object> valueAst) {
            return createMemberFunction(null, valueAst);
        }

        private InterpretedFunction createMemberFunction(String name, Map<String, Object> valueAst) {
            LinkedHashMap<String, Object> methodDefinition = new LinkedHashMap<>();
            methodDefinition.put("__qin_function_model", definition.get("__qin_function_model"));
            methodDefinition.put("ast", valueAst);
            methodDefinition.put("__qin_class_member_function", true);
            if (name != null && !name.isBlank()) {
                methodDefinition.put("functionName", name);
            }
            String ownerClassName = classDebugName();
            if (ownerClassName != null && !ownerClassName.isBlank() && !"null".equals(ownerClassName)) {
                methodDefinition.put("ownerClassName", ownerClassName);
            }
            Map<String, Object> resolvedClosure = new LinkedHashMap<>();
            Map<String, Object> parentClosure = resolveClosure();
            if (parentClosure != null && !parentClosure.isEmpty()) {
                resolvedClosure.put(PARENT_CLOSURE_KEY, parentClosure);
            }
            bindClassSelfName(resolvedClosure);
            methodDefinition.put("closure", resolvedClosure);
            Object superClassNode = ast.get("superClass");
            methodDefinition.put("ownerSuperClass", superClassNode);
            methodDefinition.put("ownerSuperClassFunction", resolveSuperClassFunction());
            if (superClassNode != null) {
                methodDefinition.put("ownerSuperClassValue",
                        resolveIdentifier(extractPropertyName(superClassNode), resolvedClosure));
            }
            return interpretedFunction(methodDefinition, moduleLoader);
        }

        private Object applyLegacyMethodDecorators(
                Map<String, Object> member,
                String name,
                InterpretedFunction memberFunction,
                Object target) {
            List<?> decorators = asList(member.get("decorators"));
            if (decorators.isEmpty()) {
                return memberFunction;
            }
            LinkedHashMap<String, Object> descriptor = new LinkedHashMap<>();
            descriptor.put("value", memberFunction);
            descriptor.put("writable", true);
            descriptor.put("enumerable", false);
            descriptor.put("configurable", true);
            Object decoratorTarget = target == null ? prototypeObjectForDecorator() : target;
            List<?> reversed = new ArrayList<>(decorators);
            Collections.reverse(reversed);
            for (Object decoratorNode : reversed) {
                Object decorator = evalDecoratorExpression(decoratorNode);
                Object result = callAny(decorator, decoratorTarget, name, descriptor);
                if (result instanceof Map<?, ?> rawDescriptor) {
                    descriptor = new LinkedHashMap<>(castMap(rawDescriptor));
                }
            }
            Object decoratedValue = descriptor.get("value");
            return decoratedValue == null ? memberFunction : decoratedValue;
        }

        private Object evalDecoratorExpression(Object decoratorNode) {
            Object expressionNode = decoratorNode;
            if (decoratorNode instanceof Map<?, ?> rawDecorator) {
                Map<String, Object> decorator = castMap(rawDecorator);
                if ("Decorator".equals(String.valueOf(decorator.get("type"))) && decorator.containsKey("expression")) {
                    expressionNode = decorator.get("expression");
                }
            }
            return evalNode(expressionNode, resolveClosure());
        }

        private Map<String, Object> prototypeObjectForDecorator() {
            return prototypeObject();
        }

        private Map<String, Object> prototypeObject() {
            Object prototype = ownProperties.get("prototype");
            if (prototype instanceof Map<?, ?> rawPrototype) {
                return castMap(rawPrototype);
            }
            LinkedHashMap<String, Object> created = new LinkedHashMap<>();
            ownProperties.put("prototype", created);
            return created;
        }

        private InterpretedFunction toInterpretedFunction(Object value, InterpretedFunction fallback) {
            if (value instanceof InterpretedFunction interpretedFunction) {
                return interpretedFunction;
            }
            if (isFunctionDefinition(value)) {
                return interpretedFunction(castMap((Map<?, ?>) value));
            }
            return fallback;
        }

        private void installAccessor(Map<String, ?> rawTarget, String name, InterpretedFunction function, String kind) {
            @SuppressWarnings("unchecked")
            Map<String, Object> target = (Map<String, Object>) rawTarget;
            AccessorProperty accessor = target.get(propertyKey(name)) instanceof AccessorProperty existing
                    ? existing
                    : new AccessorProperty();
            if ("get".equals(kind)) {
                accessor.getter = function;
            } else if ("set".equals(kind)) {
                accessor.setter = function;
            }
            target.put(propertyKey(name), accessor);
        }

        private void installInstanceFields(InterpretedInstance instance) {
            Map<String, Object> body = castMap(asMap(ast.get("body")));
            for (Object memberNode : asList(body.get("body"))) {
                Map<String, Object> member = castMap(asMap(memberNode));
                if (!isClassField(member) || isStaticClassMember(member)) {
                    continue;
                }
                String name = extractPropertyName(member.get("key"));
                if (name != null) {
                    instance.set(name, evalClassFieldInitializer(member, instance));
                }
            }
        }

        private boolean isClassField(Map<String, Object> member) {
            String type = String.valueOf(member.get("type"));
            return "PropertyDefinition".equals(type) || "FieldDefinition".equals(type);
        }

        private boolean isAccessorMember(Map<String, Object> member) {
            Object kind = member.get("kind");
            return "get".equals(kind) || "set".equals(kind);
        }

        private Object evalClassFieldInitializer(Map<String, Object> member, Object receiver) {
            Object valueNode = member.get("value");
            if (!(valueNode instanceof Map<?, ?>)) {
                return null;
            }
            Map<String, Object> env = new LinkedHashMap<>();
            installLocalBindings(env);
            installClosureBindings(env);
            env.put("this", receiver);
            bindClassSelfName(env);
            return evalNode(valueNode, env);
        }

        private void bindClassSelfName(Map<String, Object> env) {
            String className = classDebugName();
            if (className != null && !className.isBlank() && !"null".equals(className)) {
                env.put(className, this);
            }
        }

        private void bindParameters(Map<String, Object> env, Object[] args) {
            env.put("arguments", argumentsObject(args));
            List<?> params = asList(ast.get("params"));
            for (int i = 0; i < params.size(); i++) {
                Object paramNode = unwrapFunctionParam(params.get(i));
                if (!(paramNode instanceof Map<?, ?> map)) {
                    continue;
                }
                if ("RestElement".equals(String.valueOf(map.get("type")))) {
                    List<Object> rest = new ArrayList<>(Arrays.asList(args).subList(Math.min(i, args.length), args.length));
                    bindPattern(paramNode, rest, env);
                    continue;
                }
                bindPattern(paramNode, i < args.length ? args[i] : null, env);
            }
        }

        private Object unwrapFunctionParam(Object paramNode) {
            if (paramNode instanceof Map<?, ?> map && map.containsKey("param")) {
                return map.get("param");
            }
            if (paramNode instanceof Map<?, ?> map && "TSParameterProperty".equals(String.valueOf(map.get("type")))) {
                return map.get("parameter");
            }
            return paramNode;
        }

        private void bindConstructorParameterProperties(Object[] args) {
            if (!(unwrapExportSlotValue(thisValue) instanceof InterpretedInstance instance)) {
                return;
            }
            List<?> params = asList(ast.get("params"));
            for (int i = 0; i < params.size(); i++) {
                Object paramNode = params.get(i);
                if (!(paramNode instanceof Map<?, ?> map)
                        || !"TSParameterProperty".equals(String.valueOf(map.get("type")))) {
                    continue;
                }
                String fieldName = constructorParameterPropertyName(map.get("parameter"));
                if (fieldName != null) {
                    instance.set(fieldName, i < args.length ? args[i] : null);
                }
            }
        }

        private void installConstructorAssignedInstanceFields(InterpretedInstance instance, Object[] args) {
            InterpretedFunction constructor = instance.methods.get("constructor");
            if (constructor == null) {
                return;
            }
            Map<String, Object> constructorAst = constructor.ast();
            Object bodyNode = constructorAst.get("body");
            if (!(bodyNode instanceof Map<?, ?> rawBody)) {
                return;
            }
            Map<String, Object> body = castMap(rawBody);
            Map<String, Object> env = new LinkedHashMap<>();
            installLocalBindings(env);
            installClosureBindings(env);
            bindParametersInto(env, constructorAst, args);
            env.put("this", instance);
            bindClassSelfName(env);
            for (Object statementNode : asList(body.get("body"))) {
                if (!(statementNode instanceof Map<?, ?> rawStatement)) {
                    continue;
                }
                Map<String, Object> statement = castMap(rawStatement);
                if (!"ExpressionStatement".equals(String.valueOf(statement.get("type")))) {
                    continue;
                }
                Object expressionNode = statement.get("expression");
                if (!(expressionNode instanceof Map<?, ?> rawExpression)) {
                    continue;
                }
                Map<String, Object> expression = castMap(rawExpression);
                if (!"AssignmentExpression".equals(String.valueOf(expression.get("type")))
                        || !"=".equals(String.valueOf(expression.get("operator")))) {
                    continue;
                }
                String fieldName = thisMemberFieldName(expression.get("left"));
                if (fieldName == null) {
                    continue;
                }
                Object current = instance.get(fieldName);
                if (current != null) {
                    continue;
                }
                instance.set(fieldName, evalNode(expression.get("right"), env));
            }
        }

        private void bindParametersInto(Map<String, Object> env, Map<String, Object> functionAst, Object[] args) {
            env.put("arguments", argumentsObject(args));
            List<?> params = asList(functionAst.get("params"));
            for (int i = 0; i < params.size(); i++) {
                Object paramNode = unwrapFunctionParam(params.get(i));
                if (!(paramNode instanceof Map<?, ?> map)) {
                    continue;
                }
                if ("RestElement".equals(String.valueOf(map.get("type")))) {
                    List<Object> rest = new ArrayList<>(Arrays.asList(args).subList(Math.min(i, args.length), args.length));
                    bindPattern(paramNode, rest, env);
                    continue;
                }
                bindPattern(paramNode, i < args.length ? args[i] : null, env);
            }
        }

        private String thisMemberFieldName(Object node) {
            if (!(node instanceof Map<?, ?> rawMember)) {
                return null;
            }
            Map<String, Object> member = castMap(rawMember);
            if (!isMemberExpressionType(member.get("type")) || Boolean.TRUE.equals(member.get("computed"))) {
                return null;
            }
            Object object = member.get("object");
            if (!(object instanceof Map<?, ?> rawObject)
                    || !"ThisExpression".equals(String.valueOf(castMap(rawObject).get("type")))) {
                return null;
            }
            return extractPropertyName(member.get("property"));
        }

        private String constructorParameterPropertyName(Object parameterNode) {
            Object unwrapped = unwrapFunctionParam(parameterNode);
            if (!(unwrapped instanceof Map<?, ?> map)) {
                return null;
            }
            String type = String.valueOf(map.get("type"));
            if ("Identifier".equals(type)) {
                return String.valueOf(map.get("name"));
            }
            if ("AssignmentPattern".equals(type)) {
                return constructorParameterPropertyName(map.get("left"));
            }
            return null;
        }

        private Object argumentsObject(Object[] args) {
            LinkedHashMap<String, Object> values = new LinkedHashMap<>();
            values.put("length", (double) args.length);
            for (int i = 0; i < args.length; i++) {
                values.put(String.valueOf(i), args[i]);
            }
            return values;
        }

        private void installLocalBindings(Map<String, Object> env) {
            env.put(LOCAL_BINDINGS_KEY, new LinkedHashSet<String>());
        }

        private void installClosureBindings(Map<String, Object> env) {
            if (!closure.isEmpty()) {
                env.put(PARENT_CLOSURE_KEY, closure);
            }
        }

        @SuppressWarnings("unchecked")
        private Set<String> localBindings(Map<String, Object> env) {
            Object raw = env.get(LOCAL_BINDINGS_KEY);
            if (raw instanceof Set<?> set) {
                return (Set<String>) set;
            }
            LinkedHashSet<String> created = new LinkedHashSet<>();
            env.put(LOCAL_BINDINGS_KEY, created);
            return created;
        }

        private void markLocalBinding(Map<String, Object> env, String name) {
            if (name != null && !name.isBlank()) {
                localBindings(env).add(name);
            }
        }

        private Map<String, Object> resolveClosure() {
            return closure;
        }

        private Object evalFunctionBody(Map<String, Object> functionAst, Map<String, Object> env) {
            String type = String.valueOf(functionAst.get("type"));
            if ("ArrowFunctionExpression".equals(type) && Boolean.TRUE.equals(functionAst.get("expression"))) {
                return evalNode(functionAst.get("body"), env);
            }
            applyHoistedVarDeclarations(functionAst.get("body"), env);
            Object body = functionAst.get("body");
            if (body instanceof Map<?, ?> rawBody && "BlockStatement".equals(String.valueOf(rawBody.get("type")))) {
                return evalBlock(asList(rawBody.get("body")), env);
            }
            return evalNode(body, env);
        }

        private Object evalNode(Object node, Map<String, Object> env) {
            if (node == null) {
                return null;
            }
            if (node instanceof String || node instanceof Number || node instanceof Boolean) {
                return node;
            }
            if (node instanceof List<?> list) {
                List<Object> result = new ArrayList<>(list.size());
                for (Object item : list) {
                    result.add(evalNode(item, env));
                }
                return result;
            }
            if (!(node instanceof Map<?, ?> rawMap)) {
                return node;
            }
            Map<String, Object> astNode = castMap(rawMap);
            String type = String.valueOf(astNode.get("type"));
            return switch (type) {
                case "Literal" -> literalValue(astNode);
                case "Identifier" -> resolveIdentifier(String.valueOf(astNode.get("name")), env);
                case "ChainExpression" -> evalNode(astNode.get("expression"), env);
                case "ParenthesizedExpression" -> evalNode(astNode.get("expression"), env);
                case "TSAsExpression", "TSTypeAssertion", "TSNonNullExpression" ->
                        evalNode(astNode.get("expression"), env);
                case "TemplateLiteral" -> evalTemplateLiteral(astNode, env);
                case "TaggedTemplateExpression" -> evalTaggedTemplate(astNode, env);
                case "SequenceExpression" -> evalSequence(astNode, env);
                case "ExpressionStatement" -> evalNode(astNode.get("expression"), env);
                case "ReturnStatement" -> new ReturnSignal(evalNode(astNode.get("argument"), env));
                case "ThrowStatement" -> throwThrownValue(astNode, env);
                case "BlockStatement" -> evalBlock(asList(astNode.get("body")), createChildLexicalEnv(env));
                case "IfStatement" -> evalIf(astNode, env);
                case "SwitchStatement" -> evalSwitch(astNode, env);
                case "ForStatement" -> evalFor(astNode, env);
                case "ForOfStatement" -> evalForOf(astNode, env);
                case "ForInStatement" -> evalForIn(astNode, env);
                case "WhileStatement" -> evalWhile(astNode, env);
                case "DoWhileStatement" -> evalDoWhile(astNode, env);
                case "BreakStatement" -> new BreakSignal();
                case "ContinueStatement" -> new ContinueSignal();
                case "TryStatement" -> evalTry(astNode, env);
                case "VariableDeclaration" -> evalVariableDeclaration(astNode, env);
                case "CallExpression", "OptionalCallExpression" -> optionalResult(evalCall(astNode, env));
                case "NewExpression" -> evalNew(astNode, env);
                case "MemberExpression", "OptionalMemberExpression" -> optionalResult(evalMember(astNode, env));
                case "ObjectExpression" -> evalObject(astNode, env);
                case "ArrayExpression" -> evalArray(astNode, env);
                case "BinaryExpression", "LogicalExpression", "AssignmentExpression" -> evalBinaryLike(astNode, env, type);
                case "UnaryExpression" -> evalUnary(astNode, env);
                case "UpdateExpression" -> evalUpdate(astNode, env);
                case "ConditionalExpression" -> evalConditional(astNode, env);
                case "FunctionDeclaration" -> evalFunctionDeclaration(astNode, env);
                case "ClassDeclaration" -> evalClassDeclaration(astNode, env);
                case "FunctionExpression", "ArrowFunctionExpression", "ClassExpression" -> createRuntimeFunction(astNode, env);
                case "EmptyStatement", "DebuggerStatement" -> null;
                case "ThisExpression" -> resolveThis(env);
                default -> throw new IllegalArgumentException("Unsupported runtime AST node: " + type);
            };
        }

        private Object evalFunctionDeclaration(Map<String, Object> astNode, Map<String, Object> env) {
            InterpretedFunction function = createRuntimeFunction(astNode, env);
            Object idNode = astNode.get("id");
            if (idNode instanceof Map<?, ?> rawId) {
                String name = extractPropertyName(rawId);
                if (name != null && !name.isBlank() && !"null".equals(name)) {
                    markLocalBinding(env, name);
                    env.put(name, function);
                }
            }
            return function;
        }

        private Object evalClassDeclaration(Map<String, Object> astNode, Map<String, Object> env) {
            InterpretedFunction classFunction = createRuntimeFunction(astNode, env);
            Object idNode = astNode.get("id");
            if (idNode instanceof Map<?, ?> rawId) {
                String name = extractPropertyName(rawId);
                if (name != null && !name.isBlank() && !"null".equals(name)) {
                    markLocalBinding(env, name);
                    env.put(name, classFunction);
                }
            }
            return classFunction;
        }

        private InterpretedFunction createRuntimeFunction(Map<String, Object> astNode, Map<String, Object> env) {
            LinkedHashMap<String, Object> runtimeDefinition = new LinkedHashMap<>();
            runtimeDefinition.put("__qin_function_model", definition.get("__qin_function_model"));
            runtimeDefinition.put("ast", astNode);
            // JS closures capture the lexical environment, not a one-time value snapshot.
            runtimeDefinition.put("closure", env);
            if ("ArrowFunctionExpression".equals(String.valueOf(astNode.get("type")))) {
                runtimeDefinition.put("thisValue", recoverLexicalThis(env.getOrDefault("this", thisValue)));
                runtimeDefinition.put("__qin_arrow_lexical_this", true);
                copyIfMissing(runtimeDefinition, definition, "ownerClassName");
                copyIfMissing(runtimeDefinition, definition, "ownerSuperClass");
                copyIfMissing(runtimeDefinition, definition, "ownerSuperClassFunction");
                copyIfMissing(runtimeDefinition, definition, "ownerSuperClassValue");
            }
            Object superClassNode = astNode.get("superClass");
            if (superClassNode != null) {
                Object superClassValue = resolveIdentifier(extractPropertyName(superClassNode), env);
                runtimeDefinition.put("ownerSuperClass", superClassNode);
                runtimeDefinition.put("ownerSuperClassValue", superClassValue);
                if (superClassValue instanceof InterpretedFunction interpretedSuperClass) {
                    runtimeDefinition.put("ownerSuperClassFunction", interpretedSuperClass);
                }
            }
            InterpretedFunction function = interpretedFunction(runtimeDefinition, moduleLoader);
            Object idNode = astNode.get("id");
            String type = String.valueOf(astNode.get("type"));
            if (("FunctionDeclaration".equals(type) || "ClassDeclaration".equals(type))
                    && idNode instanceof Map<?, ?> rawId) {
                String name = extractPropertyName(rawId);
                if (name != null && !name.isBlank() && !"null".equals(name)) {
                    env.put(name, function);
                }
            }
            return function;
        }

        private void bindExpressionSelfName(Map<String, Object> env) {
            String type = String.valueOf(ast.get("type"));
            if (!"FunctionExpression".equals(type) && !"ClassExpression".equals(type)) {
                return;
            }
            Object idNode = ast.get("id");
            if (!(idNode instanceof Map<?, ?> rawId)) {
                return;
            }
            String name = extractPropertyName(rawId);
            if (name == null || name.isBlank() || "null".equals(name)) {
                return;
            }
            markLocalBinding(env, name);
            env.put(name, this);
        }

        private Object evalBlock(List<?> statements, Map<String, Object> env) {
            hoistFunctionDeclarations(statements, env);
            Object last = null;
            for (Object statement : statements) {
                last = evalNode(statement, env);
                if (last instanceof ReturnSignal
                        || last instanceof BreakSignal
                        || last instanceof ContinueSignal) {
                    return last;
                }
            }
            return last;
        }

        private void applyHoistedVarDeclarations(Object node, Map<String, Object> env) {
            for (String name : hoistedVarBindings(node)) {
                markLocalBinding(env, name);
                if (!env.containsKey(name)) {
                    env.put(name, null);
                }
            }
        }

        private List<String> hoistedVarBindings(Object node) {
            if (cachedHoistedVarBindings == null) {
                LinkedHashSet<String> bindings = new LinkedHashSet<>();
                collectHoistedVarDeclarations(node, bindings);
                cachedHoistedVarBindings = List.copyOf(bindings);
            }
            return cachedHoistedVarBindings;
        }

        private void collectHoistedVarDeclarations(Object node, Set<String> bindings) {
            if (node instanceof List<?> list) {
                for (Object item : list) {
                    collectHoistedVarDeclarations(item, bindings);
                }
                return;
            }
            if (!(node instanceof Map<?, ?> rawNode)) {
                return;
            }
            Map<String, Object> astNode = castMap(rawNode);
            String type = String.valueOf(astNode.get("type"));
            if (isNestedFunctionOrClassScope(type)) {
                return;
            }
            if ("VariableDeclaration".equals(type) && "var".equals(String.valueOf(astNode.get("kind")))) {
                for (Object declaratorNode : asList(astNode.get("declarations"))) {
                    if (declaratorNode instanceof Map<?, ?> rawDeclarator) {
                        Map<String, Object> declarator = castMap(rawDeclarator);
                        collectPatternBindings(declarator.get("id"), bindings);
                    }
                }
            }
            for (Object value : astNode.values()) {
                collectHoistedVarDeclarations(value, bindings);
            }
        }

        private boolean isNestedFunctionOrClassScope(String type) {
            return "FunctionDeclaration".equals(type)
                    || "FunctionExpression".equals(type)
                    || "ArrowFunctionExpression".equals(type)
                    || "ClassDeclaration".equals(type)
                    || "ClassExpression".equals(type);
        }

        private void markPatternBindings(Object patternNode, Map<String, Object> env) {
            if (!(patternNode instanceof Map<?, ?> rawPattern)) {
                return;
            }
            Map<String, Object> pattern = castMap(rawPattern);
            String type = String.valueOf(pattern.get("type"));
            switch (type) {
                case "Identifier" -> {
                    String name = String.valueOf(pattern.get("name"));
                    markLocalBinding(env, name);
                    if (!env.containsKey(name)) {
                        env.put(name, null);
                    }
                }
                case "ArrayPattern" -> {
                    for (Object element : asList(pattern.get("elements"))) {
                        markPatternBindings(element, env);
                    }
                }
                case "ObjectPattern" -> {
                    for (Object propertyNode : asList(pattern.get("properties"))) {
                        if (!(propertyNode instanceof Map<?, ?> rawProperty)) {
                            continue;
                        }
                        Map<String, Object> property = castMap(rawProperty);
                        if ("RestElement".equals(String.valueOf(property.get("type")))) {
                            markPatternBindings(property.get("argument"), env);
                        } else {
                            markPatternBindings(property.getOrDefault("value", property.get("key")), env);
                        }
                    }
                }
                case "RestElement" -> markPatternBindings(pattern.get("argument"), env);
                case "AssignmentPattern" -> markPatternBindings(pattern.get("left"), env);
                default -> {
                }
            }
        }

        private void collectPatternBindings(Object patternNode, Set<String> bindings) {
            if (!(patternNode instanceof Map<?, ?> rawPattern)) {
                return;
            }
            Map<String, Object> pattern = castMap(rawPattern);
            String type = String.valueOf(pattern.get("type"));
            switch (type) {
                case "Identifier" -> {
                    String name = String.valueOf(pattern.get("name"));
                    if (name != null && !name.isBlank()) {
                        bindings.add(name);
                    }
                }
                case "ArrayPattern" -> {
                    for (Object element : asList(pattern.get("elements"))) {
                        collectPatternBindings(element, bindings);
                    }
                }
                case "ObjectPattern" -> {
                    for (Object propertyNode : asList(pattern.get("properties"))) {
                        if (!(propertyNode instanceof Map<?, ?> rawProperty)) {
                            continue;
                        }
                        Map<String, Object> property = castMap(rawProperty);
                        if ("RestElement".equals(String.valueOf(property.get("type")))) {
                            collectPatternBindings(property.get("argument"), bindings);
                        } else {
                            collectPatternBindings(property.getOrDefault("value", property.get("key")), bindings);
                        }
                    }
                }
                case "RestElement" -> collectPatternBindings(pattern.get("argument"), bindings);
                case "AssignmentPattern" -> collectPatternBindings(pattern.get("left"), bindings);
                default -> {
                }
            }
        }

        private void hoistFunctionDeclarations(List<?> statements, Map<String, Object> env) {
            for (Object statement : statements) {
                if (!(statement instanceof Map<?, ?> rawStatement)) {
                    continue;
                }
                Map<String, Object> astNode = castMap(rawStatement);
                if (!"FunctionDeclaration".equals(String.valueOf(astNode.get("type")))) {
                    continue;
                }
                Object idNode = astNode.get("id");
                if (!(idNode instanceof Map<?, ?> rawId)) {
                    continue;
                }
                String name = extractPropertyName(rawId);
                if (name == null || name.isBlank() || "null".equals(name)) {
                    continue;
                }
                markLocalBinding(env, name);
                env.put(name, createRuntimeFunction(astNode, env));
            }
        }

        private Object evalIf(Map<String, Object> astNode, Map<String, Object> env) {
            Object test = evalNode(astNode.get("test"), env);
            if (truthy(test)) {
                return evalNode(astNode.get("consequent"), env);
            }
            return evalNode(astNode.get("alternate"), env);
        }

        private Object evalSwitch(Map<String, Object> astNode, Map<String, Object> env) {
            Object discriminant = evalNode(astNode.get("discriminant"), env);
            Map<String, Object> switchEnv = createChildLexicalEnv(env);
            List<?> cases = asList(astNode.get("cases"));
            int startIndex = -1;
            int defaultIndex = -1;
            for (int i = 0; i < cases.size(); i++) {
                Map<String, Object> switchCase = castMap(asMap(cases.get(i)));
                Object testNode = switchCase.get("test");
                if (testNode == null) {
                    if (defaultIndex < 0) {
                        defaultIndex = i;
                    }
                    continue;
                }
                Object testValue = evalNode(testNode, switchEnv);
                if (Boolean.getBoolean("qin.debug.switchEquality")
                        && (summarizeRuntimeValue(discriminant).contains("NodeKind")
                        || summarizeRuntimeValue(testValue).contains("NodeKind"))) {
                    Object equal = __qin_binary__("===", discriminant, testValue);
                    System.err.println("[JavaEsmGlobal] switch-equality"
                            + " discriminant=" + summarizeRuntimeValue(discriminant)
                            + " test=" + summarizeRuntimeValue(testValue)
                            + " equal=" + summarizeRuntimeValue(equal));
                    if (Boolean.TRUE.equals(equal)) {
                        startIndex = i;
                        break;
                    }
                    continue;
                }
                if (Boolean.TRUE.equals(__qin_binary__("===", discriminant, testValue))) {
                    startIndex = i;
                    break;
                }
            }
            if (startIndex < 0) {
                startIndex = defaultIndex;
            }
            if (startIndex < 0) {
                return null;
            }
            Object last = null;
            for (int i = startIndex; i < cases.size(); i++) {
                Map<String, Object> switchCase = castMap(asMap(cases.get(i)));
                for (Object consequent : asList(switchCase.get("consequent"))) {
                    last = evalNode(consequent, switchEnv);
                    if (last instanceof BreakSignal) {
                        return null;
                    }
                    if (last instanceof ReturnSignal || last instanceof ContinueSignal) {
                        return last;
                    }
                }
            }
            return last;
        }

        private Object evalConditional(Map<String, Object> astNode, Map<String, Object> env) {
            return truthy(evalNode(astNode.get("test"), env))
                    ? evalNode(astNode.get("consequent"), env)
                    : evalNode(astNode.get("alternate"), env);
        }

        private Object evalTemplateLiteral(Map<String, Object> astNode, Map<String, Object> env) {
            StringBuilder builder = new StringBuilder();
            List<?> quasis = asList(astNode.get("quasis"));
            List<?> expressions = asList(astNode.get("expressions"));
            for (int i = 0; i < quasis.size(); i++) {
                builder.append(extractTemplateQuasiText(quasis.get(i), i, quasis.size()));
                if (i < expressions.size()) {
                    Object evaluated = evalNode(expressions.get(i), env);
                    builder.append(jsString(evaluated));
                }
            }
            return builder.toString();
        }

        private Object evalTaggedTemplate(Map<String, Object> astNode, Map<String, Object> env) {
            Object tagNode = astNode.get("tag");
            if (isStringRawTag(tagNode)) {
                Object quasiNode = astNode.get("quasi");
                if (!(quasiNode instanceof Map<?, ?> rawQuasiNode)) {
                    return "";
                }
                return evalRawTemplateLiteral(castMap(rawQuasiNode), env);
            }
            Object tag = evalNode(tagNode, env);
            Object quasiNode = astNode.get("quasi");
            if (!(quasiNode instanceof Map<?, ?> rawQuasiNode)) {
                throw new IllegalArgumentException("Unsupported tagged template quasi: " + quasiNode);
            }
            return callAny(tag, taggedTemplateArguments(castMap(rawQuasiNode), env));
        }

        private boolean isStringRawTag(Object tagNode) {
            if (!(tagNode instanceof Map<?, ?> rawTagNode)) {
                return false;
            }
            Map<String, Object> tag = castMap(rawTagNode);
            if (!isMemberExpressionType(tag.get("type"))) {
                return false;
            }
            Object objectNode = tag.get("object");
            Object propertyNode = tag.get("property");
            return objectNode instanceof Map<?, ?> rawObjectNode
                    && "Identifier".equals(String.valueOf(castMap(rawObjectNode).get("type")))
                    && "String".equals(String.valueOf(castMap(rawObjectNode).get("name")))
                    && "raw".equals(Boolean.TRUE.equals(tag.get("computed"))
                            ? String.valueOf(evalNode(propertyNode, Map.of()))
                            : extractPropertyName(propertyNode));
        }

        private Object evalRawTemplateLiteral(Map<String, Object> astNode, Map<String, Object> env) {
            StringBuilder builder = new StringBuilder();
            List<?> quasis = asList(astNode.get("quasis"));
            List<?> expressions = asList(astNode.get("expressions"));
            for (int i = 0; i < quasis.size(); i++) {
                builder.append(extractTemplateQuasiRawText(quasis.get(i), i, quasis.size()));
                if (i < expressions.size()) {
                    Object evaluated = evalNode(expressions.get(i), env);
                    builder.append(jsString(evaluated));
                }
            }
            return builder.toString();
        }

        private String extractTemplateQuasiText(Object quasiNode, int index, int totalQuasis) {
            if (!(quasiNode instanceof Map<?, ?> rawQuasi)) {
                return "";
            }
            Map<String, Object> quasi = castMap(rawQuasi);
            String text = null;

            Object valueNode = quasi.get("value");
            if (valueNode instanceof Map<?, ?> rawValue) {
                Map<String, Object> value = castMap(rawValue);
                Object cooked = value.get("cooked");
                if (cooked != null) {
                    text = String.valueOf(cooked);
                } else if (value.get("raw") != null) {
                    text = String.valueOf(value.get("raw"));
                }
            }

            if (text == null) {
                Object cooked = quasi.get("cooked");
                if (cooked != null) {
                    text = String.valueOf(cooked);
                } else if (quasi.get("raw") != null) {
                    text = String.valueOf(quasi.get("raw"));
                } else {
                    text = "";
                }
            }

            return normalizeTemplateQuasiText(text, index, totalQuasis);
        }

        private String extractTemplateQuasiRawText(Object quasiNode, int index, int totalQuasis) {
            if (!(quasiNode instanceof Map<?, ?> rawQuasi)) {
                return "";
            }
            Map<String, Object> quasi = castMap(rawQuasi);
            String text = null;

            Object valueNode = quasi.get("value");
            if (valueNode instanceof Map<?, ?> rawValue) {
                Map<String, Object> value = castMap(rawValue);
                Object raw = value.get("raw");
                if (raw != null) {
                    text = String.valueOf(raw);
                }
            }

            if (text == null && quasi.get("raw") != null) {
                text = String.valueOf(quasi.get("raw"));
            }
            if (text == null) {
                text = "";
            }

            return normalizeTemplateQuasiText(text, index, totalQuasis);
        }

        private Object[] taggedTemplateArguments(Map<String, Object> quasiNode, Map<String, Object> env) {
            List<?> quasis = asList(quasiNode.get("quasis"));
            List<?> expressions = asList(quasiNode.get("expressions"));
            ArrayList<Object> cooked = new ArrayList<>(quasis.size());
            ArrayList<Object> raw = new ArrayList<>(quasis.size());
            for (int i = 0; i < quasis.size(); i++) {
                cooked.add(extractTemplateQuasiText(quasis.get(i), i, quasis.size()));
                raw.add(extractTemplateQuasiRawText(quasis.get(i), i, quasis.size()));
            }
            JavaEsmArrayObject templateObject = new JavaEsmArrayObject(cooked);
            templateObject.memberSet("raw", new JavaEsmArrayObject(raw));

            ArrayList<Object> args = new ArrayList<>(1 + expressions.size());
            args.add(templateObject);
            for (Object expressionNode : expressions) {
                args.add(evalNode(expressionNode, env));
            }
            return args.toArray();
        }

        private String normalizeTemplateQuasiText(String text, int index, int totalQuasis) {
            if (text == null || text.isEmpty()) {
                return "";
            }
            String normalized = text;
            boolean first = index == 0;
            boolean last = index == totalQuasis - 1;

            if (first && normalized.startsWith("`")) {
                normalized = normalized.substring(1);
            }
            if (!first && normalized.startsWith("}")) {
                normalized = normalized.substring(1);
            }
            if (!last && normalized.endsWith("${")) {
                normalized = normalized.substring(0, normalized.length() - 2);
            }
            if (last && normalized.endsWith("`")) {
                normalized = normalized.substring(0, normalized.length() - 1);
            }
            return normalized;
        }

        private Object evalSequence(Map<String, Object> astNode, Map<String, Object> env) {
            Object last = null;
            for (Object expressionNode : asList(astNode.get("expressions"))) {
                last = evalNode(expressionNode, env);
                if (last instanceof ReturnSignal
                        || last instanceof BreakSignal
                        || last instanceof ContinueSignal) {
                    return last;
                }
            }
            return last;
        }

        private Object evalFor(Map<String, Object> astNode, Map<String, Object> env) {
            Object init = astNode.get("init");
            boolean lexical = isLexicalForDeclaration(init);
            Map<String, Object> loopEnv = lexical ? createChildLexicalEnv(env) : env;
            if (init != null) {
                evalNode(init, loopEnv);
            }
            Object last = null;
            while (astNode.get("test") == null || truthy(evalNode(astNode.get("test"), loopEnv))) {
                last = evalNode(astNode.get("body"), loopEnv);
                if (last instanceof ReturnSignal) {
                    return last;
                }
                if (last instanceof BreakSignal) {
                    break;
                }
                if (lexical) {
                    Map<String, Object> nextEnv = createChildLexicalEnv(env);
                    for (String name : localBindings(loopEnv)) {
                        markLocalBinding(nextEnv, name);
                        nextEnv.put(name, loopEnv.get(name));
                    }
                    loopEnv = nextEnv;
                }
                if (astNode.get("update") != null) {
                    evalNode(astNode.get("update"), loopEnv);
                }
                if (last instanceof ContinueSignal) {
                    continue;
                }
            }
            return null;
        }

        private Object evalForIn(Map<String, Object> astNode, Map<String, Object> env) {
            Object rightValue = evalNode(astNode.get("right"), env);
            if (rightValue == null) {
                return null;
            }
            Object leftNode = astNode.get("left");
            Object last = null;
            for (String key : JavaEsmObject.enumerableEntries(rightValue).keySet()) {
                Map<String, Object> iterationEnv = iterationLexicalEnv(leftNode, env);
                assignForOfBinding(leftNode, key, iterationEnv);
                last = evalNode(astNode.get("body"), iterationEnv);
                if (last instanceof ReturnSignal) {
                    return last;
                }
                if (last instanceof BreakSignal) {
                    break;
                }
                if (last instanceof ContinueSignal) {
                    continue;
                }
            }
            return null;
        }

        private Object evalWhile(Map<String, Object> astNode, Map<String, Object> env) {
            Object last = null;
            while (truthy(evalNode(astNode.get("test"), env))) {
                last = evalNode(astNode.get("body"), env);
                if (last instanceof ReturnSignal) {
                    return last;
                }
                if (last instanceof BreakSignal) {
                    break;
                }
                if (last instanceof ContinueSignal) {
                    continue;
                }
            }
            return null;
        }

        private Object evalForOf(Map<String, Object> astNode, Map<String, Object> env) {
            Object rightValue = evalNode(astNode.get("right"), env);
            if (rightValue == null) {
                throw new IllegalArgumentException(
                        "for...of cannot iterate null; right=" + summarizeAstNode(astNode.get("right")));
            }
            Iterable<?> iterable = asIterableForOf(rightValue);
            Object leftNode = astNode.get("left");
            Object last = null;
            for (Object item : iterable) {
                Map<String, Object> iterationEnv = iterationLexicalEnv(leftNode, env);
                assignForOfBinding(leftNode, item, iterationEnv);
                last = evalNode(astNode.get("body"), iterationEnv);
                if (last instanceof ReturnSignal) {
                    return last;
                }
                if (last instanceof BreakSignal) {
                    break;
                }
                if (last instanceof ContinueSignal) {
                    continue;
                }
            }
            return null;
        }

        private Map<String, Object> iterationLexicalEnv(Object leftNode, Map<String, Object> env) {
            return isLexicalForDeclaration(leftNode) ? createChildLexicalEnv(env) : env;
        }

        private boolean isLexicalForDeclaration(Object leftNode) {
            if (!(leftNode instanceof Map<?, ?> rawLeft)) {
                return false;
            }
            Map<String, Object> left = castMap(rawLeft);
            if (!"VariableDeclaration".equals(String.valueOf(left.get("type")))) {
                return false;
            }
            String kind = String.valueOf(left.get("kind"));
            return "let".equals(kind) || "const".equals(kind);
        }

        private String summarizeAstNode(Object node) {
            if (!(node instanceof Map<?, ?> rawMap)) {
                return String.valueOf(node);
            }
            Map<String, Object> map = castMap(rawMap);
            String type = String.valueOf(map.get("type"));
            if ("Identifier".equals(type)) {
                return "Identifier(" + map.get("name") + ")";
            }
            if ("MemberExpression".equals(type)) {
                return "MemberExpression(object="
                        + summarizeAstNode(map.get("object"))
                        + ", property="
                        + summarizeAstNode(map.get("property"))
                        + ")";
            }
            if ("CallExpression".equals(type)) {
                return "CallExpression(callee=" + summarizeAstNode(map.get("callee")) + ")";
            }
            if ("BinaryExpression".equals(type) || "LogicalExpression".equals(type)) {
                return type
                        + "(operator=" + map.get("operator")
                        + ", left=" + summarizeAstNode(map.get("left"))
                        + ", right=" + summarizeAstNode(map.get("right"))
                        + ")";
            }
            if ("Literal".equals(type)) {
                return "Literal(" + map.get("value") + ")";
            }
            return type;
        }

        private String summarizeParams() {
            List<String> params = new ArrayList<>();
            for (Object param : asList(ast.get("params"))) {
                params.add(summarizeAstNode(param));
            }
            return params.toString();
        }

        private Object evalDoWhile(Map<String, Object> astNode, Map<String, Object> env) {
            Object last;
            do {
                last = evalNode(astNode.get("body"), env);
                if (last instanceof ReturnSignal) {
                    return last;
                }
                if (last instanceof BreakSignal) {
                    break;
                }
            } while (truthy(evalNode(astNode.get("test"), env)));
            return null;
        }

        private Object evalTry(Map<String, Object> astNode, Map<String, Object> env) {
            Object result;
            try {
                result = evalNode(astNode.get("block"), env);
            } catch (ThrownValue thrown) {
                result = handleCatch(astNode.get("handler"), env, thrown.value());
            } catch (RuntimeException runtimeException) {
                result = handleCatch(astNode.get("handler"), env, runtimeException);
            } finally {
                Object finalizer = astNode.get("finalizer");
                if (finalizer != null) {
                    Object finalResult = evalNode(finalizer, env);
                    if (finalResult instanceof ReturnSignal
                            || finalResult instanceof BreakSignal
                            || finalResult instanceof ContinueSignal) {
                        return finalResult;
                    }
                }
            }
            return result;
        }

        private Object handleCatch(Object handlerNode, Map<String, Object> env, Object thrownValue) {
            if (handlerNode == null) {
                if (thrownValue instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new ThrownValue(thrownValue);
            }
            if (!(handlerNode instanceof Map<?, ?> rawHandler)) {
                throw new IllegalArgumentException("Unsupported catch handler: " + handlerNode);
            }
            Map<String, Object> handler = castMap(rawHandler);
            Map<String, Object> catchEnv = createChildLexicalEnv(env);
            Object paramNode = handler.get("param");
            if (paramNode instanceof Map<?, ?> rawParam) {
                bindPattern(rawParam, thrownValue, catchEnv);
            }
            return evalNode(handler.get("body"), catchEnv);
        }

        private Map<String, Object> createChildLexicalEnv(Map<String, Object> parent) {
            Map<String, Object> child = new LinkedHashMap<>();
            installLocalBindings(child);
            child.put(PARENT_CLOSURE_KEY, parent);
            return child;
        }

        private Object evalVariableDeclaration(Map<String, Object> astNode, Map<String, Object> env) {
            Object last = null;
            boolean functionScoped = "var".equals(String.valueOf(astNode.get("kind")));
            for (Object declaratorNode : asList(astNode.get("declarations"))) {
                if (!(declaratorNode instanceof Map<?, ?> rawDeclarator)) {
                    continue;
                }
                Map<String, Object> declarator = castMap(rawDeclarator);
                Object idNode = declarator.get("id");
                if (!(idNode instanceof Map<?, ?> rawId)) {
                    throw new IllegalArgumentException("Unsupported variable declarator id: " + idNode);
                }
                Object init = declarator.containsKey("init") ? evalNode(declarator.get("init"), env) : null;
                if (functionScoped) {
                    if (declarator.get("init") != null) assignPattern(rawId, init, env);
                } else {
                    bindPattern(rawId, init, env);
                }
                last = init;
            }
            return last;
        }

        private void assignForOfBinding(Object leftNode, Object item, Map<String, Object> env) {
            if (!(leftNode instanceof Map<?, ?> rawLeft)) {
                throw new IllegalArgumentException("Unsupported for-of binding: " + leftNode);
            }
            Map<String, Object> left = castMap(rawLeft);
            String type = String.valueOf(left.get("type"));
            if ("VariableDeclaration".equals(type)) {
                List<?> declarations = asList(left.get("declarations"));
                if (declarations.size() != 1) {
                    throw new IllegalArgumentException("Unsupported for-of declaration count: " + declarations.size());
                }
                Map<String, Object> declarator = castMap(asMap(declarations.get(0)));
                if ("var".equals(String.valueOf(left.get("kind")))) {
                    assignPattern(declarator.get("id"), item, env);
                } else {
                    bindPattern(declarator.get("id"), item, env);
                }
                return;
            }
            if ("Identifier".equals(type)) {
                String name = String.valueOf(left.get("name"));
                assignIdentifier(name, item, env);
                return;
            }
            bindPattern(left, item, env);
        }

        private void bindPattern(Object patternNode, Object value, Map<String, Object> env) {
            Map<String, Object> pattern = castMap(asMap(patternNode));
            String type = String.valueOf(pattern.get("type"));
            switch (type) {
                case "Identifier" -> {
                    String name = String.valueOf(pattern.get("name"));
                    markLocalBinding(env, name);
                    env.put(name, value);
                }
                case "ArrayPattern" -> bindArrayPattern(pattern, value, env);
                case "ObjectPattern" -> bindObjectPattern(pattern, value, env);
                case "RestElement" -> bindPattern(pattern.get("argument"), value, env);
                case "AssignmentPattern" -> {
                    Object boundValue = value == null ? evalNode(pattern.get("right"), env) : value;
                    bindPattern(pattern.get("left"), boundValue, env);
                }
                default -> throw new IllegalArgumentException("Unsupported binding pattern: " + type);
            }
        }

        private void bindArrayPattern(Map<String, Object> pattern, Object value, Map<String, Object> env) {
            List<?> elements = asList(pattern.get("elements"));
            List<Object> values = arrayPatternValues(value);
            for (int i = 0; i < elements.size(); i++) {
                Object element = elements.get(i);
                if (element == null) {
                    continue;
                }
                if (element instanceof Map<?, ?> rawElement
                        && "RestElement".equals(String.valueOf(rawElement.get("type")))) {
                    bindPattern(element, new ArrayList<>(values.subList(Math.min(i, values.size()), values.size())), env);
                    continue;
                }
                bindPattern(element, i < values.size() ? values.get(i) : null, env);
            }
        }

        private List<Object> arrayPatternValues(Object value) {
            if (value == null) {
                return List.of();
            }
            if (value instanceof List<?> list) {
                return new ArrayList<>(list);
            }
            if (value instanceof Collection<?> collection) {
                return new ArrayList<>(collection);
            }
            if (value.getClass().isArray()) {
                int length = Array.getLength(value);
                List<Object> values = new ArrayList<>(length);
                for (int i = 0; i < length; i++) {
                    values.add(Array.get(value, i));
                }
                return values;
            }
            if (value instanceof Iterable<?> iterable) {
                List<Object> values = new ArrayList<>();
                for (Object item : iterable) {
                    values.add(item);
                }
                return values;
            }
            throw new IllegalArgumentException("Array pattern expects iterable value: " + simpleName(value));
        }

        private void bindObjectPattern(Map<String, Object> pattern, Object value, Map<String, Object> env) {
            applyObjectPattern(pattern, value, env, (target, member) -> bindPattern(target, member, env));
        }

        private void applyObjectPattern(Map<String, Object> pattern, Object value, Map<String, Object> env,
                java.util.function.BiConsumer<Object, Object> apply) {
            Set<String> excluded = new LinkedHashSet<>();
            for (Object propertyNode : asList(pattern.get("properties"))) {
                if (!(propertyNode instanceof Map<?, ?> rawProperty)) {
                    continue;
                }
                Map<String, Object> property = castMap(rawProperty);
                String propertyType = String.valueOf(property.get("type"));
                if ("RestElement".equals(propertyType)) {
                    apply.accept(property.get("argument"), objectPatternRest(value, excluded));
                    continue;
                }
                if (!"Property".equals(propertyType)) {
                    throw new IllegalArgumentException("Unsupported object binding property: " + propertyType);
                }
                Object keyNode = property.get("key");
                Object key = Boolean.TRUE.equals(property.get("computed"))
                        || keyNode instanceof Map<?, ?> literal && "Literal".equals(literal.get("type"))
                        ? evalNode(keyNode, env) : extractPropertyName(keyNode);
                excluded.add(propertyKey(key));
                Object targetPattern = property.containsKey("value") ? property.get("value") : property.get("key");
                apply.accept(targetPattern, __qin_member_get__(value, key));
            }
        }

        private void bindForOfIdentifier(Object idNode, Object item, Map<String, Object> env) {
            bindPattern(idNode, item, env);
        }

        /*
         * Kept for compatibility with older call sites while the interpreter's
         * declaration and loop binding paths converge on bindPattern(...).
         */
        @SuppressWarnings("unused")
        private void bindForOfIdentifierLegacy(Object idNode, Object item, Map<String, Object> env) {
            bindPattern(idNode, item, env);
        }

        private void unsupportedForOfBinding(String type) {
            throw new IllegalArgumentException("Unsupported for-of binding type: " + type);
        }

        private static Object optionalResult(Object value) {
            return value == OPTIONAL_SHORT_CIRCUIT ? null : value;
        }

        private Object evalChainOperand(Object node, Map<String, Object> env) {
            if (node instanceof Map<?, ?> rawNode) {
                Map<String, Object> operand = castMap(rawNode);
                String type = String.valueOf(operand.get("type"));
                if (isMemberExpressionType(type)) return evalMember(operand, env);
                if ("CallExpression".equals(type) || "OptionalCallExpression".equals(type)) {
                    return evalCall(operand, env);
                }
            }
            return evalNode(node, env);
        }

        private Object[] evalCallArguments(Map<String, Object> astNode, Map<String, Object> env) {
            List<?> arguments = asList(astNode.get("arguments"));
            List<Object> evaluatedArguments = new ArrayList<>();
            for (Object argumentNode : arguments) {
                if (argumentNode instanceof Map<?, ?> rawArgument) {
                    Map<String, Object> argument = castMap(rawArgument);
                    if ("SpreadElement".equals(argument.get("type"))) {
                        addSpreadValues(evaluatedArguments, evalNode(argument.get("argument"), env));
                        continue;
                    }
                }
                evaluatedArguments.add(evalNode(argumentNode, env));
            }
            return evaluatedArguments.toArray();
        }

        private Object evalCall(Map<String, Object> astNode, Map<String, Object> env) {
            Object calleeNode = astNode.get("callee");
            if (calleeNode instanceof Map<?, ?> rawCallee) {
                Map<String, Object> calleeAst = castMap(rawCallee);
                if (isSuperNode(calleeAst)) {
                    return callSuperConstructor(env, evalCallArguments(astNode, env));
                }
                if (isMemberExpressionType(calleeAst.get("type"))) {
                    if (isSuperNode(calleeAst.get("object"))) {
                        Object property = Boolean.TRUE.equals(calleeAst.get("computed"))
                                ? evalNode(calleeAst.get("property"), env)
                                : extractPropertyName(calleeAst.get("property"));
                        return callSuperMethod(property, env, evalCallArguments(astNode, env));
                    }
                    Object target = evalChainOperand(calleeAst.get("object"), env);
                    if (target == OPTIONAL_SHORT_CIRCUIT) return target;
                    boolean optional = isOptionalCall(astNode, calleeAst);
                    if (target == null && optional) return OPTIONAL_SHORT_CIRCUIT;
                    Object property = Boolean.TRUE.equals(calleeAst.get("computed"))
                            ? evalNode(calleeAst.get("property"), env)
                            : extractPropertyName(calleeAst.get("property"));
                    if (target == null) {
                        throw new IllegalArgumentException(
                                "Cannot call method on null"
                                        + "; function=" + functionDebugName()
                                        + "; method=" + property
                                        + "; object=" + summarizeAstNode(calleeAst.get("object")));
                    }
                    if (optional && !hasCallableMember(target, property)) {
                        return OPTIONAL_SHORT_CIRCUIT;
                    }
                    Object[] evaluated = evalCallArguments(astNode, env);
                    try {
                        if (property instanceof String propertyName && propertyName.startsWith("__qin_subhuti_raw_")) {
                            Object method = __qin_member_get__(target, propertyName);
                            if (method instanceof InterpretedFunction interpretedFunction) {
                                Object receiver = target instanceof InterpretedInstance
                                        ? target
                                        : env.getOrDefault("this", GLOBAL_OBJECT);
                                return interpretedFunction.bindThis(receiver).call(evaluated);
                            }
                        }
                        return callMethod(target, property, evaluated);
                    } catch (ThrownValue thrown) {
                        traceRuntimeThrownValue(
                                "method",
                                functionDebugName(),
                                "method=" + property
                                        + "; object=" + summarizeAstNode(calleeAst.get("object"))
                                        + "; target=" + summarizeRuntimeValue(target),
                                thrown);
                        throw thrown;
                    } catch (RuntimeException error) {
                        traceRuntimeCallFailure(
                                "method",
                                functionDebugName(),
                                "method=" + property
                                        + "; object=" + summarizeAstNode(calleeAst.get("object"))
                                        + "; target=" + summarizeRuntimeValue(target),
                                error);
                        throw new IllegalArgumentException(
                                "Failed runtime method call"
                                        + "; function=" + functionDebugName()
                                        + "; method=" + property
                                        + "; object=" + summarizeAstNode(calleeAst.get("object"))
                                        + "; target=" + summarizeRuntimeValue(target)
                                        + runtimeCauseSummary(error),
                                error);
                    }
                }
            }
            Object callee = evalChainOperand(calleeNode, env);
            if (callee == OPTIONAL_SHORT_CIRCUIT) return callee;
            if (callee == null && (Boolean.TRUE.equals(astNode.get("optional"))
                    || "OptionalCallExpression".equals(astNode.get("type")))) return OPTIONAL_SHORT_CIRCUIT;
            if (callee == null) {
                throw new IllegalArgumentException(
                        "Unsupported callable: null"
                                + "; function=" + functionDebugName()
                                + "; callee=" + summarizeAstNode(calleeNode)
                                + "; params=" + summarizeParams()
                                + "; envKeys=" + env.keySet());
            }
            Object[] evaluated = evalCallArguments(astNode, env);
            if (callee instanceof InterpretedFunction interpretedFunction
                    && isGeneratedRawRuleIdentifier(calleeNode)) {
                return interpretedFunction.bindThis(env.getOrDefault("this", GLOBAL_OBJECT)).call(evaluated);
            }
            try {
                return callAny(callee, evaluated);
            } catch (ThrownValue thrown) {
                traceRuntimeThrownValue(
                        "callable",
                        functionDebugName(),
                        "callee=" + summarizeAstNode(calleeNode)
                                + "; value=" + summarizeRuntimeValue(callee)
                                + "; args=" + describeArgs(evaluated),
                        thrown);
                throw thrown;
            } catch (RuntimeException error) {
                traceRuntimeCallFailure(
                        "callable",
                        functionDebugName(),
                        "callee=" + summarizeAstNode(calleeNode)
                                + "; value=" + summarizeRuntimeValue(callee)
                                + "; args=" + describeArgs(evaluated),
                        error);
                throw new IllegalArgumentException(
                        "Failed runtime callable"
                                + "; function=" + functionDebugName()
                                + "; callee=" + summarizeAstNode(calleeNode)
                                + "; value=" + summarizeRuntimeValue(callee)
                                + "; args=" + describeArgs(evaluated)
                                + runtimeCauseSummary(error),
                        error);
            }
        }

        private void traceRuntimeThrownValue(
                String kind,
                String functionName,
                String detail,
                ThrownValue thrown) {
            System.err.println("[QinRuntimeThrownValue] kind="
                    + kind
                    + "; function="
                    + functionName
                    + "; "
                    + detail
                    + "; thrownValue="
                    + thrownValueSummary(thrown.value()));
        }

        private String thrownValueSummary(Object value) {
            if (value instanceof Throwable throwable) {
                return throwable.getClass().getName()
                        + ": "
                        + throwable.getMessage()
                        + "; throwableCause="
                        + (throwable.getCause() == null
                        ? "null"
                        : throwable.getCause().getClass().getName() + ": " + throwable.getCause().getMessage());
            }
            return summarizeRuntimeValue(value);
        }

        private void traceRuntimeCallFailure(
                String kind,
                String functionName,
                String detail,
                RuntimeException error) {
            System.err.println("[QinRuntimeCallableFailure] kind="
                    + kind
                    + "; function="
                    + functionName
                    + "; "
                    + detail
                    + runtimeCauseSummary(error));
        }

        private String runtimeCauseSummary(RuntimeException error) {
            StringBuilder builder = new StringBuilder()
                    .append("; causeClass=")
                    .append(error.getClass().getName())
                    .append("; causeMessage=")
                    .append(boundedDiagnosticText(error.getMessage(), 2048));
            List<String> stack = interpretedCallStackSnapshot();
            if (!stack.isEmpty()) {
                builder.append("; interpretedCallStack=").append(stack);
            }
            return builder.toString();
        }

        private boolean isGeneratedRawRuleIdentifier(Object calleeNode) {
            if (!(calleeNode instanceof Map<?, ?> rawCallee)) {
                return false;
            }
            Map<String, Object> calleeAst = castMap(rawCallee);
            if (!"Identifier".equals(calleeAst.get("type"))) {
                return false;
            }
            return String.valueOf(calleeAst.get("name")).startsWith("__qin_subhuti_raw_");
        }

        private Object evalNew(Map<String, Object> astNode, Map<String, Object> env) {
            Object calleeNode = astNode.get("callee");
            String directCalleeName = calleeNode instanceof Map<?, ?> rawCallee
                    ? extractPropertyName(rawCallee)
                    : null;
            Object callee = evalNode(calleeNode, env);
            if (directCalleeName != null
                    && isBuiltinConstructorName(directCalleeName)
                    && !localBindings(env).contains(directCalleeName)) {
                callee = directCalleeName;
            }
            if (callee == null) {
                String calleeName = directCalleeName == null ? String.valueOf(calleeNode) : directCalleeName;
                throw new IllegalArgumentException(
                        "Unsupported constructor target: null"
                                + "; function=" + functionDebugName()
                                + "; callee=" + calleeName
                                + "; envHasCallee=" + env.containsKey(calleeName)
                                + "; globalHasCallee=" + (__qin_global__(calleeName) != null));
            }
            List<?> arguments = asList(astNode.get("arguments"));
            List<Object> evaluatedArguments = new ArrayList<>();
            for (Object argumentNode : arguments) {
                if (argumentNode instanceof Map<?, ?> rawArgument) {
                    Map<String, Object> argument = castMap(rawArgument);
                    if ("SpreadElement".equals(argument.get("type"))) {
                        addSpreadValues(evaluatedArguments, evalNode(argument.get("argument"), env));
                        continue;
                    }
                }
                evaluatedArguments.add(evalNode(argumentNode, env));
            }
            return JavaEsmGlobal.construct(callee, evaluatedArguments.toArray());
        }

        private Object evalMember(Map<String, Object> astNode, Map<String, Object> env) {
            if (isSuperNode(astNode.get("object"))) {
                Object propertyNode = astNode.get("property");
                boolean computed = Boolean.TRUE.equals(astNode.get("computed"));
                Object propertyValue = computed ? evalNode(propertyNode, env) : extractPropertyName(propertyNode);
                return resolveSuperMethod(propertyValue, env);
            }
            Object objectValue = evalChainOperand(astNode.get("object"), env);
            if (objectValue == OPTIONAL_SHORT_CIRCUIT) return objectValue;
            if (objectValue == null && (Boolean.TRUE.equals(astNode.get("optional"))
                    || "OptionalMemberExpression".equals(astNode.get("type")))) {
                return OPTIONAL_SHORT_CIRCUIT;
            }
            Object propertyNode = astNode.get("property");
            boolean computed = Boolean.TRUE.equals(astNode.get("computed"));
            Object propertyValue = computed ? evalNode(propertyNode, env) : extractPropertyName(propertyNode);
            return __qin_member_get__(objectValue, propertyValue);
        }

        private boolean isMemberExpressionType(Object type) {
            return "MemberExpression".equals(type) || "OptionalMemberExpression".equals(type);
        }

        private boolean isOptionalCall(Map<String, Object> callAst, Map<String, Object> calleeAst) {
            return Boolean.TRUE.equals(calleeAst.get("optional"))
                    || "OptionalMemberExpression".equals(calleeAst.get("type"))
                    || "OptionalCallExpression".equals(callAst.get("type"))
                    || Boolean.TRUE.equals(callAst.get("optional"));
        }

        private boolean isSuperNode(Object node) {
            return node instanceof Map<?, ?> rawNode
                    && "Super".equals(String.valueOf(castMap(rawNode).get("type")));
        }

        private Object callSuperConstructor(Map<String, Object> env, Object[] args) {
            Object receiver = env.get("this");
            if (!(receiver instanceof InterpretedInstance instance)) {
                throw new IllegalArgumentException(
                        "super constructor is not available without an interpreted instance: "
                                + functionDebugName());
            }
            InterpretedFunction constructor = resolveNearestOwnSuperConstructor();
            if (constructor == null) {
                Object constructed = constructNonInterpretedSuper(args);
                if (constructed != null) {
                    mergeConstructedSuperInstance(instance, constructed);
                }
                return receiver;
            }
            Object constructed = constructor.bindThis(receiver).callConstructor(args);
            if (constructed instanceof ReturnSignal signal) {
                Object returned = signal.value();
                if (returned instanceof Map<?, ?> || returned instanceof QinRuntimeObject) {
                    return returned;
                }
            }
            return receiver;
        }

        private Object constructNonInterpretedSuper(Object[] args) {
            Object superClassValue = unwrapExportSlotValue(definition.get("ownerSuperClassValue"));
            if (superClassValue == null) {
                Object superClassNode = definition.get("ownerSuperClass");
                if (superClassNode instanceof Map<?, ?> rawSuperClass) {
                    String superName = extractPropertyName(rawSuperClass);
                    if (superName != null && !superName.isBlank() && !"null".equals(superName)) {
                        superClassValue = unwrapExportSlotValue(resolveIdentifier(superName, resolveClosure()));
                        if (superClassValue == null) {
                            superClassValue = unwrapExportSlotValue(__qin_global__(superName));
                        }
                    }
                }
            }
            if (superClassValue == null || superClassValue instanceof InterpretedFunction) {
                return null;
            }
            if (!isRuntimeCallable(superClassValue) && !(superClassValue instanceof Class<?>)) {
                return null;
            }
            return JavaEsmGlobal.construct(superClassValue, true, args);
        }

        private void mergeConstructedSuperInstance(InterpretedInstance receiver, Object constructed) {
            constructed = unwrapExportSlotValue(constructed);
            if (constructed instanceof InterpretedInstance interpretedSuper) {
                receiver.fields.putAll(interpretedSuper.fieldSnapshot());
                return;
            }
            receiver.setJavaSuperInstance(constructed);
            Map<String, Object> entries = __qin_own_enumerable_entries__(constructed);
            if (entries != null) {
                receiver.fields.putAll(entries);
            }
        }

        private InterpretedFunction resolveNearestOwnSuperConstructor() {
            InterpretedFunction parent = resolveSuperClassFunction();
            while (parent != null) {
                InterpretedFunction constructor = parent.collectInstanceMethods().get("constructor");
                if (constructor != null) {
                    return constructor;
                }
                parent = parent.resolveSuperClassFunction();
            }
            return null;
        }

        private Object callSuperMethod(Object property, Map<String, Object> env, Object[] args) {
            Object javaSuperResult = callJavaSuperMethodOrMiss(
                    env.getOrDefault("this", GLOBAL_OBJECT),
                    property,
                    args,
                    definition);
            if (javaSuperResult != BUILTIN_MISS) {
                return javaSuperResult;
            }
            Object method = resolveSuperMethod(property, env);
            if (method instanceof InterpretedFunction interpretedFunction) {
                return interpretedFunction.bindThis(env.getOrDefault("this", GLOBAL_OBJECT)).call(args);
            }
            return callRuntimeMethodValue(env.getOrDefault("this", GLOBAL_OBJECT), method, args);
        }

        private Object resolveSuperMethod(Object property, Map<String, Object> env) {
            InterpretedFunction parent = resolveSuperClassFunction();
            if (parent == null) {
                Object thisObject = env.get("this");
                if (thisObject instanceof InterpretedInstance instance) {
                    Object resolved = resolveSuperMemberFromInstance(instance, property, env);
                    if (resolved != null) {
                        return resolved;
                    }
                }
                throw new IllegalArgumentException(
                        "super is not available in function: " + functionDebugName()
                                + "; definitionKeys=" + definition.keySet()
                                + "; ownerSuperClass=" + summarizeAstNode(definition.get("ownerSuperClass"))
                                + "; astKeys=" + ast.keySet());
            }
            String name = propertyKey(property);
            InterpretedFunction method = resolveSuperOwnMethod(parent, name);
            if (method != null) {
                return method;
            }
            AccessorProperty accessor = resolveSuperOwnAccessor(parent, name);
            if (accessor != null && accessor.getter != null) {
                return accessor.getter.bindThis(env.getOrDefault("this", GLOBAL_OBJECT)).call();
            }
            throw new IllegalArgumentException("Unknown super method: " + functionDebugName() + "." + name);
        }

        private InterpretedFunction resolveSuperOwnMethod(InterpretedFunction parent, String name) {
            InterpretedFunction current = parent;
            while (current != null) {
                InterpretedFunction method = current.collectInstanceMethods().get(name);
                if (method != null) {
                    return method;
                }
                current = current.resolveSuperClassFunction();
            }
            return null;
        }

        private AccessorProperty resolveSuperOwnAccessor(InterpretedFunction parent, String name) {
            InterpretedFunction current = parent;
            while (current != null) {
                AccessorProperty accessor = current.collectInstanceAccessors().get(name);
                if (accessor != null) {
                    return accessor;
                }
                current = current.resolveSuperClassFunction();
            }
            return null;
        }

        private Object resolveSuperMemberFromInstance(InterpretedInstance instance, Object property, Map<String, Object> env) {
            String name = propertyKey(property);
            InterpretedFunction method = instance.superMethods.get(name);
            if (method != null) {
                return method;
            }
            AccessorProperty accessor = instance.superAccessors.get(name);
            if (accessor != null && accessor.getter != null) {
                return accessor.getter.bindThis(env.getOrDefault("this", GLOBAL_OBJECT)).call();
            }
            return null;
        }

        private Object evalObject(Map<String, Object> astNode, Map<String, Object> env) {
            LinkedHashMap<String, Object> object = new LinkedHashMap<>();
            for (Object propertyNode : asList(astNode.get("properties"))) {
                Map<String, Object> property = castMap(asMap(propertyNode));
                if (property.containsKey("property")
                        && property.get("property") instanceof Map<?, ?> wrappedProperty) {
                    property = castMap(wrappedProperty);
                }
                if ("SpreadElement".equals(property.get("type"))) {
                    Object spreadValue = evalNode(property.get("argument"), env);
                    if (spreadValue == null) {
                        continue;
                    }
                    if (spreadValue instanceof Map<?, ?> spreadMap) {
                        object.putAll(castMap(spreadMap));
                        continue;
                    }
                    if (spreadValue instanceof InterpretedInstance instance) {
                        object.putAll(instance.ownEnumerableProperties());
                        continue;
                    }
                    if (spreadValue != null && spreadValue.getClass().isRecord()) {
                        object.putAll(javaRecordEntries(spreadValue));
                        continue;
                    }
                    throw new IllegalArgumentException("Object spread expects a map-like value");
                }
                boolean computed = Boolean.TRUE.equals(property.get("computed"));
                Object propertyKey = computed
                        ? evalNode(property.get("key"), env)
                        : extractPropertyName(property.get("key"));
                object.put(
                        String.valueOf(propertyKey),
                        property.containsKey("value")
                                ? evalNode(property.get("value"), env)
                                : resolveIdentifier(String.valueOf(propertyKey), env));
            }
            return object;
        }

        private Object evalArray(Map<String, Object> astNode, Map<String, Object> env) {
            List<Object> result = new ArrayList<>();
            for (Object element : asList(astNode.get("elements"))) {
                if (element instanceof Map<?, ?> rawElement) {
                    Map<String, Object> spreadElement = castMap(rawElement);
                    if ("SpreadElement".equals(spreadElement.get("type"))) {
                        addSpreadValues(result, evalNode(spreadElement.get("argument"), env));
                        continue;
                    }
                }
                result.add(evalNode(element, env));
            }
            return result;
        }

        private Object evalBinaryLike(Map<String, Object> astNode, Map<String, Object> env, String type) {
            if ("AssignmentExpression".equals(type)) {
                Object leftNode = astNode.get("left");
                String operator = String.valueOf(astNode.get("operator"));
                if (leftNode instanceof Map<?, ?> rawLeft) {
                    Map<String, Object> left = castMap(rawLeft);
                    if ("Identifier".equals(left.get("type"))) {
                        String name = String.valueOf(left.get("name"));
                        Object value = evalAssignmentValue(operator, resolveIdentifier(name, env), astNode.get("right"), env);
                        return assignIdentifier(name, value, env);
                    }
                    if (isMemberExpressionType(left.get("type"))) {
                        Object target = evalNode(left.get("object"), env);
                        Object property = Boolean.TRUE.equals(left.get("computed"))
                                ? evalNode(left.get("property"), env)
                                : extractPropertyName(left.get("property"));
                        Object current = __qin_member_get__(target, property);
                        Object value = evalAssignmentValue(operator, current, astNode.get("right"), env);
                        try {
                            return __qin_member_set__(target, property, value);
                        } catch (RuntimeException error) {
                            throw new IllegalArgumentException(
                                    "Failed member assignment"
                                            + "; function=" + debugFunctionName()
                                            + "; assignment=" + summarizeAstNode(astNode)
                                            + "; left=" + summarizeAstNode(left)
                                            + "; target=" + summarizeRuntimeValue(target)
                                            + "; property=" + property
                                            + "; current=" + summarizeRuntimeValue(current)
                                            + "; value=" + summarizeRuntimeValue(value),
                                    error);
                        }
                    }
                    if ("ObjectPattern".equals(left.get("type")) || "ArrayPattern".equals(left.get("type"))) {
                        if (!"=".equals(operator)) {
                            throw new IllegalArgumentException("Unsupported destructuring assignment operator: " + operator);
                        }
                        Object value = evalNode(astNode.get("right"), env);
                        assignPattern(left, value, env);
                        return value;
                    }
                }
                throw new IllegalArgumentException("Unsupported assignment target");
            }
            if ("LogicalExpression".equals(type)) {
                return evalLogical(astNode, env);
            }
            return __qin_binary__(
                    astNode.get("operator"),
                    evalBinaryOperand(astNode, "left", env),
                    evalBinaryOperand(astNode, "right", env));
        }

        private String debugFunctionName() {
            Object explicitName = definition.get("functionName");
            if (explicitName != null) {
                Object ownerClassName = definition.get("ownerClassName");
                if (ownerClassName != null) {
                    return ownerClassName + "." + explicitName;
                }
                return String.valueOf(explicitName);
            }
            Object idNode = ast.get("id");
            if (idNode instanceof Map<?, ?> rawId) {
                String name = extractPropertyName(castMap(rawId));
                if (name != null && !name.isBlank() && !"null".equals(name)) {
                    return name;
                }
            }
            Object debugNode = definition.get("debugNode");
            return debugNode == null ? "<anonymous>" : String.valueOf(debugNode);
        }

        private Object evalBinaryOperand(Map<String, Object> astNode, String side, Map<String, Object> env) {
            try {
                return evalNode(astNode.get(side), env);
            } catch (RuntimeException error) {
                throw new IllegalArgumentException(
                        "Failed to evaluate " + side + " operand"
                                + "; expression=" + summarizeAstNode(astNode)
                                + "; operand=" + summarizeAstNode(astNode.get(side)),
                        error);
            }
        }

        private Object evalLogical(Map<String, Object> astNode, Map<String, Object> env) {
            String operator = String.valueOf(astNode.get("operator"));
            Object left = evalNode(astNode.get("left"), env);
            return switch (operator) {
                case "&&" -> truthy(left) ? evalNode(astNode.get("right"), env) : left;
                case "||" -> truthy(left) ? left : evalNode(astNode.get("right"), env);
                case "??" -> left != null ? left : evalNode(astNode.get("right"), env);
                default -> throw new IllegalArgumentException("Unsupported logical operator: " + operator);
            };
        }

        private Object evalAssignmentValue(String operator, Object currentValue, Object rightNode, Map<String, Object> env) {
            Object rightValue = evalNode(rightNode, env);
            return switch (operator) {
                case "=" -> rightValue;
                case "+=" -> __qin_binary__("+", currentValue, rightValue);
                case "-=" -> __qin_binary__("-", currentValue, rightValue);
                case "*=" -> __qin_binary__("*", currentValue, rightValue);
                case "/=" -> __qin_binary__("/", currentValue, rightValue);
                case "%=" -> __qin_binary__("%", currentValue, rightValue);
                case "|=" -> __qin_binary__("|", currentValue, rightValue);
                case "&=" -> __qin_binary__("&", currentValue, rightValue);
                case "^=" -> __qin_binary__("^", currentValue, rightValue);
                case "<<=" -> __qin_binary__("<<", currentValue, rightValue);
                case ">>=" -> __qin_binary__(">>", currentValue, rightValue);
                case ">>>=" -> __qin_binary__(">>>", currentValue, rightValue);
                default -> throw new IllegalArgumentException("Unsupported assignment operator: " + operator);
            };
        }

        private void assignPattern(Object patternNode, Object value, Map<String, Object> env) {
            Map<String, Object> pattern = castMap(asMap(patternNode));
            String type = String.valueOf(pattern.get("type"));
            switch (type) {
                case "Identifier" -> assignIdentifier(String.valueOf(pattern.get("name")), value, env);
                case "MemberExpression", "OptionalMemberExpression" -> {
                    Object target = evalNode(pattern.get("object"), env);
                    Object property = Boolean.TRUE.equals(pattern.get("computed"))
                            ? evalNode(pattern.get("property"), env)
                            : extractPropertyName(pattern.get("property"));
                    __qin_member_set__(target, property, value);
                }
                case "ArrayPattern" -> assignArrayPattern(pattern, value, env);
                case "ObjectPattern" -> assignObjectPattern(pattern, value, env);
                case "RestElement" -> assignPattern(pattern.get("argument"), value, env);
                case "AssignmentPattern" -> {
                    Object boundValue = value == null ? evalNode(pattern.get("right"), env) : value;
                    assignPattern(pattern.get("left"), boundValue, env);
                }
                default -> throw new IllegalArgumentException("Unsupported assignment pattern: " + type);
            }
        }

        private void assignArrayPattern(Map<String, Object> pattern, Object value, Map<String, Object> env) {
            List<?> elements = asList(pattern.get("elements"));
            List<Object> values = arrayPatternValues(value);
            for (int i = 0; i < elements.size(); i++) {
                Object element = elements.get(i);
                if (element == null) {
                    continue;
                }
                if (element instanceof Map<?, ?> rawElement
                        && "RestElement".equals(String.valueOf(rawElement.get("type")))) {
                    assignPattern(element, new ArrayList<>(values.subList(Math.min(i, values.size()), values.size())), env);
                    continue;
                }
                assignPattern(element, i < values.size() ? values.get(i) : null, env);
            }
        }

        private void assignObjectPattern(Map<String, Object> pattern, Object value, Map<String, Object> env) {
            applyObjectPattern(pattern, value, env, (target, member) -> assignPattern(target, member, env));
        }

        private Object evalUpdate(Map<String, Object> astNode, Map<String, Object> env) {
            Object argumentNode = astNode.get("argument");
            String operator = String.valueOf(astNode.get("operator"));
            boolean prefix = Boolean.TRUE.equals(astNode.get("prefix"));
            double delta = "++".equals(operator) ? 1.0d : -1.0d;

            if (argumentNode instanceof Map<?, ?> rawArgument) {
                Map<String, Object> argument = castMap(rawArgument);
                if ("Identifier".equals(argument.get("type"))) {
                    String name = String.valueOf(argument.get("name"));
                    double current = requireNumber(asNumber(resolveIdentifier(name, env)), operator);
                    double next = current + delta;
                    assignIdentifier(name, next, env);
                    return prefix ? next : current;
                }
                if (isMemberExpressionType(argument.get("type"))) {
                    Object target = evalNode(argument.get("object"), env);
                    Object property = Boolean.TRUE.equals(argument.get("computed"))
                            ? evalNode(argument.get("property"), env)
                            : extractPropertyName(argument.get("property"));
                    double current = requireNumber(asNumber(__qin_member_get__(target, property)), operator);
                    double next = current + delta;
                    __qin_member_set__(target, property, next);
                    return prefix ? next : current;
                }
            }
            throw new IllegalArgumentException("Unsupported update target");
        }

        private Object evalUnary(Map<String, Object> astNode, Map<String, Object> env) {
            String operator = String.valueOf(astNode.get("operator"));
            Object argumentNode = astNode.get("argument");
            if ("delete".equals(operator) && argumentNode instanceof Map<?, ?> rawArgument) {
                Map<String, Object> argument = castMap(rawArgument);
                if (isMemberExpressionType(argument.get("type"))) {
                    Object target = evalNode(argument.get("object"), env);
                    Object property = Boolean.TRUE.equals(argument.get("computed"))
                            ? evalNode(argument.get("property"), env)
                            : extractPropertyName(argument.get("property"));
                    return __qin_delete_member__(target, property);
                }
                return true;
            }
            return __qin_unary__(operator, evalNode(argumentNode, env));
        }

        private Object assignIdentifier(String name, Object value, Map<String, Object> env) {
            if (localBindings(env).contains(name)) {
                env.put(name, value);
                return value;
            }
            Object reference = resolveRawLexicalValue(name, env);
            if (reference instanceof Map<?, ?> descriptor && descriptor.containsKey("__qin_ref_name")) {
                ModuleFieldRef ref = moduleFieldRefFromDescriptor(descriptor, moduleLoader);
                if (ref != null) {
                    ref.set(value);
                } else if (!assignModuleReference(String.valueOf(descriptor.get("__qin_ref_name")), value, moduleLoader)) {
                    throw new IllegalStateException("Unresolved module assignment: " + name);
                }
                return value;
            }
            if (assignOuterLexicalBinding(name, value, env)) {
                return value;
            }
            if (shouldWriteThroughTopLevelBinding(name)) {
                assignTopLevelBinding(name, value);
                env.put(name, value);
                return value;
            }
            env.put(name, value);
            return value;
        }

        private void assignTopLevelBinding(String name, Object value) {
            if (!assignModuleReference(name, value, moduleLoader)
                    && !GLOBAL_BINDINGS.containsKey(name) && !GLOBAL_OBJECT.containsKey(name)) {
                throw new IllegalArgumentException("Unknown assignment target: " + name);
            }
            GLOBAL_BINDINGS.put(name, value);
            GLOBAL_OBJECT.put(name, value);
        }

        private boolean shouldWriteThroughTopLevelBinding(String name) {
            if (!isSyntheticTopLevelControlFunction()) {
                return false;
            }
            return GLOBAL_BINDINGS.containsKey(name) || GLOBAL_OBJECT.containsKey(name);
        }

        private boolean isSyntheticTopLevelControlFunction() {
            Object debugNode = definition.get("debugNode");
            return debugNode instanceof String text && text.startsWith("TopLevel");
        }

        private Object throwThrownValue(Map<String, Object> astNode, Map<String, Object> env) {
            throw new ThrownValue(evalNode(astNode.get("argument"), env));
        }

        private void addSpreadValues(List<Object> target, Object spreadValue) {
            if (spreadValue == null) {
                return;
            }
            if (spreadValue instanceof Collection<?> collection) {
                target.addAll(collection);
                return;
            }
            if (spreadValue instanceof JavaEsmSetObject setObject) {
                target.addAll(setObject.values());
                return;
            }
            if (spreadValue.getClass().isArray()) {
                int length = Array.getLength(spreadValue);
                for (int i = 0; i < length; i++) {
                    target.add(Array.get(spreadValue, i));
                }
                return;
            }
            throw new IllegalArgumentException(
                    "Spread element expects an array-like value; got=" + summarizeRuntimeValue(spreadValue));
        }

        private Object resolveIdentifier(String name, Map<String, Object> env) {
            Object lexicalValue = resolveRawLexicalValue(name, env);
            if (lexicalValue != UNRESOLVED_MODULE_REF) {
                Object value = lexicalValue;
                if (value instanceof Map<?, ?> descriptorMap) {
                    Object refName = safeMapLookup(descriptorMap, "__qin_ref_name");
                    if (refName != null) {
                        return resolveRuntimeReference(refName, value);
                    }
                }
                return unwrapRuntimeReferenceValue(value);
            }
            Object global = __qin_global__(name);
            if (global != null || "undefined".equals(name)) {
                return unwrapRuntimeReferenceValue(global);
            }
            return null;
        }

        private Object resolveThis(Map<String, Object> env) {
            Object lexicalValue = resolveRawLexicalValue("this", env);
            return lexicalValue == UNRESOLVED_MODULE_REF ? GLOBAL_OBJECT : lexicalValue;
        }

        private Object resolveClosureValue(String name) {
            Object value = resolveRawLexicalValue(name, closure);
            if (value == UNRESOLVED_MODULE_REF) {
                return null;
            }
            if (value instanceof Map<?, ?> descriptorMap) {
                Object refName = safeMapLookup(descriptorMap, "__qin_ref_name");
                if (refName != null) {
                    return resolveRuntimeReference(refName, value);
                }
            }
            return value;
        }

        @SuppressWarnings("unchecked")
        private Object resolveRawLexicalValue(String name, Map<String, Object> env) {
            Map<String, Object> current = env;
            int depth = 0;
            while (current != null && depth++ < MAX_LEXICAL_ENV_CHAIN_DEPTH) {
                Object value = current.get(name);
                if (value != null || current.containsKey(name)) {
                    return value;
                }
                Object parent = current.get(PARENT_CLOSURE_KEY);
                current = parent instanceof Map<?, ?> rawParent ? (Map<String, Object>) rawParent : null;
            }
            return UNRESOLVED_MODULE_REF;
        }

        @SuppressWarnings("unchecked")
        private boolean assignOuterLexicalBinding(String name, Object value, Map<String, Object> env) {
            Object parent = env.get(PARENT_CLOSURE_KEY);
            Map<String, Object> current = parent instanceof Map<?, ?> rawParent ? (Map<String, Object>) rawParent : closure;
            int depth = 0;
            while (current != null && depth++ < MAX_LEXICAL_ENV_CHAIN_DEPTH) {
                if (current.containsKey(name) && !LOCAL_BINDINGS_KEY.equals(name) && !PARENT_CLOSURE_KEY.equals(name)) {
                    current.put(name, value);
                    return true;
                }
                parent = current.get(PARENT_CLOSURE_KEY);
                current = parent instanceof Map<?, ?> rawParent ? (Map<String, Object>) rawParent : null;
            }
            return false;
        }

        private Object resolveRuntimeReference(Object refName, Object fallback) {
            if (fallback instanceof Map<?, ?> descriptorMap) {
                Object scopedRef = descriptorMap.get("__qin_ref");
                if (scopedRef instanceof ModuleFieldRef moduleFieldRef) {
                    return unwrapRuntimeReferenceValue(moduleFieldRef.get());
                }
                ModuleFieldRef serializedRef = moduleFieldRefFromDescriptor(descriptorMap, moduleLoader);
                if (serializedRef != null) {
                    return unwrapRuntimeReferenceValue(serializedRef.get());
                }
            }
            Object moduleRef = resolveModuleReference(refName, moduleLoader);
            if (moduleRef != UNRESOLVED_MODULE_REF) {
                return unwrapRuntimeReferenceValue(moduleRef);
            }
            Object global = __qin_global__(refName);
            return global == null ? fallback : unwrapRuntimeReferenceValue(global);
        }

        private Object unwrapRuntimeReferenceValue(Object value) {
            if (value instanceof ExportSlot) {
                return __qin_export_get__(value);
            }
            return value;
        }

        private String extractPropertyName(Object propertyNode) {
            if (propertyNode instanceof Map<?, ?> rawMap) {
                Map<String, Object> map = castMap(rawMap);
                String type = String.valueOf(map.get("type"));
                if ("Identifier".equals(type)) {
                    return String.valueOf(map.get("name"));
                }
                if ("Literal".equals(type)) {
                    return String.valueOf(map.get("value"));
                }
            }
            return String.valueOf(propertyNode);
        }

        private Object literalValue(Map<String, Object> astNode) {
            Object value = astNode.get("value");
            if (value instanceof String text && looksQuotedStringLiteral(text)) {
                return decodeQuotedStringLiteral(text);
            }
            // ASTs reconstructed from JSON can contain integral Java wrappers.
            // Qin number literals have the same double representation as compiled code.
            if (value instanceof Byte || value instanceof Short || value instanceof Integer
                    || value instanceof Long || value instanceof Float) {
                return ((Number) value).doubleValue();
            }
            Object raw = astNode.get("raw");
            Object regex = astNode.get("regex");
            if (regex != null && raw instanceof String rawText) {
                JavaEsmRegExp regexp = regexLiteral(rawText);
                if (regexp != null) {
                    return regexp;
                }
            }
            if (raw instanceof String rawText && looksQuotedStringLiteral(rawText)) {
                return decodeQuotedStringLiteral(rawText);
            }
            return value;
        }

        private JavaEsmRegExp regexLiteral(String rawText) {
            if (rawText == null || rawText.length() < 2 || rawText.charAt(0) != '/') {
                return null;
            }
            int endSlash = rawText.lastIndexOf('/');
            if (endSlash <= 0) {
                return null;
            }
            String flags = rawText.substring(endSlash + 1);
            if (!flags.chars().allMatch(Character::isLetter)) {
                return null;
            }
            return new JavaEsmRegExp(rawText.substring(1, endSlash), flags);
        }

        private boolean looksQuotedStringLiteral(String text) {
            return text.length() >= 2
                    && ((text.charAt(0) == '"' && text.charAt(text.length() - 1) == '"')
                    || (text.charAt(0) == '\'' && text.charAt(text.length() - 1) == '\''));
        }

        private String decodeQuotedStringLiteral(String literalText) {
            StringBuilder builder = new StringBuilder(Math.max(0, literalText.length() - 2));
            char quote = literalText.charAt(0);
            for (int i = 1; i < literalText.length() - 1; i++) {
                char ch = literalText.charAt(i);
                if (ch != '\\') {
                    builder.append(ch);
                    continue;
                }
                if (i + 1 >= literalText.length() - 1) {
                    builder.append('\\');
                    break;
                }
                char escaped = literalText.charAt(++i);
                switch (escaped) {
                    case '\\' -> builder.append('\\');
                    case '\'' -> builder.append('\'');
                    case '"' -> builder.append('"');
                    case 'n' -> builder.append('\n');
                    case 'r' -> builder.append('\r');
                    case 't' -> builder.append('\t');
                    case 'b' -> builder.append('\b');
                    case 'f' -> builder.append('\f');
                    case '/' -> builder.append('/');
                    case 'u' -> {
                        if (i + 4 < literalText.length() - 1) {
                            String hex = literalText.substring(i + 1, i + 5);
                            try {
                                builder.append((char) Integer.parseInt(hex, 16));
                                i += 4;
                            } catch (NumberFormatException error) {
                                builder.append("\\u").append(hex);
                                i += 4;
                            }
                        } else {
                            builder.append("\\u");
                        }
                    }
                    default -> builder.append(escaped);
                }
            }
            if (quote == '\'' || quote == '"') {
                return builder.toString();
            }
            return literalText;
        }

        private static Map<?, ?> asMap(Object value) {
            if (value instanceof Map<?, ?> map) {
                return map;
            }
            throw new IllegalArgumentException("Expected map node, got: " + simpleName(value));
        }

        private static List<?> asList(Object value) {
            if (value instanceof List<?> list) {
                return list;
            }
            throw new IllegalArgumentException("Expected list node, got: " + simpleName(value));
        }
    }

    /**
     * ConcurrentHashMap rejects null values, but JS globals may legitimately be
     * bound to undefined/null during module initialization.
     */
    private static Object resolveModuleReference(Object name) {
        List<ModuleFieldRef> refs = MODULE_REFS.get(String.valueOf(name));
        if (refs == null || refs.isEmpty()) {
            return UNRESOLVED_MODULE_REF;
        }
        synchronized (refs) {
            for (int index = refs.size() - 1; index >= 0; index--) {
                ModuleFieldRef ref = refs.get(index);
                if (ref.initialized()) {
                    return ref.get();
                }
            }
        }
        return UNRESOLVED_MODULE_REF;
    }

    private static Object resolveModuleReference(Object name, ClassLoader moduleLoader) {
        List<ModuleFieldRef> refs = MODULE_REFS.get(String.valueOf(name));
        if (refs != null) {
            synchronized (refs) {
                for (ModuleFieldRef ref : refs) {
                    if (ref.ownerClass().getClassLoader() == moduleLoader && ref.initialized()) {
                        return ref.get();
                    }
                }
            }
        }
        return UNRESOLVED_MODULE_REF;
    }

    private static boolean assignModuleReference(String name, Object value, ClassLoader moduleLoader) {
        List<ModuleFieldRef> refs = MODULE_REFS.get(String.valueOf(name));
        if (refs == null || refs.isEmpty()) {
            return false;
        }
        boolean assigned = false;
        synchronized (refs) {
            for (ModuleFieldRef ref : refs) {
                if (ref.ownerClass().getClassLoader() == moduleLoader && ref.initialized()) {
                    ref.set(value);
                    assigned = true;
                }
            }
        }
        return assigned;
    }

    private static final class ModuleFieldRef {
        private final Field field;
        private volatile boolean initialized;

        private ModuleFieldRef(Class<?> ownerClass, String fieldName) {
            try {
                this.field = ownerClass.getDeclaredField(fieldName);
                this.field.setAccessible(true);
            } catch (NoSuchFieldException error) {
                throw new IllegalArgumentException(
                        "Unknown Qin module field: " + ownerClass.getName() + "." + fieldName,
                        error);
            }
        }

        private Class<?> ownerClass() {
            return field.getDeclaringClass();
        }

        private String fieldName() {
            return field.getName();
        }

        private boolean initialized() {
            return initialized;
        }

        private void markInitialized() {
            initialized = true;
        }

        private Object get() {
            return readField();
        }

        private Object readField() {
            try {
                return field.get(null);
            } catch (IllegalAccessException error) {
                throw new IllegalStateException(
                        "Cannot read Qin module field: " + field.getDeclaringClass().getName() + "." + field.getName(),
                        error);
            }
        }

        private void set(Object value) {
            try {
                field.set(null, value);
                initialized = true;
            } catch (IllegalAccessException error) {
                throw new IllegalStateException(
                        "Cannot write Qin module field: " + field.getDeclaringClass().getName() + "." + field.getName(),
                        error);
            }
        }
    }

    private static ModuleFieldRef moduleFieldRefFromDescriptor(Map<?, ?> descriptorMap, ClassLoader moduleLoader) {
        if (descriptorMap.get("__qin_ref") instanceof ModuleFieldRef ref) {
            return ref;
        }
        Object ownerName = descriptorMap.get("__qin_ref_owner");
        Object fieldName = descriptorMap.get("__qin_ref_field");
        if (ownerName == null || fieldName == null) {
            return null;
        }
        String owner = String.valueOf(ownerName);
        String field = String.valueOf(fieldName);
        List<ModuleFieldRef> refs = MODULE_REFS_BY_SERIALIZED_FIELD.get(new SerializedModuleFieldKey(owner, field));
        if (refs != null) {
            synchronized (refs) {
                for (ModuleFieldRef ref : refs) {
                    if (ref.ownerClass().getClassLoader() == moduleLoader) {
                        return ref;
                    }
                }
            }
        }
        try {
            Class<?> ownerClass = Class.forName(owner, false, moduleLoader);
            return new ModuleFieldRef(ownerClass, field);
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException("Unknown Qin module class in runtime reference: " + ownerName, error);
        }
    }

    private record ModuleFieldKey(Class<?> ownerClass, String fieldName) {
    }

    private record SerializedModuleFieldKey(String ownerClassName, String fieldName) {
    }

    private static final class NullFriendlyConcurrentMap extends AbstractMap<String, Object> {
        private static final Object NULL_SENTINEL = new Object();

        private final ConcurrentHashMap<String, Object> delegate = new ConcurrentHashMap<>();

        @Override
        public Object put(String key, Object value) {
            Object previous = delegate.put(key, encode(value));
            return decode(previous);
        }

        @Override
        public Object get(Object key) {
            return decode(delegate.get(key));
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public Object remove(Object key) {
            return decode(delegate.remove(key));
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public Collection<Object> values() {
            List<Object> values = new ArrayList<>(delegate.size());
            for (Object value : delegate.values()) {
                values.add(decode(value));
            }
            return Collections.unmodifiableList(values);
        }

        @Override
        public Set<Entry<String, Object>> entrySet() {
            return Collections.unmodifiableSet(new AbstractSet<>() {
                @Override
                public Iterator<Entry<String, Object>> iterator() {
                    Iterator<Entry<String, Object>> iterator = delegate.entrySet().iterator();
                    return new Iterator<>() {
                        @Override
                        public boolean hasNext() {
                            return iterator.hasNext();
                        }

                        @Override
                        public Entry<String, Object> next() {
                            Entry<String, Object> entry = iterator.next();
                            return new AbstractMap.SimpleEntry<>(entry.getKey(), decode(entry.getValue()));
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            });
        }

        private static Object encode(Object value) {
            return value == null ? NULL_SENTINEL : value;
        }

        private static Object decode(Object value) {
            return value == NULL_SENTINEL ? null : value;
        }
    }
}
