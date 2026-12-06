package com.qin.debug.run;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.RunContentExecutor;
import com.intellij.execution.process.ProcessHandlerFactory;
import com.intellij.execution.process.ProcessTerminatedListener;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import com.qin.debug.console.QinConsoleFilter;
import com.qin.debug.lsp.QinLspFileType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class QinRunFileAction extends DumbAwareAction {
    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void update(@NotNull AnActionEvent event) {
        event.getPresentation().setEnabledAndVisible(event.getProject() != null && selectedFile(event) != null);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        var project = event.getProject();
        var file = selectedFile(event);
        if (project == null || file == null) {
            return;
        }
        var documents = FileDocumentManager.getInstance();
        var document = documents.getCachedDocument(file);
        if (document != null) {
            documents.saveDocument(document);
        }
        try {
            var command = QinRunCommandLines.runFile(file.toNioPath());
            var process = ProcessHandlerFactory.getInstance().createColoredProcessHandler(command);
            ProcessTerminatedListener.attach(process);
            new RunContentExecutor(project, process)
                    .withTitle("Qin: " + file.getName())
                    .withFilter(new QinConsoleFilter(project))
                    .run();
        } catch (ExecutionException error) {
            Messages.showErrorDialog(project, error.getMessage(), "Qin Run");
        }
    }

    private static @Nullable VirtualFile selectedFile(AnActionEvent event) {
        var files = event.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY);
        if (files != null && files.length > 1) {
            return null;
        }
        var file = event.getData(CommonDataKeys.VIRTUAL_FILE);
        if (file == null && files != null && files.length == 1) {
            file = files[0];
        }
        return file != null && file.isValid() && file.isInLocalFileSystem() && !file.isDirectory()
                && file.getFileType() == QinLspFileType.INSTANCE ? file : null;
    }
}
