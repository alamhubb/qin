package com.qin.debug.run;

import com.intellij.execution.PsiLocation;
import com.intellij.execution.actions.ConfigurationContext;
import com.intellij.execution.ui.RunContentManager;
import com.intellij.execution.ui.RunContentDescriptor;
import com.intellij.execution.process.ProcessAdapter;
import com.intellij.execution.process.ProcessEvent;
import com.intellij.openapi.actionSystem.ActionGroup;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.ActionPlaces;
import com.intellij.openapi.actionSystem.ActionUiKind;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.impl.SimpleDataContext;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.Key;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testFramework.ServiceContainerUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

public final class QinRunFilePlatformTest extends BasePlatformTestCase {
    public void testNativeJavaScriptRunConfigurationStillAvailable() {
        var javascript = myFixture.configureByText("ordinary.js", "console.log(123)\n");
        var context = ConfigurationContext.createEmptyContextForLocation(PsiLocation.fromPsiElement(javascript));
        var configurations = context.getConfigurationsFromContext();
        assertNotNull("IDEA found no native JavaScript run configurations", configurations);
        assertTrue(configurations.stream()
                .anyMatch(candidate -> "Node.js".equals(candidate.getConfiguration().getType().getDisplayName())));
    }

    public void testQinRunAppearsInBothMenusAndExecutesSavedSelection() throws Exception {
        Path root = Files.createTempDirectory("qin run menu ");
        Disposer.register(getTestRootDisposable(), () -> FileUtil.delete(root.toFile()));
        Files.writeString(root.resolve("qin.config.js"), "export default { name: 'run-menu' }\n");
        Path folder = Files.createDirectory(root.resolve("scripts & examples"));
        VirtualFile source = writeFile(folder.resolve("recovery %PATH% !.qin"), "const value = 1\n");
        VirtualFile javascript = writeFile(folder.resolve("ordinary.js"), "const value = 1\n");
        Path launcher = root.resolve(SystemInfo.isWindows ? "qin.bat" : "qin");
        Files.writeString(launcher, SystemInfo.isWindows ? """
                @echo off
                if not "%~1"=="run-file" exit /b 10
                findstr /c:"console.log(1)" "%~2" >nul
                exit /b %errorlevel%
                """ : """
                #!/bin/sh
                [ "$1" = run-file ] && grep -F 'console.log(1)' "$2" >/dev/null
                """);
        if (!SystemInfo.isWindows) {
            assertTrue(launcher.toFile().setExecutable(true));
        }

        var actions = ActionManager.getInstance();
        AnAction run = actions.getAction("Qin.RunFile");
        assertNotNull(run);
        var runGroup = (ActionGroup) actions.getAction("RunContextPopupGroup");
        assertNotNull(runGroup);
        assertSame(run, runGroup.getChildren(null)[0]);
        for (String menu : new String[]{"EditorPopupMenu.Run", "ProjectViewPopupMenuRunGroup"}) {
            var group = (ActionGroup) actions.getAction(menu);
            assertNotNull(menu, group);
            assertTrue(Arrays.asList(group.getChildren(null)).contains(runGroup));
        }
        for (String place : new String[]{ActionPlaces.EDITOR_POPUP, ActionPlaces.PROJECT_VIEW_POPUP}) {
            var event = contextFor(run, place, source);
            run.update(event);
            assertTrue(event.getPresentation().isEnabledAndVisible());
            var jsEvent = contextFor(run, place, javascript);
            run.update(jsEvent);
            assertFalse(jsEvent.getPresentation().isVisible());
        }

        var document = FileDocumentManager.getInstance().getDocument(source);
        assertNotNull(document);
        WriteCommandAction.runWriteCommandAction(getProject(), () -> document.setText("console.log(1)\n"));
        var openedConsole = new AtomicReference<RunContentDescriptor>();
        var output = new StringBuffer();
        var manager = RunContentManager.getInstance(getProject());
        var consoleObserver = (RunContentManager) Proxy.newProxyInstance(RunContentManager.class.getClassLoader(),
                new Class<?>[]{RunContentManager.class}, (proxy, method, args) -> {
                    // IDEA's content manager skips displaying tabs in unit tests.
                    if (method.getName().equals("showRunContent")) {
                        var descriptor = (RunContentDescriptor) args[1];
                        Disposer.register(getTestRootDisposable(), descriptor);
                        openedConsole.set(descriptor);
                        descriptor.getProcessHandler().addProcessListener(new ProcessAdapter() {
                            @Override
                            public void onTextAvailable(ProcessEvent event, Key outputType) {
                                output.append(event.getText());
                            }
                        });
                    }
                    return method.invoke(manager, args);
                });
        ServiceContainerUtil.replaceService(getProject(), RunContentManager.class, consoleObserver, getTestRootDisposable());

        run.actionPerformed(contextFor(run, ActionPlaces.EDITOR_POPUP, source));
        var descriptor = openedConsole.get();
        assertNotNull("Qin Run did not hand a console to IDEA", descriptor);
        assertEquals("Qin: " + source.getName(), descriptor.getDisplayName());
        assertNotNull(descriptor.getExecutionConsole());
        var process = descriptor.getProcessHandler();
        assertNotNull(process);
        assertTrue(process.waitFor(5000));
        assertEquals(output.toString(), Integer.valueOf(0), process.getExitCode());
        assertTrue(output.toString().contains("run-file"));
        assertFalse(output.toString().contains("QIN_IDEA_LAUNCHER"));
        assertEquals("console.log(1)", Files.readString(source.toNioPath()).strip());
    }

    private AnActionEvent contextFor(AnAction action, String place, VirtualFile file) {
        var data = SimpleDataContext.builder()
                .add(CommonDataKeys.PROJECT, getProject())
                .add(CommonDataKeys.VIRTUAL_FILE, file)
                .build();
        return AnActionEvent.createEvent(action, data, null, place, ActionUiKind.POPUP, null);
    }

    private static VirtualFile writeFile(Path path, String source) throws Exception {
        Files.writeString(path, source);
        VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(path);
        assertNotNull(file);
        return file;
    }
}
