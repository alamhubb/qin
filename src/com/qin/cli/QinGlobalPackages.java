package com.qin.cli;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.qin.constants.QinConstants;

import java.io.IOException;
import java.lang.module.ModuleDescriptor.Version;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipFile;

/** Per-user registry for JVM packages explicitly installed with qin install -g. */
public final class QinGlobalPackages {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String PACKAGE_NAME = "[A-Za-z0-9_][A-Za-z0-9_.-]*";
    private static final Map<String, String> KNOWN_PACKAGES = Map.of(
            "com.qin.orm.", "com.qin:qin-orm",
            "org.hibernate.", "org.hibernate.orm:hibernate-core",
            "org.postgresql.", "org.postgresql:postgresql",
            "org.h2.", "com.h2database:h2");
    private final Path home;

    public QinGlobalPackages() {
        home = QinConstants.getQinHomeDir();
    }

    public record InstalledPackage(String coordinate, String version, List<String> classpath, Set<String> classes,
            boolean local) {
        String id() {
            return coordinate + ":" + version;
        }
    }

    static String coordinate(String value) {
        String normalized = value.replace('@', ':');
        if (!normalized.matches(PACKAGE_NAME + "(?::" + PACKAGE_NAME + ")?")) {
            throw new IllegalArgumentException("Expected a package name or a JVM coordinate group:artifact: " + value);
        }
        return normalized;
    }

    static String version(String value) {
        if (value == null || !value.matches("[A-Za-z0-9][A-Za-z0-9_.+-]*")) {
            throw new IllegalArgumentException("Invalid package version: " + value);
        }
        return value;
    }

    public List<InstalledPackage> list() throws IOException {
        Path index = home.resolve("global.json");
        if (!Files.exists(index)) {
            return List.of();
        }
        List<InstalledPackage> packages = JSON.fromJson(Files.readString(index),
                new TypeToken<List<InstalledPackage>>() {}.getType());
        if (packages == null) {
            throw new IOException("Invalid Qin global package index: " + index);
        }
        return packages;
    }

