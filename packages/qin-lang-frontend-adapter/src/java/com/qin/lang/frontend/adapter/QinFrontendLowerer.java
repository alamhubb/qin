package com.qin.lang.frontend.adapter;

import com.qin.lang.ir.QinIrExpression;
import com.qin.lang.ir.QinIrProgram;
import com.qin.parser.QinParsedSource;
import com.qin.parser.QinParserFacade;

import java.nio.file.Path;
import java.util.Map;

/**
 * New semantic frontend/lowering entry.
 *
 * <p>This class provides a Qin-owned name for the frontend-lowering phase while
 * old {@link QinSlimeFrontendAdapter} remains as a compatibility entrypoint.
 */
public final class QinFrontendLowerer {
    private final QinParserFacade parserFacade = new QinParserFacade();
    private final QinIrLowerer irLowerer = new QinIrLowerer();

    public QinIrProgram lowerSource(String source) {
        return lowerSource(source, Map.of());
    }

    public QinIrProgram lowerSource(String source, Map<String, String> declarationClassExportSlots) {
        return lowerSource(source, declarationClassExportSlots, Map.of());
    }

    public QinIrProgram lowerSource(
            String source,
            Map<String, String> declarationClassExportSlots,
            Map<String, QinIrExpression> staticExportSlotValues) {
        return lowerSource(source, declarationClassExportSlots, staticExportSlotValues, Map.of());
    }

    public QinIrProgram lowerSource(
            String source,
            Map<String, String> declarationClassExportSlots,
            Map<String, QinIrExpression> staticExportSlotValues,
            Map<String, String> importedTypeNames) {
        return lowerSource(source, declarationClassExportSlots, staticExportSlotValues, importedTypeNames,
                null, Map.of());
    }

    public QinIrProgram lowerSource(
            String source,
            Map<String, String> declarationClassExportSlots,
            Map<String, QinIrExpression> staticExportSlotValues,
            Map<String, String> importedTypeNames,
            Path module,
            Map<Path, QinTypeAliasScope> typeAliasScopes) {
        long startNanos = System.nanoTime();
        logPhase("parse start", startNanos, "chars=" + (source == null ? 0 : source.length()));
        QinParsedSource parsed = parserFacade.parseSource(source);
        logPhase("parse done", startNanos, "hasProgram=" + parsed.hasProgram());
        logPhase("ir lower start", startNanos, "chars=" + (source == null ? 0 : source.length()));
        QinIrProgram program = irLowerer.lowerParsedSource(
                parsed,
                declarationClassExportSlots,
                staticExportSlotValues,
                importedTypeNames,
                module,
                typeAliasScopes);
        logPhase("ir lower done", startNanos, "chars=" + (source == null ? 0 : source.length()));
        return program;
    }

    public String parseAst(String source) {
        QinParsedSource parsed = parserFacade.parseSource(source);
        return irLowerer.renderParsedAst(parsed);
    }

    private void logPhase(String phase, long startNanos, String detail) {
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
        System.out.println("[QinFrontendLowerer] " + phase + " +" + elapsedMs + "ms :: " + detail);
    }
}
