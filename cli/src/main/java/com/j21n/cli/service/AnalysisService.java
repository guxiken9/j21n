package com.j21n.cli.service;

import com.j21n.analyzers.external.JdeprscanAnalyzer;
import com.j21n.analyzers.external.JdepsAnalyzer;
import com.j21n.analyzers.liberty.LibertyConfigAnalyzer;
import com.j21n.analyzers.maven.MavenAnalyzer;
import com.j21n.analyzers.source.SourcePatternAnalyzer;
import com.j21n.core.api.Analyzer;
import com.j21n.core.config.ToolConfig;
import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.exec.ProcessCommandExecutor;
import com.j21n.core.model.AnalysisResult;
import com.j21n.core.model.Finding;
import com.j21n.core.service.AnalysisSummaryFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AnalysisService {

    private final List<Analyzer> analyzers = List.of(
            new MavenAnalyzer(),
            new SourcePatternAnalyzer(),
            new LibertyConfigAnalyzer(),
            new JdepsAnalyzer(),
            new JdeprscanAnalyzer()
    );

    public AnalysisResult analyze(Path projectRoot, ToolConfig config) {
        AnalyzerContext context = new AnalyzerContext(projectRoot, config, new ProcessCommandExecutor());
        List<Finding> findings = new ArrayList<>();
        for (Analyzer analyzer : analyzers) {
            findings.addAll(analyzer.analyze(context));
        }
        return new AnalysisResult(new AnalysisSummaryFactory().create(findings), findings);
    }
}
