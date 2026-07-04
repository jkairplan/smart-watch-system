package com.smartwatch.dto;

import java.util.List;


public class SmartQARequest {
    private String question;
    private String context;
    private List<MessageItem> history;
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getContext() { return context; }
    public void setContext(String context) { this.context = context; }
    public List<MessageItem> getHistory() { return history; }
    public void setHistory(List<MessageItem> history) { this.history = history; }
}

