package com.qin.debug.lsp;

import com.google.gson.Gson;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiClass;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import com.qin.cli.QinGlobalPackages;

import javax.tools.ToolProvider;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

public final class QinGlobalJavaReferencePlatformTest extends BasePlatformTestCase {
    private String previousHome;
    private Path home;
    private final List<QinGlobalPackages.InstalledPackage> installed = new ArrayList<>();

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        previousHome = System.getProperty("user.home");
        home = Files.createTempDirectory("qin-global-java-psi-");
        System.setProperty("user.home", home.toString());
    }

    @Override
    protected void tearDown() throws Exception {
        try {
            System.setProperty("user.home", previousHome);
            com.intellij.openapi.util.io.FileUtil.delete(home.toFile());
        } finally {
            super.tearDown();
        }
    }

    public void testUnversionedGlobalClassResolvesAndHighlightsCleanly() throws Exception {
        install("1.0", true);
        PsiClass resolved = resolve("""
                import { Gre<caret>eter as G } from "java:demo";
                const value = G.value();
                """);
        assertEquals("demo.Greeter", resolved.getQualifiedName());
        assertEquals(1, resolved.findMethodsByName("value", false).length);
        assertFalse(myFixture.doHighlighting().stream().anyMatch(info ->
                info.getDescription() != null && info.getDescription().contains("Unresolved Java class")));
        var libraries = new QinGlobalLibraryRootsProvider().getAdditionalProjectLibraries(getProject());
        assertFalse(libraries.isEmpty());
        assertFalse(libraries.iterator().next().getBinaryRoots().isEmpty());
    }

    public void testExplicitVersionWinsOverProjectClassAndGlobalDefault() throws Exception {
        Path first = install("1.0", true);
        install("2.0", true);
        myFixture.addFileToProject("demo/Greeter.java", "package demo; public class Greeter {}");
        PsiClass resolved = resolve("import { Gre<caret>eter } from \"java:demo@1.0\";");
        assertArchive(first, resolved);
    }

    public void testDefaultPrefersLatestLocalNumericVersion() throws Exception {
        install("2.0", true);
        Path latest = install("10.0", true);
        install("99.0", false);
        assertArchive(latest, resolve("import { Gre<caret>eter } from \"java:demo\";"));
    }

    public void testUnversionedImportPrefersProjectClass() throws Exception {
        install("10.0", true);
        var projectClass = myFixture.addFileToProject("demo/Greeter.java", "package demo; public class Greeter {}");
        PsiClass resolved = resolve("import { Gre<caret>eter } from \"java:demo\";");
        assertEquals(projectClass, resolved.getContainingFile());
    }

    public void testExplicitImportBindsOtherImportsOfSamePackage() throws Exception {
        Path first = install("1.0", true);
        install("2.0", true);
        assertArchive(first, resolve("""
                import { Helper } from "java:demo@1.0";
                import { Gre<caret>eter } from "java:demo";
                """));
    }

    public void testMissingVersionRemainsUnresolved() throws Exception {
        install("1.0", true);
        myFixture.configureByText("test.qin", "import { Gre<caret>eter } from \"java:demo@missing\";");
        var reference = myFixture.getFile().findReferenceAt(myFixture.getCaretOffset());
        assertNotNull(reference);
        assertNull(reference.resolve());
    }

    public void testMissingSiblingDoesNotHideAvailableGlobalClass() throws Exception {
        install("1.0", true);
        assertEquals("demo.Greeter", resolve("""
                import { Missing, Gre<caret>eter } from "java:demo";
                """).getQualifiedName());
    }

    public void testExplicitPackageAlsoOverridesProjectClassForUnversionedSibling() throws Exception {
        Path first = install("1.0", true);
        myFixture.addFileToProject("demo/Greeter.java", "package demo; public class Greeter {}");
        assertArchive(first, resolve("""
                import { Helper } from "java:demo@1.0";
                import { Gre<caret>eter } from "java:demo";
                """));
    }

    public void testInstallingGlobalPackageInvalidatesUnresolvedReference() throws Exception {
        myFixture.configureByText("test.qin", "import { Gre<caret>eter } from \"java:demo\";");
        var reference = myFixture.getFile().findReferenceAt(myFixture.getCaretOffset());
        assertNotNull(reference);
        assertNull(reference.resolve());
        install("1.0", true);
        assertInstanceOf(reference.resolve(), PsiClass.class);
    }

    private PsiClass resolve(String source) {
        myFixture.configureByText("test.qin", source);
        return assertInstanceOf(myFixture.getElementAtCaret(), PsiClass.class);
    }

    private void assertArchive(Path jar, PsiClass resolved) {
        VirtualFile archive = com.intellij.openapi.vfs.JarFileSystem.getInstance()
                .getVirtualFileForJar(resolved.getContainingFile().getVirtualFile());
        assertNotNull(archive);
        assertEquals(jar.toString().replace('\\', '/'), archive.getPath());
    }

    private Path install(String version, boolean local) throws Exception {
        Path folder = Files.createDirectories(home.resolve(version));
        Path source = folder.resolve("Greeter.java");
        Files.writeString(source, "package demo; public class Greeter { public static int value() { return 1; } }");
        Path helper = folder.resolve("Helper.java");
        Files.writeString(helper, "package demo; public class Helper {}");
        assertEquals(0, ToolProvider.getSystemJavaCompiler().run(null, null, null,
                "-encoding", "UTF-8", "-d", folder.toString(), source.toString(), helper.toString()));
        Path jar = folder.resolve("demo.jar");
        try (var output = new JarOutputStream(Files.newOutputStream(jar))) {
            for (String name : List.of("Greeter", "Helper")) {
                output.putNextEntry(new JarEntry("demo/" + name + ".class"));
                Files.copy(folder.resolve("demo/" + name + ".class"), output);
                output.closeEntry();
            }
        }
        installed.add(new QinGlobalPackages.InstalledPackage("demo:demo", version,
                List.of(jar.toString()), Set.of("demo.Greeter", "demo.Helper"), local));
        Files.writeString(Files.createDirectories(home.resolve(".qin")).resolve("global.json"),
                new Gson().toJson(installed));
        return jar;
    }
}
