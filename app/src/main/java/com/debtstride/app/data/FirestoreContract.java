package com.debtstride.app.data;

public final class FirestoreContract {

    private FirestoreContract() {  }

    public static final class Collections {
        public static final String USERS = "users";
        public static final String DEBTS = "debts";
        public static final String AUDIT_LOGS = "audit_logs";
        public static final String APP_CONFIG = "app_config";
        public static final String REMINDERS = "reminders";

        private Collections() { }
    }

    public static final class UserFields {
        public static final String UID = "uid";
        public static final String EMAIL = "email";
        public static final String DISPLAY_NAME = "displayName";
        public static final String ROLE = "role";
        public static final String FCM_TOKEN = "fcmToken";
        public static final String CREATED_AT = "createdAt";

        private UserFields() { }
    }

    public static final class DebtFields {
        public static final String DEBT_ID = "debtId";
        public static final String CREATED_BY_UID = "createdByUid";
        public static final String LENDER_UID = "lenderUid";
        public static final String BORROWER_UID = "borrowerUid";
        public static final String LENDER_EMAIL = "lenderEmail";
        public static final String BORROWER_EMAIL = "borrowerEmail";
        public static final String PARTICIPANT_UIDS = "participantUids";
        public static final String PRINCIPAL_MINOR = "principalMinor";
        public static final String CURRENCY = "currency";
        public static final String ANNUAL_INTEREST_RATE_BPS = "annualInterestRateBps";
        public static final String PENALTY_RATE_BPS = "penaltyRateBps";
        public static final String INTEREST_METHOD = "interestMethod";
        public static final String TERMS = "terms";
        public static final String DUE_DATE = "dueDate";
        public static final String ACTIVATED_AT = "activatedAt";
        public static final String SETTLED_AT = "settledAt";
        public static final String AMOUNT_PAID_MINOR = "amountPaidMinor";
        public static final String STATUS = "status";
        public static final String LENDER_SIGNED_OFF = "lenderSignedOff";
        public static final String BORROWER_SIGNED_OFF = "borrowerSignedOff";
        public static final String LENDER_SIGNED_OFF_AT = "lenderSignedOffAt";
        public static final String BORROWER_SIGNED_OFF_AT = "borrowerSignedOffAt";
        public static final String COMPLIANCE_FLAGGED = "complianceFlagged";
        public static final String COMPLIANCE_CAP_BPS_AT_FLAG = "complianceCapBpsAtFlag";
        public static final String CREATED_AT = "createdAt";
        public static final String UPDATED_AT = "updatedAt";

        private DebtFields() { }
    }

    public static final class AuditFields {
        public static final String AUDIT_ID = "auditId";
        public static final String DEBT_ID = "debtId";
        public static final String EDITED_BY_UID = "editedByUid";
        public static final String EDITED_BY_EMAIL = "editedByEmail";
        public static final String ACTION = "action";
        public static final String FIELD_NAME = "fieldName";
        public static final String OLD_VALUE = "oldValue";
        public static final String NEW_VALUE = "newValue";
        public static final String TIMESTAMP = "timestamp";

        private AuditFields() { }
    }

    public static final class AuditActions {
        public static final String EDIT = "EDIT";
        public static final String STATUS_CHANGE = "STATUS_CHANGE";
        public static final String SIGN_OFF = "SIGN_OFF";

        private AuditActions() { }
    }

    public static final class ReminderFields {
        public static final String REMINDER_ID = "reminderId";
        public static final String DEBT_ID = "debtId";
        public static final String FROM_UID = "fromUid";
        public static final String TO_UID = "toUid";
        public static final String TEMPLATE_ID = "templateId";
        public static final String TITLE = "title";
        public static final String BODY = "body";
        public static final String STATUS = "status";
        public static final String CREATED_AT = "createdAt";
        public static final String SENT_AT = "sentAt";
        public static final String ERROR = "error";

        private ReminderFields() { }
    }

    public static final class ReminderStatus {
        public static final String PENDING = "PENDING";
        public static final String SENT = "SENT";
        public static final String FAILED = "FAILED";

        private ReminderStatus() { }
    }

    public static final class AppConfig {
        public static final String COMPLIANCE_DOC = "compliance";
        public static final String MAX_ANNUAL_INTEREST_RATE_BPS = "maxAnnualInterestRateBps";

        private AppConfig() { }
    }
}
