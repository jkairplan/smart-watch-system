package com.smartwatch.dto;

import java.util.List;


public class GroupCreateRequest {
    private String name;
    private Long createdBy;
    private List<Long> memberIds;
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
    public List<Long> getMemberIds() { return memberIds; }
    public void setMemberIds(List<Long> memberIds) { this.memberIds = memberIds; }
}

