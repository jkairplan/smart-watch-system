package com.smartwatch.dto;

import java.util.List;


public class ToolBindRequest {
    private List<Long> toolIds;
    public List<Long> getToolIds() { return toolIds; }
    public void setToolIds(List<Long> toolIds) { this.toolIds = toolIds; }
}

