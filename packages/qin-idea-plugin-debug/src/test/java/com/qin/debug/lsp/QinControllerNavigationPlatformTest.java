package com.qin.debug.lsp;

import com.intellij.codeInsight.navigation.actions.GotoDeclarationOrUsageHandler2;
import com.intellij.find.actions.PsiTargetVariant;
import com.intellij.find.actions.ResolverKt;
import com.intellij.ide.DataManager;
import com.intellij.openapi.actionSystem.ActionUiKind;
import com.intellij.openapi.actionSystem.IdeActions;
import com.intellij.openapi.actionSystem.ex.ActionUtil;
import com.intellij.platform.lsp.tests.LspTestUtilKt;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiNameIdentifierOwner;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

import java.awt.event.MouseEvent;
import java.util.concurrent.atomic.AtomicReference;

public final class QinControllerNavigationPlatformTest extends BasePlatformTestCase {
    public void testFindUsagesAndGoToDeclarationAcrossControllerImport() {
        var controller = myFixture.addFileToProject("main/BalanceController.qin", """
                import { GetMapping, RequestMapping, RestController } from "java:org.springframework.web.bind.annotation"

                @RestController
                @RequestMapping("/api")
                export class BalanceController {
                  @GetMapping("/health")
                  health() { return { ok: true } }

                  @GetMapping("/config")
                  config() {
                    return { ok: true }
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
        var outcome = new AtomicReference<GotoDeclarationOrUsageHandler2.GTDUOutcome>();
        var event = new MouseEvent(editor.getContentComponent(), MouseEvent.MOUSE_CLICKED, 0,
                MouseEvent.CTRL_DOWN_MASK, 0, 0, 1, false, MouseEvent.BUTTON1);
        ActionUtil.performInputEventHandlerWithCallbacks(ActionUiKind.NONE, IdeActions.ACTION_GOTO_DECLARATION, event,
                () -> outcome.set(GotoDeclarationOrUsageHandler2.testGTDUOutcomeInNonBlockingReadAction(
                        editor, controller, declarationOffset)));
        assertEquals("Ctrl+Click on the declaration should show usages",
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
