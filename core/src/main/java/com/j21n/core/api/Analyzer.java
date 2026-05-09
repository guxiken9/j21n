package com.j21n.core.api;

import com.j21n.core.context.AnalyzerContext;
import com.j21n.core.model.Finding;

import java.util.List;

public interface Analyzer {

    String name();

    List<Finding> analyze(AnalyzerContext context);
}
