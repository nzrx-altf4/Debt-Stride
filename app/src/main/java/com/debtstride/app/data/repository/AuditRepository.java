package com.debtstride.app.data.repository;

import androidx.annotation.NonNull;

import com.debtstride.app.data.FirestoreContract;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class AuditRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @NonNull
    public Task<QuerySnapshot> listForDebt(@NonNull String debtId) {
        return db.collection(FirestoreContract.Collections.AUDIT_LOGS)
                .whereEqualTo(FirestoreContract.AuditFields.DEBT_ID, debtId)
                .get();
    }
}
