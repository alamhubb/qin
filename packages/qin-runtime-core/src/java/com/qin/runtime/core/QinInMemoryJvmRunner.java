package com.qin.runtime.core;

import com.qin.lang.pipeline.cfa.QinCfaCompileRequest;
import com.qin.lang.pipeline.cfa.QinCfaCompileResult;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassCompileResult;
import com.qin.lang.pipeline.cfa.QinCfaModuleClassFile;
import com.qin.lang.pipeline.cfa.QinCfaJvmClassFileBackend;
import com.qin.lang.pipeline.cfa.QinCfaPipeline;
import com.qin.lang.pipeline.cfa.QinSlimeCfaCompiler;
import com.qin.lang.backend.js.QinJsBackend;
import com.qin.lang.backend.jvm.QinJvmDeclarationClassEmitter;
import com.qin.lang.frontend.adapter.QinFrontendLowerer;
import com.qin.lang.frontend.adapter.QinIrLowerer;
import com.qin.lang.ir.QinIrArrayLiteral;
import com.qin.lang.ir.QinIrBooleanLiteral;
import com.qin.lang.ir.QinBuiltinRegistry;
import com.qin.lang.ir.QinIrClassDeclaration;
import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrFunctionLiteral;
import com.qin.lang.ir.QinIrFunctionModelArtifact;
import com.qin.lang.ir.QinIrNullLiteral;
import com.qin.lang.ir.QinIrNumberLiteral;
import com.qin.lang.ir.QinIrObjectLiteral;
import com.qin.lang.ir.QinIrObjectProperty;
import com.qin.lang.ir.QinIrStringLiteral;
import com.qin.lang.ir.QinJavaSdkAliasSupport;
import com.qin.lang.runtime.JavaEsmArray;
import com.qin.lang.runtime.JavaEsmGlobal;
import com.qin.lang.runtime.JavaEsmNumber;
import com.qin.lang.runtime.QinFunctionModelRegistry;
import com.qin.lang.module.resolver.QinModuleGraphBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Compiles Qin source to JVM bytecode and executes the generated run() method in-memory.
 */
public final class QinInMemoryJvmRunner {
    private static final long DEFAULT_JS_RUN_STACK_BYTES = 32L * 1024L * 1024L;
    private static final long DEFAULT_JS_RUN_TIMEOUT_MS = 30_000L;
    private static final int MODULE_CLASS_DISK_CACHE_VERSION = 14;
    private static final String MODULE_CLASS_TOOLCHAIN_FINGERPRINT = moduleClassToolchainFingerprint();

    private final QinCfaPipeline cfaPipeline;
    private final ClassLoader runtimeParent;
    private final QinCompileSnapshotWriter snapshotWriter;
    private final Map<String, CachedModuleClassCompileResult> moduleClassCompileCache = new ConcurrentHashMap<>();
    private final Map<String, ModuleClassRuntimeSession> moduleClassRuntimeSessionCache = new ConcurrentHashMap<>();

    public QinInMemoryJvmRunner() {
        this(new QinSlimeCfaCompiler());
    }

    public QinInMemoryJvmRunner(QinCfaPipeline cfaPipeline) {
        this(cfaPipeline, QinInMemoryJvmRunner.class.getClassLoader());
    }

    QinInMemoryJvmRunner(QinCfaPipeline cfaPipeline, ClassLoader runtimeParent) {
        this.cfaPipeline = cfaPipeline;
        this.runtimeParent = Objects.requireNonNull(runtimeParent);
        this.snapshotWriter = new QinCompileSnapshotWriter();
    }

    public Object compileAndRun(Path sourceFile, String className) throws Exception {
        Path projectRoot = sourceFile.getParent() == null
                ? Path.of("").toAbsolutePath().normalize()
                : sourceFile.getParent().toAbsolutePath().normalize();
        return compileAndRun(sourceFile, projectRoot, className);
    }

    public Object compileAndRun(Path sourceFile, Path projectRoot, String className) throws Exception {
        long startNanos = System.nanoTime();
        sourceFile = requireFile(sourceFile);
        String source = Files.readString(sourceFile, StandardCharsets.UTF_8);
        Path normalizedProjectRoot = projectRoot == null
                ? (sourceFile.getParent() == null
                ? Path.of("").toAbsolutePath().normalize()
                : sourceFile.getParent().toAbsolutePath().normalize())
                : projectRoot.toAbsolutePath().normalize();
        logPhase("compile start", startNanos, sourceFile.toAbsolutePath().toString());
        QinCfaCompileResult compileResult = cfaPipeline.compile(
                QinCfaCompileRequest.forJvm(sourceFile, normalizedProjectRoot, className));
        logPhase("compile done", startNanos, className);
        byte[] classBytes = compileResult.classBytes();
        if (classBytes == null || classBytes.length == 0) {
            throw new IllegalStateException("CFA compiler returned empty class bytes");
        }
        snapshotWriter.writeSnapshot(
                sourceFile,
                source,
                compileResult.linkedSource().source(),
                compileResult.astText(),
                compileResult.irBeforeLowering(),
                compileResult.loweredProgram(),
                compileResult.cfaProgram(),
                className,
                classBytes);
        logPhase("snapshot done", startNanos, className);
        ByteArrayClassLoader classLoader = new ByteArrayClassLoader(getClass().getClassLoader());
        Map<String, byte[]> declarationClassBytes = compileDeclarationClassBytes(compileResult);
        Map<String, Class<?>> declarationClasses = classLoader.defineAll(declarationClassBytes);
        bindDeclarationClasses(declarationClasses);
        Class<?> generatedClass = classLoader.define(className, classBytes);
        registerFunctionModelArtifacts(compileResult.loweredProgram().functionModelArtifacts(), classLoader);
        logPhase("run start", startNanos, className);
        Object result = invokeRunWithRuntimeStack(generatedClass, className);
        logPhase("run done", startNanos, className);
        return result;
    }