    void install(String name, String label, Path artifact, List<Path> dependencies, boolean local) throws IOException {
        var entries = new ArrayList<String>();
        Path packaged = snapshot(artifact);
        entries.add(packaged.toString());
        Set<String> classes = new LinkedHashSet<>();
        try (var jar = new ZipFile(packaged.toFile())) {
            jar.stream().map(entry -> entry.getName())
                    .filter(file -> file.endsWith(".class") && !file.startsWith("META-INF/"))
                    .filter(file -> !file.endsWith("module-info.class") && !file.endsWith("package-info.class"))
                    .map(file -> file.substring(0, file.length() - ".class".length()).replace('/', '.'))
                    .forEach(classes::add);
        }
        if (classes.isEmpty()) {
            throw new IOException("Package contains no JVM classes: " + artifact);
        }
        for (Path dependency : new LinkedHashSet<>(dependencies)) {
            if (!artifact.equals(dependency)) {
                entries.add(snapshot(dependency).toString());
            }
        }
        var installed = new InstalledPackage(name, label, entries, classes, local);
        try (var channel = FileChannel.open(home.resolve("global.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                var lock = channel.lock()) {
            List<InstalledPackage> packages = new ArrayList<>(list());
            packages.removeIf(existing -> existing.id().equals(installed.id()));
            packages.add(installed);
            Path index = Files.createTempFile(home, "global-", ".json");
            try {
                Files.writeString(index, JSON.toJson(packages) + System.lineSeparator());
                Files.move(index, home.resolve("global.json"), StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(index);
            }
        }
        System.out.println("Installed globally: " + installed.id());
    }

    private Path snapshot(Path source) throws IOException {
        Path store = home.resolve("global-packages");
        Files.createDirectories(store);
        Path temporary = Files.createTempFile(store, "package-", ".jar");
        try {
            if (Files.isRegularFile(source)) {
                Files.copy(source, temporary, StandardCopyOption.REPLACE_EXISTING);
            } else {
                try (var files = Files.walk(source); var jar = new JarOutputStream(Files.newOutputStream(temporary))) {
                    for (Path file : files.filter(Files::isRegularFile).sorted().toList()) {
                        var entry = new JarEntry(source.relativize(file).toString().replace(java.io.File.separatorChar, '/'));
                        entry.setTime(0);
                        jar.putNextEntry(entry);
                        Files.copy(file, jar);
                        jar.closeEntry();
                    }
                }
            }
            var digest = sha256();
            try (var input = new DigestInputStream(Files.newInputStream(temporary), digest)) {
                input.transferTo(java.io.OutputStream.nullOutputStream());
            }
            Path jar = store.resolve(HexFormat.of().formatHex(digest.digest()) + ".jar");
            if (!Files.isRegularFile(jar)) {
                try {
                    Files.move(temporary, jar, StandardCopyOption.ATOMIC_MOVE);
                } catch (java.nio.file.FileAlreadyExistsException concurrentInstall) {
                    // Both writers produced the same bytes.
                }
            }
            return jar;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException error) {
            throw new AssertionError(error);
        }
    }

    Selection resolveImports(List<String[]> imports, ClassLoader projectLoader, boolean project) throws IOException {
        return resolveImports(imports,
                binary -> projectLoader.getResource(binary.replace('.', '/') + ".class") != null, project);
    }

    public Selection resolveImports(List<String[]> imports, Predicate<String> projectClassExists, boolean project)
            throws IOException {
        List<InstalledPackage> installed = imports.isEmpty() ? List.of() : list();
        Map<String, InstalledPackage> selected = new LinkedHashMap<>();
        Map<String, InstalledPackage> requiredClasses = new LinkedHashMap<>();
        Set<InstalledPackage> explicit = new LinkedHashSet<>();

        // Bind exact selections first so unversioned imports of the same artifact agree.
        for (boolean exact : new boolean[]{true, false}) {
            for (String[] entry : imports) {
                String specifier = entry[0];
                int separator = specifier.indexOf('@');
                if (exact != (separator >= 0)) {
                    continue;
                }
                String binary = (exact ? specifier.substring(5, separator) : specifier.substring(5)).trim()
                        + "." + entry[1];
                String version = exact ? version(specifier.substring(separator + 1)) : null;
                boolean alreadyVisible = projectClassExists.test(binary);
                if (!exact && alreadyVisible) {
                    continue;
                }

                List<InstalledPackage> candidates = installed.stream()
                        .filter(pkg -> pkg.classes().contains(binary))
                        .filter(pkg -> !exact || pkg.version().equals(version))
                        .toList();
                if (candidates.isEmpty()) {
                    throw missingImport(binary, version, entry[2], project, installed);
                }
                List<InstalledPackage> bound = candidates.stream().filter(explicit::contains).toList();
                if (!exact && !bound.isEmpty()) {
                    candidates = bound;
                }
                var candidate = select(candidates, exact, binary, entry[2]);
                var existing = selected.putIfAbsent(candidate.coordinate(), candidate);
                if (existing != null && !existing.equals(candidate)) {
                    throw new IllegalArgumentException(entry[2] + ": one Qin run cannot use both "
                            + existing.id() + " and " + candidate.id());
                }
                var previous = requiredClasses.putIfAbsent(binary, candidate);
                if (previous != null && !previous.equals(candidate)) {
                    throw new IllegalArgumentException(entry[2] + ": one Qin run cannot import " + binary
                            + " from both " + previous.id() + " and " + candidate.id());
                }
                if (exact) {
                    explicit.add(candidate);
                }
            }
        }
        List<String> preferred = explicit.stream().map(pkg -> pkg.classpath().getFirst()).distinct().toList();
        Set<String> fallback = new LinkedHashSet<>();
        selected.values().forEach(pkg -> fallback.add(pkg.classpath().getFirst()));
        selected.values().forEach(pkg -> fallback.addAll(pkg.classpath()));
        fallback.removeAll(preferred);
        Set<String> preferredClasses = new LinkedHashSet<>();
        explicit.forEach(pkg -> preferredClasses.addAll(pkg.classes()));
        return new Selection(preferred, List.copyOf(fallback), preferredClasses, requiredClasses);
    }

    private static InstalledPackage select(List<InstalledPackage> candidates, boolean exact, String binary, String file) {
        List<InstalledPackage> local = candidates.stream().filter(InstalledPackage::local).toList();
        if (!local.isEmpty()) {
            candidates = local;
        }
        if (candidates.size() == 1) {
            return candidates.getFirst();
        }
        if (exact || candidates.stream().map(InstalledPackage::coordinate).distinct().count() > 1) {
            String hint = exact ? "Install the desired local package under a unique version name."
                    : "Specify a unique @version in the Java import.";
            throw new IllegalArgumentException(file + ": multiple global packages export " + binary + ": "
                    + candidates.stream().map(InstalledPackage::id).toList() + ". " + hint);
        }
        Comparator<InstalledPackage> byVersion = Comparator.comparing(pkg -> numericVersion(pkg.version()),
                Comparator.nullsFirst(Comparator.naturalOrder()));
        // Index order is installation order. A reinstalled label is moved to the end.
        InstalledPackage latest = candidates.getFirst();
        for (InstalledPackage candidate : candidates) {
            if (byVersion.compare(candidate, latest) >= 0) {
                latest = candidate;
            }
        }
        return latest;
    }

    private static Version numericVersion(String label) {
        try {
            return Version.parse(label);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public record Selection(List<String> preferred, List<String> fallback, Set<String> preferredClasses,
            Map<String, InstalledPackage> requiredClasses) {
        String classpath(String projectClasspath) {
            var entries = new ArrayList<>(preferred);
            if (projectClasspath != null && !projectClasspath.isBlank()) {
                entries.add(projectClasspath);
            }
            entries.addAll(fallback);
            return String.join(QinConstants.getClasspathSeparator(), entries);
        }

        URLClassLoader loader(URL[] urls, ClassLoader parent) {
            return new URLClassLoader(urls, parent) {
                @Override
                protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                    if (!preferredClasses.contains(name) || name.startsWith("java.")) {
                        return super.loadClass(name, resolve);
                    }
                    synchronized (getClassLoadingLock(name)) {
                        Class<?> loaded = findLoadedClass(name);
                        if (loaded == null) {
                            loaded = findClass(name);
                        }
                        if (resolve) {
                            resolveClass(loaded);
                        }
                        return loaded;
                    }
                }

                @Override
                public URL getResource(String name) {
                    if (name.endsWith(".class")) {
                        String binary = name.substring(0, name.length() - ".class".length()).replace('/', '.');
                        if (preferredClasses.contains(binary) && !binary.startsWith("java.")) {
                            return findResource(name);
                        }
                    }
                    return super.getResource(name);
                }
            };
        }

        void validateClassOwners(ClassLoader loader) throws IOException {
            for (var binding : requiredClasses.entrySet()) {
                String binary = binding.getKey();
                InstalledPackage pkg = binding.getValue();
                URL expected = Path.of(pkg.classpath().getFirst()).toUri().toURL();
                URL resource = loader.getResource(binary.replace('.', '/') + ".class");
                if (resource == null) {
                    throw new IOException("Cannot load " + binary + " from " + pkg.id() + ". Reinstall the package.");
                }
                if (!(resource.openConnection() instanceof JarURLConnection actual)
                        || !expected.sameFile(actual.getJarFileURL())) {
                    throw new IllegalArgumentException("Cannot load " + binary + " from " + pkg.id()
                            + " because another package on the same classpath provides it first.");
                }
            }
        }
    }

    private static IllegalArgumentException missingImport(String binary, String version,
            String file, boolean project, List<InstalledPackage> installed) {
        var known = KNOWN_PACKAGES.entrySet().stream().filter(entry -> binary.startsWith(entry.getKey()))
                .map(Map.Entry::getValue).findFirst();
        List<String> available = installed.stream().filter(pkg -> pkg.classes().contains(binary))
                .map(InstalledPackage::id).toList();
        String coordinate = known.orElse("group:artifact");
        String install = "qin install -g " + coordinate + ":" + (version == null ? "<version>" : version)
                + " or qin install -g <directory> --version <version>.";
        String hint = "Use " + install;
        if (project && version == null) {
            hint = "Add " + known.orElse("the providing artifact") + " to qin.config.js dependencies and run qin sync. "
                    + "To install globally, use " + install;
        }
        return new IllegalArgumentException(file + ": cannot resolve Java import " + binary
                + (version == null ? "" : "@" + version) + ". " + hint
                + (available.isEmpty() ? "" : " Installed candidates: " + available));
    }
}
