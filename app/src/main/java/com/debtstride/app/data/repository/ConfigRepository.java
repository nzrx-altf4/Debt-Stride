package com.debtstride.app.data.repository;

import androidx.annotation.NonNull;

import com.debtstride.app.data.FirestoreContract;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ConfigRepository {

    public static final int DEFAULT_MAX_INTEREST_BPS = 3_600;

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @NonNull
    public Task<DocumentSnapshot> getComplianceConfig() {
        return db.collection(FirestoreContract.Collections.APP_CONFIG)
                .document(FirestoreContract.AppConfig.COMPLIANCE_DOC)
                .get();
    }
}