    public Object compileAndRunModuleClasses(Path sourceFile, Path projectRoot, String className) throws Exception {
        return compileAndRunModuleClasses(sourceFile, projectRoot, className, "");
    }

    public Object compileAndRunModuleClasses(
            Path sourceFile,
            Path projectRoot,
            String className,
            String cacheSalt) throws Exception {
        return compileAndRunModuleClasses(sourceFile, projectRoot, className, cacheSalt, null);
    }

    public Object compileAndRunModuleClasses(
            Path sourceFile,
            Path projectRoot,
            String className,
            String cacheSalt,
            Path cacheRoot) throws Exception {
        return compileAndRunModuleClasses(sourceFile, projectRoot, className, cacheSalt, cacheRoot, null);
    }

    public Object compileAndRunModuleClasses(
            Path sourceFile,
            Path projectRoot,
            String className,
            String cacheSalt,
            Path cacheRoot,
            String stableCacheIdentity) throws Exception {
        long startNanos = System.nanoTime();
        sourceFile = requireFile(sourceFile);
        Path normalizedProjectRoot = projectRoot == null
                ? (sourceFile.getParent() == null
                ? Path.of("").toAbsolutePath().normalize()
                : sourceFile.getParent().toAbsolutePath().normalize())
                : projectRoot.toAbsolutePath().normalize();
        Path normalizedCacheRoot = cacheRoot == null
                ? normalizedProjectRoot
                : cacheRoot.toAbsolutePath().normalize();
        if (!(cfaPipeline instanceof QinSlimeCfaCompiler compiler)) {
            throw new IllegalStateException("Module-class execution requires QinSlimeCfaCompiler");
        }

        String source = moduleGraphFingerprint(sourceFile, normalizedProjectRoot);
        String cacheKey = moduleClassCacheKey(
                sourceFile,
                normalizedProjectRoot,
                className,
                source,
                cacheSalt,
                stableCacheIdentity);
        CachedModuleClassCompileResult compileResult = moduleClassCompileCache.get(cacheKey);
        if (compileResult != null) {
            logPhase("module-class compile cache hit", startNanos, className);
            return runCachedModuleClasses(cacheKey, compileResult, startNanos);
        }

        CachedModuleClassCompileResult diskCached = readModuleClassDiskCache(normalizedCacheRoot, cacheKey);
        if (diskCached != null) {
            moduleClassCompileCache.putIfAbsent(cacheKey, diskCached);
            dumpModuleClassCompileResultIfRequested(diskCached);
            logPhase("module-class disk cache hit", startNanos, className);
            return runCachedModuleClasses(cacheKey, diskCached, startNanos);
        }

        logPhase("module-class compile start", startNanos, sourceFile.toAbsolutePath().toString());
        QinCfaModuleClassCompileResult compiled = compiler.compileModuleClasses(
                QinCfaCompileRequest.forJvm(sourceFile, normalizedProjectRoot, className));
        CachedModuleClassCompileResult compact = toCachedModuleClassCompileResult(compiled);
        compiled = null;
        CachedModuleClassCompileResult existing = moduleClassCompileCache.putIfAbsent(cacheKey, compact);
        compileResult = existing == null ? compact : existing;
        dumpModuleClassCompileResultIfRequested(compileResult);
        logPhase("module-class compile done", startNanos, className);
        writeModuleClassDiskCache(normalizedCacheRoot, cacheKey, compileResult);
        return runCachedModuleClasses(cacheKey, compileResult, startNanos);
    }

