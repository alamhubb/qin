package com.qin.debug.lsp;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiNameIdentifierOwner;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.testFramework.fixtures.BasePlatformTestCase;

public final class QinControllerNavigationPlatformTest extends BasePlatformTestCase {
    public void testFindUsagesAndGoToDeclarationAcrossControllerImport() {
        var controller = myFixture.addFileToProject("main/BalanceController.qin", """
                import { GetMapping, RestController } from "java:org.springframework.web.bind.annotation"

                @RestController
                export class BalanceController {
                  @GetMapping("/config") config() {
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

                async function refresh() {
                  await BalanceController.config()
                  await Balance.config()
                  OtherController.config()
                }
                """);
        var methods = PsiTreeUtil.findChildrenOfType(controller, PsiNameIdentifierOwner.class).stream()
                .filter(element -> "config".equals(element.getName())).toList();
        assertSize(1, methods);
        PsiElement method = methods.getFirst();

        myFixture.configureFromExistingVirtualFile(controller.getVirtualFile());
        myFixture.getEditor().getCaretModel().moveToOffset(method.getTextOffset());
        assertEquals(method, myFixture.getElementAtCaret());
        var usages = myFixture.findUsages(method);
        assertSize(2, usages);
        for (var usage : usages) {
            assertEquals(frontend, usage.getFile());
            assertEquals("config", usage.getElement().getText());
        }

        myFixture.configureFromExistingVirtualFile(frontend.getVirtualFile());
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
