package com.qin.debug.lsp;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationOrUsageHandler2;
import com.intellij.find.actions.PsiTargetVariant;
import com.intellij.find.actions.ResolverKt;
import com.intellij.ide.DataManager;
import com.intellij.openapi.actionSystem.ActionUiKind;
import com.intellij.openapi.actionSystem.IdeActions;
import com.intellij.openapi.actionSystem.ex.ActionUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.platform.lsp.api.LspServerManager;
import com.intellij.platform.lsp.tests.LspTestUtilKt;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiNameIdentifierOwner;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import org.eclipse.lsp4j.DefinitionParams;
import org.eclipse.lsp4j.Position;

import java.awt.event.MouseEvent;
import java.awt.event.KeyEvent;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class QinControllerNavigationPlatformTest extends BasePlatformTestCase {
    public void testSourceStructureReusesEachFileUntilItsPsiChanges() {
        var controller = myFixture.addFileToProject("main/EditorController.qin", """
                export class EditorController {
                  config() { return true }
                }
                """);
        var other = myFixture.addFileToProject("main/Stable.qin", "export object Stable { value = 1 }");
        var frontend = myFixture.addFileToProject("app/editor.qin", """
                import { EditorController as Editor } from "../main/EditorController.qin"
                Editor.config()
                """);
        var method = assertOneElement(PsiTreeUtil.findChildrenOfType(controller, PsiNameIdentifierOwner.class).stream()
                .filter(element -> "config".equals(element.getName())).toList());
        assertSize(1, myFixture.findUsages(method));
        var stableStructure = QinPsiTree.sourceStructure(other);
        var frontendStructure = QinPsiTree.sourceStructure(frontend);
        assertSame(frontendStructure, QinPsiTree.sourceStructure(frontend));

        myFixture.configureFromExistingVirtualFile(frontend.getVirtualFile());
        var document = myFixture.getEditor().getDocument();
        WriteCommandAction.runWriteCommandAction(getProject(),
                () -> document.insertString(document.getTextLength(), "Editor.config()\n"));
        PsiDocumentManager.getInstance(getProject()).commitDocument(document);

        var updatedStructure = QinPsiTree.sourceStructure(frontend);
        assertNotSame(frontendStructure, updatedStructure);
        assertSame(updatedStructure, QinPsiTree.sourceStructure(frontend));
        assertSame(stableStructure, QinPsiTree.sourceStructure(other));
        var usages = myFixture.findUsages(method);
        assertSize(2, usages);
        assertTrue(usages.stream().allMatch(usage -> frontend.equals(usage.getFile())));
    }

    public void testFindUsagesAndGoToDeclarationAcrossControllerImport() throws Exception {
        var controller = myFixture.addFileToProject("main/BalanceController.qin", """
                import { GetMapping, RequestMapping, RestController } from "java:org.springframework.web.bind.annotation"

                function readiness() { return true }

                @RestController
                @RequestMapping("/api")
                export class BalanceController {
                  @GetMapping("/health")
                  health() { return { ok: true } }

                  @GetMapping("/config")
                  config() {
                    return { ok: readiness() }
                  }
                }
                """);
        var otherController = myFixture.addFileToProject("main/OtherController.qin", """
                export class OtherController {
                  static config() { return {} }
                }
                """);
        var frontend = myFixture.addFileToProject("app/balanceState.qin", """
                import { BalanceController } from "../main/BalanceController.qin"
                import { BalanceController as Balance } from "../main/BalanceController.qin"
                import { OtherController } from "../main/OtherController.qin"

                export const config = { value: null }
                async function refresh() {
                  config.value = await BalanceController.config()
                  await Balance.config()
                  OtherController.config()
                }
                """);
        var methods = PsiTreeUtil.findChildrenOfType(controller, PsiNameIdentifierOwner.class).stream()
                .filter(element -> "config".equals(element.getName())).toList();
        assertSize(1, methods);
        PsiElement method = methods.getFirst();

        myFixture.configureFromExistingVirtualFile(controller.getVirtualFile());
        LspTestUtilKt.waitUntilFileOpenedByLspServer(getProject(), controller.getVirtualFile());
        int declarationOffset = method.getTextOffset() + 2;
        myFixture.getEditor().getCaretModel().moveToOffset(declarationOffset);
        assertEquals(method, myFixture.getElementAtCaret());
        var context = DataManager.getInstance().getDataContext(myFixture.getEditor().getContentComponent());
        assertTrue("Show Usages should offer the native Qin method target",
                ResolverKt.allTargets(context).stream().anyMatch(target -> target instanceof PsiTargetVariant
                        && "config".equals(target.getPresentation().getPresentableText())));
        var editor = myFixture.getEditor();
        var lsp = assertOneElement(LspServerManager.getInstance(getProject())
                .getServersForProvider(QinLspServerSupportProvider.class));
        var methodPosition = editor.offsetToLogicalPosition(declarationOffset);
        var localCall = editor.offsetToLogicalPosition(editor.getDocument().getText().lastIndexOf("readiness()") + 1);
        var documentId = lsp.getDocumentIdentifier(controller.getVirtualFile());
        var definitions = ApplicationManager.getApplication().executeOnPooledThread(() -> lsp.sendRequestSync(10_000,
                server -> server.getTextDocumentService().definition(new DefinitionParams(documentId,
                        new Position(methodPosition.line, methodPosition.column))))).get(12, TimeUnit.SECONDS);
        assertNotNull("LSP definition request should complete", definitions);
        assertTrue("LSP must let the IDE handle a native method at its own declaration: " + definitions,
                definitions.isLeft() ? definitions.getLeft().isEmpty() : definitions.getRight().isEmpty());
        var localDefinitions = ApplicationManager.getApplication().executeOnPooledThread(() -> lsp.sendRequestSync(10_000,
                server -> server.getTextDocumentService().definition(new DefinitionParams(documentId,
                        new Position(localCall.line, localCall.column))))).get(12, TimeUnit.SECONDS);
        assertNotNull("Local function definition request should complete", localDefinitions);
        assertFalse("Ordinary LSP navigation should still return the local function definition",
                localDefinitions.isLeft() ? localDefinitions.getLeft().isEmpty() : localDefinitions.getRight().isEmpty());

        var outcome = new AtomicReference<GotoDeclarationOrUsageHandler2.GTDUOutcome>();
        var event = new MouseEvent(editor.getContentComponent(), MouseEvent.MOUSE_CLICKED, 0,
                MouseEvent.CTRL_DOWN_MASK, 0, 0, 1, false, MouseEvent.BUTTON1);
        ActionUtil.performInputEventHandlerWithCallbacks(ActionUiKind.NONE, IdeActions.ACTION_GOTO_DECLARATION, event,
                () -> outcome.set(GotoDeclarationOrUsageHandler2.testGTDUOutcomeInNonBlockingReadAction(
                        editor, controller, declarationOffset)));
        assertEquals("Ctrl+Click on the declaration should show usages",
                GotoDeclarationOrUsageHandler2.GTDUOutcome.SU, outcome.get());
        var key = new KeyEvent(editor.getContentComponent(), KeyEvent.KEY_PRESSED, 0,
                KeyEvent.CTRL_DOWN_MASK, KeyEvent.VK_B, 'B');
        ActionUtil.performInputEventHandlerWithCallbacks(ActionUiKind.NONE, IdeActions.ACTION_GOTO_DECLARATION, key,
                () -> outcome.set(GotoDeclarationOrUsageHandler2.testGTDUOutcomeInNonBlockingReadAction(
                        editor, controller, declarationOffset)));
        assertEquals("Ctrl+B on the declaration should show usages",
                GotoDeclarationOrUsageHandler2.GTDUOutcome.SU, outcome.get());
        var usages = myFixture.findUsages(method);
        assertSize(2, usages);
        for (var usage : usages) {
            assertEquals(frontend, usage.getFile());
            assertEquals("config", usage.getElement().getText());
        }

        myFixture.configureFromExistingVirtualFile(frontend.getVirtualFile());
        LspTestUtilKt.waitUntilFileOpenedByLspServer(getProject(), frontend.getVirtualFile());
        String text = myFixture.getEditor().getDocument().getText();
        for (String qualifier : new String[]{"BalanceController", "Balance", "OtherController"}) {
            myFixture.getEditor().getCaretModel().moveToOffset(text.indexOf(qualifier + ".config()") + qualifier.length() + 2);
            PsiElement target = myFixture.getElementAtCaret();
            assertNotNull(target);
            if (qualifier.equals("OtherController")) {
                assertEquals(otherController, target.getContainingFile());
            } else {
                assertEquals(method, target);
            }
        }
    }
}
