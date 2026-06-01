package com.debtstride.app.data.repository;

import androidx.annotation.NonNull;

import com.debtstride.app.data.FirestoreContract;
import com.debtstride.app.data.model.AuditLog;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.model.DebtStatus;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class DebtRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CollectionReference debts() {
        return db.collection(FirestoreContract.Collections.DEBTS);
    }

    @NonNull
    public Task<Void> createDebt(@NonNull Debt debt) {
        DocumentReference ref = debts().document();
        debt.setDebtId(ref.getId());
        debt.setUpdatedAt(Timestamp.now());
        return ref.set(debt);
    }

    @NonNull
    public ListenerRegistration listenDebt(@NonNull String debtId,
                                           @NonNull EventListener<DocumentSnapshot> listener) {
        return debts().document(debtId).addSnapshotListener(listener);
    }

    @NonNull
    public ListenerRegistration listenMyDebts(@NonNull String uid,
                                              @NonNull EventListener<QuerySnapshot> listener) {
        return debts()
                .whereArrayContains(FirestoreContract.DebtFields.PARTICIPANT_UIDS, uid)
                .addSnapshotListener(listener);
    }

    @NonNull
    public Task<Void> applySignOff(@NonNull Debt debt, @NonNull String uid) {
        Map<String, Object> updates = new HashMap<>();
        boolean lenderSigned = debt.isLenderSignedOff();
        boolean borrowerSigned = debt.isBorrowerSignedOff();

        if (uid.equals(debt.getLenderUid())) {
            lenderSigned = true;
            updates.put(FirestoreContract.DebtFields.LENDER_SIGNED_OFF, true);
            updates.put(FirestoreContract.DebtFields.LENDER_SIGNED_OFF_AT, Timestamp.now());
        } else if (uid.equals(debt.getBorrowerUid())) {
            borrowerSigned = true;
            updates.put(FirestoreContract.DebtFields.BORROWER_SIGNED_OFF, true);
            updates.put(FirestoreContract.DebtFields.BORROWER_SIGNED_OFF_AT, Timestamp.now());
        }

        if (lenderSigned && borrowerSigned) {
            updates.put(FirestoreContract.DebtFields.STATUS, DebtStatus.ACTIVE.name());
            updates.put(FirestoreContract.DebtFields.ACTIVATED_AT, Timestamp.now());
        }
        updates.put(FirestoreContract.DebtFields.UPDATED_AT, Timestamp.now());

        return debts().document(debt.getDebtId()).update(updates);
    }

    @NonNull
    public Task<Void> markSettled(@NonNull String debtId) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(FirestoreContract.DebtFields.STATUS, DebtStatus.SETTLED.name());
        updates.put(FirestoreContract.DebtFields.SETTLED_AT, Timestamp.now());
        updates.put(FirestoreContract.DebtFields.UPDATED_AT, Timestamp.now());
        return debts().document(debtId).update(updates);
    }

    @NonNull
    public Task<DocumentSnapshot> getDebt(@NonNull String debtId) {
        return debts().document(debtId).get();
    }

    @NonNull
    public Task<QuerySnapshot> getMyDebts(@NonNull String uid) {
        return debts()
                .whereArrayContains(FirestoreContract.DebtFields.PARTICIPANT_UIDS, uid)
                .get();
    }

    @NonNull
    public Task<Void> setComplianceFlag(@NonNull String debtId, boolean flagged, int capBpsAtFlag) {
        Map<String, Object> updates = new HashMap<>();
        updates.put(FirestoreContract.DebtFields.COMPLIANCE_FLAGGED, flagged);
        updates.put(FirestoreContract.DebtFields.COMPLIANCE_CAP_BPS_AT_FLAG, flagged ? capBpsAtFlag : null);
        updates.put(FirestoreContract.DebtFields.UPDATED_AT, Timestamp.now());
        return debts().document(debtId).update(updates);
    }

    @NonNull
    public Task<Void> applyEdits(@NonNull Debt current,
                                 @NonNull Map<String, Object> newValues,
                                 @NonNull String editorUid,
                                 @NonNull String editorEmail) {
        WriteBatch batch = db.batch();
        Map<String, Object> changedFields = new HashMap<>();

        for (Map.Entry<String, Object> entry : newValues.entrySet()) {
            String field = entry.getKey();
            Object newValue = entry.getValue();
            Object oldValue = currentValueOf(current, field);

            if (Objects.equals(oldValue, newValue)) {
                continue;
            }
            changedFields.put(field, newValue);

            DocumentReference auditRef =
                    db.collection(FirestoreContract.Collections.AUDIT_LOGS).document();
            AuditLog log = new AuditLog(current.getDebtId(), editorUid, editorEmail,
                    FirestoreContract.AuditActions.EDIT, field,
                    stringify(oldValue), stringify(newValue));
            log.setAuditId(auditRef.getId());
            batch.set(auditRef, log);
        }

        if (changedFields.isEmpty()) {
            return Tasks.forResult(null);
        }
        changedFields.put(FirestoreContract.DebtFields.UPDATED_AT, Timestamp.now());
        batch.update(debts().document(current.getDebtId()), changedFields);
        return batch.commit();
    }

    private static Object currentValueOf(Debt debt, String field) {
        switch (field) {
            case FirestoreContract.DebtFields.PRINCIPAL_MINOR:
                return debt.getPrincipalMinor();
            case FirestoreContract.DebtFields.ANNUAL_INTEREST_RATE_BPS:
                return debt.getAnnualInterestRateBps();
            case FirestoreContract.DebtFields.PENALTY_RATE_BPS:
                return debt.getPenaltyRateBps();
            case FirestoreContract.DebtFields.DUE_DATE:
                return debt.getDueDate();
            case FirestoreContract.DebtFields.TERMS:
                return debt.getTerms();
            default:
                return null;
        }
    }

    private static String stringify(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Timestamp) {
            return ((Timestamp) value).toDate().toString();
        }
        return String.valueOf(value);
    }
}
