package com.debtstride.app.data.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;

public class Reminder {

    private String reminderId;
    private String debtId;
    private String fromUid;
    private String toUid;
    private String templateId;
    private String title;
    private String body;
    private String status;

    @ServerTimestamp
    private Timestamp createdAt;
    private Timestamp sentAt;
    private String error;

    public Reminder() { }

    public Reminder(String debtId, String fromUid, String toUid,
                    String templateId, String title, String body, String status) {
        this.debtId = debtId;
        this.fromUid = fromUid;
        this.toUid = toUid;
        this.templateId = templateId;
        this.title = title;
        this.body = body;
        this.status = status;
    }

    public String getReminderId() { return reminderId; }
    public void setReminderId(String reminderId) { this.reminderId = reminderId; }

    public String getDebtId() { return debtId; }
    public void setDebtId(String debtId) { this.debtId = debtId; }

    public String getFromUid() { return fromUid; }
    public void setFromUid(String fromUid) { this.fromUid = fromUid; }

    public String getToUid() { return toUid; }
    public void setToUid(String toUid) { this.toUid = toUid; }

    public String getTemplateId() { return templateId; }
    public void setTemplateId(String templateId) { this.templateId = templateId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getSentAt() { return sentAt; }
    public void setSentAt(Timestamp sentAt) { this.sentAt = sentAt; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
