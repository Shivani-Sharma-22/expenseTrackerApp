package com.spendsmart.notification.dto;

import lombok.Data;


public class NotificationRequest {

    public NotificationRequest(){

    }
    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getRelatedId() {
        return relatedId;
    }

    public void setRelatedId(Integer relatedId) {
        this.relatedId = relatedId;
    }

    public String getRelatedType() {
        return relatedType;
    }

    public void setRelatedType(String relatedType) {
        this.relatedType = relatedType;
    }

    public Boolean getRead() {
        return read;
    }

    public void setRead(Boolean read) {
        this.read = read;
    }

    public Boolean getAcknowledged() {
        return acknowledged;
    }

    public void setAcknowledged(Boolean acknowledged) {
        this.acknowledged = acknowledged;
    }

    private Long recipientId;
    private String type;
    private String severity;
    private String title;
    private String message;
    private Integer relatedId;
    private String relatedType;
    private Boolean read;
    private Boolean acknowledged;

    public NotificationRequest(Long recipientId, String type, String severity, String title, String message, Integer relatedId, String relatedType, Boolean read, Boolean acknowledged) {
        this.recipientId = recipientId;
        this.type = type;
        this.severity = severity;
        this.title = title;
        this.message = message;
        this.relatedId = relatedId;
        this.relatedType = relatedType;
        this.read = read;
        this.acknowledged = acknowledged;
    }
}
