package com.empresa.consultor.agent;

import com.empresa.consultor.knowledge.Department;

public record AgentResult(
    Department department,
    String answer,
    int sourcesFound
) {}
