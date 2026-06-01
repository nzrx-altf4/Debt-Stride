package com.debtstride.app.data.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.ServerTimestamp;

public class AuditLog {

    private String auditId;
    private String debtId;
    private String editedByUid;
    private String editedByEmail;
    private String action;
    private String fieldName;
    private String oldValue;
    private String newValue;

    @ServerTimestamp
    private Timestamp timestamp;

    public AuditLog() { }

    public AuditLog(String debtId, String editedByUid, String editedByEmail,
                    String action, String fieldName, String oldValue, String newValue) {
        this.debtId = debtId;
        this.editedByUid = editedByUid;
        this.editedByEmail = editedByEmail;
        this.action = action;
        this.fieldName = fieldName;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    public String getAuditId() { return auditId; }
    public void setAuditId(String auditId) { this.auditId = auditId; }

    public String getDebtId() { return debtId; }
    public void setDebtId(String debtId) { this.debtId = debtId; }

    public String getEditedByUid() { return editedByUid; }
    public void setEditedByUid(String editedByUid) { this.editedByUid = editedByUid; }

    public String getEditedByEmail() { return editedByEmail; }
    public void setEditedByEmail(String editedByEmail) { this.editedByEmail = editedByEmail; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getFieldName() { return fieldName; }
    public void setFieldName(String fieldName) { this.fieldName = fieldName; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