    private void dumpModuleClassCompileResultIfRequested(CachedModuleClassCompileResult compileResult) {
        String dumpDir = System.getProperty("qin.moduleClass.dumpDir");
        if (dumpDir == null || dumpDir.isBlank()) {
            return;
        }
        Path root = Path.of(dumpDir).toAbsolutePath().normalize();
        try {
            if (compileResult.initializerClass != null) {
                dumpModuleClassFile(root, compileResult.initializerClass);
            }
            for (CachedModuleClassFile moduleClass : compileResult.moduleClasses) {
                dumpModuleClassFile(root, moduleClass);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to dump module classes to " + root, ex);
        }
    }

    private void dumpModuleClassFile(Path root, CachedModuleClassFile moduleClass) throws IOException {
        if (moduleClass.classBytes == null || moduleClass.classBytes.length == 0) {
            return;
        }
        Path classFile = root.resolve(moduleClass.className.replace('.', '/') + ".class");
        Files.createDirectories(classFile.getParent());
        Files.write(classFile, moduleClass.classBytes);
        for (Map.Entry<String, byte[]> entry : moduleClass.declarationClassBytes.entrySet()) {
            byte[] declarationBytes = entry.getValue();
            if (declarationBytes == null || declarationBytes.length == 0) {
                continue;
            }
            Path declarationFile = root.resolve(entry.getKey().replace('.', '/') + ".class");
            Files.createDirectories(declarationFile.getParent());
            Files.write(declarationFile, declarationBytes);
        }
    }

    private Object runCachedModuleClasses(
            String cacheKey,
            CachedModuleClassCompileResult compileResult,
            long startNanos) throws Exception {
        ModuleClassRuntimeSession session = moduleClassRuntimeSessionCache.computeIfAbsent(
                cacheKey,
                ignored -> new ModuleClassRuntimeSession(compileResult));
        return session.run(startNanos);
    }

    private Object runCachedModuleClass(
            ByteArrayClassLoader classLoader,
            CachedModuleClassFile moduleClassFile,
            long startNanos,
            boolean traceModules) throws Exception {
        bindDeclarationClasses(classLoader.defineAll(moduleClassFile.declarationClassBytes));
        registerFunctionModelArtifacts(moduleClassFile.functionModels, classLoader);
        Class<?> moduleClass = classLoader.define(moduleClassFile.className, moduleClassFile.classBytes);
        if (traceModules) {
            logPhase("module-class run start", startNanos, moduleClassDetail(moduleClassFile));
        }
        Object result = invokeRunWithRuntimeStack(moduleClass, moduleClassFile.className);
        if (traceModules) {
            logPhase("module-class run done", startNanos, moduleClassDetail(moduleClassFile));
        }
        return result;
    }

    private CachedModuleClassCompileResult toCachedModuleClassCompileResult(
            QinCfaModuleClassCompileResult compileResult) {
        Map<String, QinIrClassDeclaration> declarationIndex = collectModuleDeclarationIndex(compileResult);
        CachedModuleClassFile initializerClass = compileResult.initializerClass() == null
                ? null
                : toCachedModuleClassFile(compileResult.initializerClass(), declarationIndex);
        List<CachedModuleClassFile> moduleClasses = new ArrayList<>();
        for (QinCfaModuleClassFile moduleClassFile : compileResult.moduleClasses()) {
            moduleClasses.add(toCachedModuleClassFile(moduleClassFile, declarationIndex,
                    !compileResult.isRuntimeModule(moduleClassFile)));
        }
        return new CachedModuleClassCompileResult(
                MODULE_CLASS_DISK_CACHE_VERSION,
                compileResult.sourceFile(),
                initializerClass,
                moduleClasses);
    }

    private CachedModuleClassFile toCachedModuleClassFile(QinCfaModuleClassFile moduleClassFile) {
        return toCachedModuleClassFile(moduleClassFile, Map.of());
    }

    private CachedModuleClassFile toCachedModuleClassFile(
            QinCfaModuleClassFile moduleClassFile,
            Map<String, QinIrClassDeclaration> declarationIndex) {
        return toCachedModuleClassFile(moduleClassFile, declarationIndex, false);
    }

    private CachedModuleClassFile toCachedModuleClassFile(
            QinCfaModuleClassFile moduleClassFile,
            Map<String, QinIrClassDeclaration> declarationIndex,
            boolean typeOnly) {
        return new CachedModuleClassFile(
                moduleClassFile.sourceFile(),
                moduleClassFile.moduleIndex(),
                moduleClassFile.className(),
                moduleClassFile.classBytes(),
                compileDeclarationClassBytes(moduleClassFile, declarationIndex),
                functionModelArtifacts(moduleClassFile.loweredProgram().functionModelArtifacts()),
                typeOnly);
    }

    private Map<String, Map<String, Object>> functionModelArtifacts(List<QinIrFunctionModelArtifact> artifacts) {
        if (artifacts.isEmpty()) {
            return Map.of();
        }
        Map<String, Map<String, Object>> models = new LinkedHashMap<>();
        for (QinIrFunctionModelArtifact artifact : artifacts) {
            models.put(artifact.id(), toRuntimeMap(artifact.ast()));
        }
        return models;
    }

    private void bindDeclarationClasses(Map<String, Class<?>> declarationClasses) {
        for (Map.Entry<String, Class<?>> entry : declarationClasses.entrySet()) {
            Class<?> declarationClass = entry.getValue();
            JavaEsmGlobal.__qin_bind_global__(declarationClass.getSimpleName(), declarationClass);
            JavaEsmGlobal.__qin_bind_global__(entry.getKey(), declarationClass);
        }
    }

    private Map<String, byte[]> compileDeclarationClassBytes(QinCfaCompileResult compileResult) {
        if (compileResult.loweredProgram().classDeclarations().isEmpty()) {
            return Map.of();
        }
        return new QinJvmDeclarationClassEmitter().compileAllClasses(compileResult.loweredProgram());
    }

    private void bindModuleDeclarationClasses(
            ByteArrayClassLoader classLoader,
            QinCfaModuleClassCompileResult compileResult) {
        Map<String, QinIrClassDeclaration> declarationIndex = collectModuleDeclarationIndex(compileResult);
        QinCfaModuleClassFile initializerClassFile = compileResult.initializerClass();
        if (initializerClassFile != null) {
            bindDeclarationClasses(classLoader.defineAll(compileDeclarationClassBytes(
                    initializerClassFile,
                    declarationIndex)));
        }
        for (QinCfaModuleClassFile moduleClassFile : compileResult.moduleClasses()) {
            bindDeclarationClasses(classLoader.defineAll(compileDeclarationClassBytes(
                    moduleClassFile,
                    declarationIndex)));
        }
    }

    private Map<String, byte[]> compileDeclarationClassBytes(QinCfaModuleClassFile moduleClassFile) {
        return compileDeclarationClassBytes(moduleClassFile, Map.of());
    }

    private Map<String, byte[]> compileDeclarationClassBytes(
            QinCfaModuleClassFile moduleClassFile,
            Map<String, QinIrClassDeclaration> declarationIndex) {
        if (moduleClassFile.loweredProgram().classDeclarations().isEmpty()) {
            return Map.of();
        }
        return new QinJvmDeclarationClassEmitter().compileAllClassesWithResolvedIndex(
                moduleClassFile.loweredProgram(),
                declarationIndex,
                moduleClassFile.moduleIndex() < 0 ? "" : "__qesm_m" + moduleClassFile.moduleIndex() + "_e_");
    }

    private Map<String, QinIrClassDeclaration> collectModuleDeclarationIndex(
            QinCfaModuleClassCompileResult compileResult) {
        if (compileResult == null) {
            return Map.of();
        }
        Map<String, QinIrClassDeclaration> index = new LinkedHashMap<>();
        if (compileResult.initializerClass() != null) {
            addDeclarationClasses(index, compileResult.initializerClass());
        }
        for (QinCfaModuleClassFile moduleClassFile : compileResult.moduleClasses()) {
            addDeclarationClasses(index, moduleClassFile);
        }
        return index.isEmpty() ? Map.of() : Map.copyOf(new QinJvmDeclarationClassEmitter().completeDeclarationIndex(index));
    }

    private void addDeclarationClasses(
            Map<String, QinIrClassDeclaration> index,
            QinCfaModuleClassFile moduleClassFile) {
        if (moduleClassFile == null || moduleClassFile.loweredProgram().classDeclarations().isEmpty()) {
            return;
        }
        for (QinIrClassDeclaration declaration : moduleClassFile.loweredProgram().classDeclarations()) {
            String binaryName = declaration.binaryName();
            if (binaryName == null || binaryName.isBlank()) {
                continue;
            }
            putModuleDeclarationIndex(index, binaryName, declaration);
            String simpleName = declaration.simpleName();
            if (simpleName != null && !simpleName.isBlank()) {
                putModuleDeclarationIndex(index, simpleName, declaration);
            }
        }
    }

    private static void putModuleDeclarationIndex(
            Map<String, QinIrClassDeclaration> index,
            String key,
            QinIrClassDeclaration declaration) {
        if (index == null || key == null || key.isBlank() || declaration == null) {
            return;
        }
        QinIrClassDeclaration selected = chooseModuleDeclarationIndexValue(index.get(key), declaration);
        if (selected != null) {
            index.put(key, selected);
        }
    }

    static QinIrClassDeclaration chooseModuleDeclarationIndexValue(
            QinIrClassDeclaration existing,
            QinIrClassDeclaration candidate) {
        if (candidate == null) {
            return existing;
        }
        if (existing == null) {
            return candidate;
        }
        if (Objects.equals(existing.binaryName(), candidate.binaryName())) {
            int existingConstructorCount = declarationConstructorCount(existing);
            int candidateConstructorCount = declarationConstructorCount(candidate);
            if (candidateConstructorCount > 0 && existingConstructorCount == 0) {
                return candidate;
            }
            if (existingConstructorCount > 0 && candidateConstructorCount == 0) {
                return existing;
            }
            if (declarationCompletenessScore(candidate) > declarationCompletenessScore(existing)) {
                return candidate;
            }
        }
        return existing;
    }

    private static int declarationCompletenessScore(QinIrClassDeclaration declaration) {
        if (declaration == null) {
            return 0;
        }
        int constructorCount = declarationConstructorCount(declaration);
        return declaration.fields().size()
                + declaration.methods().size() * 4
                + constructorCount * 8
                + declaration.staticInitializers().size();
    }

    private static int declarationConstructorCount(QinIrClassDeclaration declaration) {
        if (declaration == null) {
            return 0;
        }
        int constructorCount = 0;
        for (var method : declaration.methods()) {
            if ("constructor".equals(method.name())) {
                constructorCount++;
            }
        }
        return constructorCount;
    }

    private Object invokeRunWithRuntimeStack(Class<?> generatedClass, String className) throws Exception {
        long stackBytes = Long.getLong("qin.runtime.jsRunStackBytes", DEFAULT_JS_RUN_STACK_BYTES);
        long timeoutMs = Long.getLong("qin.runtime.jsRunTimeoutMs", DEFAULT_JS_RUN_TIMEOUT_MS);
        long interpretedCallLimit = Long.getLong("qin.runtime.interpretedCallCountLimit", 0L);
        if (stackBytes <= 0) {
            Thread thread = Thread.currentThread();
            ClassLoader previousLoader = thread.getContextClassLoader();
            try {
                thread.setContextClassLoader(generatedClass.getClassLoader());
                return generatedClass.getMethod("run").invoke(null);
            } finally {
                thread.setContextClassLoader(previousLoader);
            }
        }
        Object[] result = new Object[1];
        Throwable[] failure = new Throwable[1];
        Thread runThread = new Thread(
                null,
                () -> {
                    try {
                        if (interpretedCallLimit > 0L) {
                            JavaEsmGlobal.setInterpretedCallCountLimit(interpretedCallLimit);
                        }
                        result[0] = generatedClass.getMethod("run").invoke(null);
                    } catch (Throwable error) {
                        failure[0] = error;
                    } finally {
                        if (interpretedCallLimit > 0L) {
                            JavaEsmGlobal.clearInterpretedCallCountLimit();
                        }
                    }
                },
                "qin-js-runtime-" + className,
                stackBytes);
        runThread.setDaemon(true);
        runThread.setContextClassLoader(generatedClass.getClassLoader());
        runThread.start();
        if (timeoutMs > 0) {
            runThread.join(timeoutMs);
            if (runThread.isAlive()) {
                StringBuilder trace = new StringBuilder();
                trace.append("Qin runtime execution timed out after ")
                        .append(timeoutMs)
                        .append("ms while running ")
                        .append(className)
                        .append(System.lineSeparator());
                for (StackTraceElement frame : runThread.getStackTrace()) {
                    trace.append("  at ").append(frame).append(System.lineSeparator());
                }
                runThread.interrupt();
                throw new IllegalStateException(trace.toString());
            }
        } else {
            runThread.join();
        }
        if (failure[0] == null) {
            return result[0];
        }
        if (failure[0] instanceof Exception exception) {
            throw exception;
        }
        if (failure[0] instanceof Error error) {
            throw error;
        }
        throw new IllegalStateException("Qin runtime execution failed", failure[0]);
    }

    private void registerFunctionModelArtifacts(List<QinIrFunctionModelArtifact> artifacts, ClassLoader moduleLoader) {
        if (artifacts.isEmpty()) {
            return;
        }
        for (QinIrFunctionModelArtifact artifact : artifacts) {
            QinFunctionModelRegistry.register(moduleLoader, artifact.id(), () -> toRuntimeMap(artifact.ast()));
        }
    }

    private void registerFunctionModelArtifacts(Map<String, Map<String, Object>> models, ClassLoader moduleLoader) {
        if (models == null || models.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Map<String, Object>> entry : models.entrySet()) {
            QinFunctionModelRegistry.register(moduleLoader, entry.getKey(), () -> deepCopyRuntimeMap(entry.getValue()));
        }
    }

    private Map<String, Object> toRuntimeMap(QinIrObjectLiteral objectLiteral) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (QinIrObjectProperty property : objectLiteral.properties()) {
            map.put(property.key(), toRuntimeValue(property.value()));
        }
        return map;
    }

    private Object toRuntimeValue(QinIrExpression expression) {
        if (expression instanceof QinIrNullLiteral) {
            return null;
        }
        if (expression instanceof QinIrStringLiteral stringLiteral) {
            return stringLiteral.value();
        }
        if (expression instanceof QinIrNumberLiteral numberLiteral) {
            return numberLiteral.value();
        }
        if (expression instanceof QinIrBooleanLiteral booleanLiteral) {
            return booleanLiteral.value();
        }
        if (expression instanceof QinIrObjectLiteral objectLiteral) {
            return toRuntimeMap(objectLiteral);
        }
        if (expression instanceof QinIrArrayLiteral arrayLiteral) {
            List<Object> values = new ArrayList<>();
            for (QinIrExpression element : arrayLiteral.elements()) {
                values.add(toRuntimeValue(element));
            }
            return values;
        }
        if (expression instanceof QinIrFunctionLiteral) {
            throw new IllegalArgumentException("Function model artifact cannot contain nested QinIrFunctionLiteral");
        }
        throw new IllegalArgumentException(
                "Unsupported function model artifact expression: " + expression.getClass().getName());
    }

    private Map<String, Object> deepCopyRuntimeMap(Map<String, Object> source) {
        Map<String, Object> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            copy.put(entry.getKey(), deepCopyRuntimeValue(entry.getValue()));
        }
        return copy;
    }

    @SuppressWarnings("unchecked")
    private Object deepCopyRuntimeValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> copy = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                copy.put(String.valueOf(entry.getKey()), deepCopyRuntimeValue(entry.getValue()));
            }
            return copy;
        }
        if (value instanceof List<?> list) {
            List<Object> copy = new ArrayList<>();
            for (Object element : list) {
                copy.add(deepCopyRuntimeValue(element));
            }
            return copy;
        }
        return value;
    }

    private void logPhase(String phase, long startNanos, String detail) {
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
        System.out.println("[QinInMemoryJvmRunner] " + phase + " +" + elapsedMs + "ms :: " + detail);
    }

    private static boolean traceModuleClassRuns() {
        return Boolean.getBoolean("qin.moduleClass.trace")
                || "1".equals(System.getenv("QIN_MODULE_CLASS_TRACE"))
                || "true".equalsIgnoreCase(System.getenv("QIN_MODULE_CLASS_TRACE"));
    }

    private String moduleClassDetail(QinCfaModuleClassFile moduleClassFile) {
        return moduleClassFile.className()
                + " [moduleIndex="
                + moduleClassFile.moduleIndex()
                + ", source="
                + moduleClassFile.sourceFile().toAbsolutePath().normalize()
                + "]";
    }

    private String moduleClassDetail(CachedModuleClassFile moduleClassFile) {
        return moduleClassFile.className
                + " [moduleIndex="
                + moduleClassFile.moduleIndex
                + ", source="
                + moduleClassFile.sourceFile
                + "]";
    }

    private String moduleGraphFingerprint(Path entry, Path projectRoot) throws IOException {
        StringBuilder fingerprint = new StringBuilder("qin-module-graph-v1\n");
        for (var module : new QinModuleGraphBuilder(projectRoot, true).build(entry).modules()) {
            Path file = module.file().toAbsolutePath().normalize();
            String identity = file.equals(entry.toAbsolutePath().normalize()) ? "<entry>"
                    : file.startsWith(projectRoot) ? projectRoot.relativize(file).toString() : file.toString();
            fingerprint.append(identity.replace('\\', '/')).append('\n')
                    .append(sha256(module.source())).append('\n');
        }
        return sha256(fingerprint.toString());
    }

    private String moduleClassCacheKey(
            Path sourceFile,
            Path projectRoot,
            String className,
            String source,
            String cacheSalt,
            String stableCacheIdentity) {
        boolean stableIdentity = stableCacheIdentity != null && !stableCacheIdentity.isBlank();
        String sourceIdentity = stableIdentity
                ? "stable\n" + stableCacheIdentity.strip()
                : "path\n"
                + projectRoot.toAbsolutePath().normalize()
                + "\n"
                + sourceFile.toAbsolutePath().normalize();
        return sourceIdentity
                + "\n"
                + (stableIdentity ? "" : className)
                + "\n"
                + (cacheSalt == null ? "" : cacheSalt)
                + "\n"
                + MODULE_CLASS_TOOLCHAIN_FINGERPRINT
                + "\n"
                + moduleClassDynamicSemanticPolicyFingerprint()
                + "\n"
                + sha256(source);
    }

    private static String moduleClassDynamicSemanticPolicyFingerprint() {
        return QinDynamicSemanticPolicyFingerprint.current();
    }

    private CachedModuleClassCompileResult readModuleClassDiskCache(Path projectRoot, String cacheKey) {
        Path cacheFile = moduleClassDiskCacheFile(projectRoot, cacheKey);
        if (!Files.isRegularFile(cacheFile)) {
            return null;
        }
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(cacheFile))) {
            Object value = input.readObject();
            if (value instanceof CachedModuleClassCompileResult cached
                    && cached.version == MODULE_CLASS_DISK_CACHE_VERSION) {
                return cached;
            }
        } catch (IOException | ClassNotFoundException error) {
            System.err.println("[WARN] failed to read Qin module-class disk cache: " + error.getMessage());
        }
        return null;
    }

    private void writeModuleClassDiskCache(
            Path projectRoot,
            String cacheKey,
            CachedModuleClassCompileResult compileResult) {
        Path cacheFile = moduleClassDiskCacheFile(projectRoot, cacheKey);
        Path tempFile = cacheFile.resolveSibling(cacheFile.getFileName() + ".tmp");
        try {
            Files.createDirectories(cacheFile.getParent());
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(tempFile))) {
                output.writeObject(compileResult);
            }
            Files.move(tempFile, cacheFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException error) {
            System.err.println("[WARN] failed to write Qin module-class disk cache: " + error.getMessage());
            try {
                Files.deleteIfExists(tempFile);
            } catch (IOException ignored) {
                // Best effort cleanup only.
            }
        }
    }

    private Path moduleClassDiskCacheFile(Path projectRoot, String cacheKey) {
        return projectRoot.toAbsolutePath().normalize()
                .resolve(".qin")
                .resolve("cache")
                .resolve("jvm-module-classes")
                .resolve(sha256(cacheKey) + ".bin");
    }

    private static String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 is not available", error);
        }
    }

    private static String moduleClassToolchainFingerprint() {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String binaryName : moduleClassToolchainFingerprintClassNames()) {
                updateClassResourceDigest(digest, binaryName);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException("SHA-256 is not available", error);
        }
    }

    static String moduleClassToolchainFingerprintValue() {
        return MODULE_CLASS_TOOLCHAIN_FINGERPRINT;
    }

    static List<String> moduleClassToolchainFingerprintClassNames() {
        return List.of(
                QinInMemoryJvmRunner.class.getName(),
                QinSlimeCfaCompiler.class.getName(),
                "com.qin.lang.pipeline.cfa.QinCfaIrStage",
                "com.qin.lang.sema.esm.QinEsmRuntimeFeatureValidator",
                "com.qin.lang.sema.esm.QinSourceSyntaxValidator",
                "com.qin.lang.sema.esm.QinLexicalBindingScanner",
                QinCfaJvmClassFileBackend.class.getName(),
                QinFrontendLowerer.class.getName(),
                QinIrLowerer.class.getName(),
                "com.qin.lang.frontend.adapter.QinTopLevelIrAssembler",
                "com.qin.lang.frontend.adapter.QinDeclarationIrLowerer",
                "com.qin.lang.frontend.adapter.QinSlimeFrontendAdapter",
                QinIrClassDeclaration.class.getName(),
                "com.qin.lang.ir.QinIrMethodDeclaration",
                "com.qin.lang.ir.QinIrParameter",
                "com.qin.parser.QinParserFacade",
                "com.qin.parser.QinParser",
                "com.qin.parser.QinProgramCstToAst",
                "com.slime.parser.cstToAst.class_.SlimeClassCstToAst",
                QinBuiltinRegistry.class.getName(),
                QinJavaSdkAliasSupport.class.getName(),
                QinJsBackend.class.getName(),
                QinJvmDeclarationClassEmitter.class.getName(),
                JavaEsmGlobal.class.getName(),
                JavaEsmArray.class.getName(),
                JavaEsmNumber.class.getName(),
                "com.qin.lang.runtime.JavaEsmRegExp",
                "com.qin.lang.runtime.JavaEsmString");
    }

    private static void updateClassResourceDigest(MessageDigest digest, Class<?> type) {
        updateClassResourceDigest(digest, type.getName());
    }

    private static void updateClassResourceDigest(MessageDigest digest, String binaryName) {
        digest.update(binaryName.getBytes(StandardCharsets.UTF_8));
        String resourceName = "/" + binaryName.replace('.', '/') + ".class";
        try (InputStream input = QinInMemoryJvmRunner.class.getResourceAsStream(resourceName)) {
            if (input == null) {
                digest.update((byte) 0);
                return;
            }
            digest.update(input.readAllBytes());
        } catch (IOException error) {
            throw new IllegalStateException("Failed to fingerprint class resource: " + binaryName, error);
        }
    }

    static Path requireFile(Path file) {
        if (!Files.exists(file) || !Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Missing file: " + file.toAbsolutePath());
        }
        return file;
    }

    private static final class ByteArrayClassLoader extends ClassLoader {
        private final Map<String, byte[]> pendingClasses = new LinkedHashMap<>();
        private final Map<String, Class<?>> definedClasses = new LinkedHashMap<>();

        private ByteArrayClassLoader(ClassLoader parent) {
            super(parent);
        }

        private Map<String, Class<?>> defineAll(Map<String, byte[]> classes) {
            if (classes == null || classes.isEmpty()) {
                return Map.of();
            }
            pendingClasses.putAll(classes);
            Map<String, Class<?>> defined = new LinkedHashMap<>();
            for (String binaryName : classes.keySet()) {
                defined.put(binaryName, define(binaryName, classes.get(binaryName)));
            }
            return Map.copyOf(defined);
        }

        private Class<?> define(String binaryName, byte[] bytes) {
            Class<?> alreadyDefined = definedClasses.get(binaryName);
            if (alreadyDefined != null) {
                return alreadyDefined;
            }
            pendingClasses.putIfAbsent(binaryName, bytes);
            return definePendingClass(binaryName);
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (pendingClasses.containsKey(name)) {
                return definePendingClass(name);
            }
            Class<?> alreadyDefined = definedClasses.get(name);
            if (alreadyDefined != null) {
                return alreadyDefined;
            }
            return super.findClass(name);
        }

        private Class<?> definePendingClass(String binaryName) {
            Class<?> alreadyDefined = definedClasses.get(binaryName);
            if (alreadyDefined != null) {
                return alreadyDefined;
            }
            byte[] bytes = pendingClasses.remove(binaryName);
            if (bytes == null || bytes.length == 0) {
                throw new IllegalArgumentException("Missing generated class bytes: " + binaryName);
            }
            Class<?> defined = defineClass(binaryName, bytes, 0, bytes.length);
            definedClasses.put(binaryName, defined);
            return defined;
        }
    }

    private static final class CachedModuleClassCompileResult implements Serializable {
        private static final long serialVersionUID = 1L;

        private final int version;
        private final String sourceFile;
        private final CachedModuleClassFile initializerClass;
        private final List<CachedModuleClassFile> moduleClasses;

        private CachedModuleClassCompileResult(
                int version,
                Path sourceFile,
                CachedModuleClassFile initializerClass,
                List<CachedModuleClassFile> moduleClasses) {
            this.version = version;
            this.sourceFile = sourceFile == null ? "" : sourceFile.toAbsolutePath().normalize().toString();
            this.initializerClass = initializerClass;
            this.moduleClasses = List.copyOf(moduleClasses);
        }
    }

    private final class ModuleClassRuntimeSession {
        private final CachedModuleClassCompileResult compileResult;
        private final ByteArrayClassLoader classLoader;
        private boolean dependencyGraphInitialized;

        private ModuleClassRuntimeSession(CachedModuleClassCompileResult compileResult) {
            this.compileResult = compileResult;
            this.classLoader = new ByteArrayClassLoader(runtimeParent);
        }

        private synchronized Object run(long startNanos) throws Exception {
            boolean traceModules = traceModuleClassRuns();
            CachedModuleClassFile entryModuleClass = entryModuleClass();
            Object result = null;

            if (!dependencyGraphInitialized) {
                int dependencyCount = dependencyModuleCount(entryModuleClass);
                logPhase("module-class dependency session start", startNanos, "modules=" + dependencyCount);
                preloadDeclarationClasses();
                if (compileResult.initializerClass != null) {
                    result = runCachedModuleClass(classLoader, compileResult.initializerClass, startNanos, traceModules);
                }
                for (CachedModuleClassFile moduleClassFile : compileResult.moduleClasses) {
                    if (moduleClassFile == entryModuleClass || moduleClassFile.typeOnly) {
                        continue;
                    }
                    result = runCachedModuleClass(classLoader, moduleClassFile, startNanos, traceModules);
                }
                dependencyGraphInitialized = true;
                logPhase("module-class dependency session ready", startNanos, "modules=" + dependencyCount);
            } else {
                logPhase("module-class dependency session hit", startNanos, "modules=0");
            }

            if (entryModuleClass != null) {
                logPhase("module-class run batch start", startNanos, "modules=1");
                result = runCachedModuleClass(classLoader, entryModuleClass, startNanos, traceModules);
                logPhase("module-class run batch done", startNanos, "modules=1");
            }
            return result;
        }

        private void preloadDeclarationClasses() {
            Map<String, byte[]> declarations = new LinkedHashMap<>();
            if (compileResult.initializerClass != null) {
                declarations.putAll(compileResult.initializerClass.declarationClassBytes);
            }
            for (CachedModuleClassFile moduleClassFile : compileResult.moduleClasses) {
                declarations.putAll(moduleClassFile.declarationClassBytes);
            }
            bindDeclarationClasses(classLoader.defineAll(declarations));
        }

        private int dependencyModuleCount(CachedModuleClassFile entryModuleClass) {
            int count = compileResult.initializerClass == null ? 0 : 1;
            for (CachedModuleClassFile moduleClassFile : compileResult.moduleClasses) {
                if (moduleClassFile != entryModuleClass && !moduleClassFile.typeOnly) {
                    count++;
                }
            }
            return count;
        }

        private CachedModuleClassFile entryModuleClass() {
            if (compileResult.moduleClasses.isEmpty()) {
                return null;
            }
            for (int i = compileResult.moduleClasses.size() - 1; i >= 0; i--) {
                CachedModuleClassFile moduleClassFile = compileResult.moduleClasses.get(i);
                if (moduleClassFile.sourceFile.equals(compileResult.sourceFile)) {
                    return moduleClassFile;
                }
            }
            return compileResult.moduleClasses.get(compileResult.moduleClasses.size() - 1);
        }
    }

    private static final class CachedModuleClassFile implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String sourceFile;
        private final int moduleIndex;
        private final String className;
        private final byte[] classBytes;
        private final Map<String, byte[]> declarationClassBytes;
        private final Map<String, Map<String, Object>> functionModels;
        private final boolean typeOnly;

        private CachedModuleClassFile(
                Path sourceFile,
                int moduleIndex,
                String className,
                byte[] classBytes,
                Map<String, byte[]> declarationClassBytes,
                Map<String, Map<String, Object>> functionModels,
                boolean typeOnly) {
            this.sourceFile = sourceFile == null ? "" : sourceFile.toAbsolutePath().normalize().toString();
            this.moduleIndex = moduleIndex;
            this.className = className;
            this.classBytes = classBytes == null ? null : classBytes.clone();
            this.declarationClassBytes = Map.copyOf(declarationClassBytes);
            this.functionModels = Map.copyOf(functionModels);
            this.typeOnly = typeOnly;
        }
    }
}
