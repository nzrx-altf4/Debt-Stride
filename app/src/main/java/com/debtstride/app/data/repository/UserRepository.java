package com.debtstride.app.data.repository;

import androidx.annotation.NonNull;

import com.debtstride.app.data.FirestoreContract;
import com.debtstride.app.data.model.User;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class UserRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @NonNull
    public Task<Void> createUser(@NonNull User user) {
        return db.collection(FirestoreContract.Collections.USERS)
                .document(user.getUid())
                .set(user);
    }

    @NonNull
    public Task<DocumentSnapshot> getUser(@NonNull String uid) {
        return db.collection(FirestoreContract.Collections.USERS)
                .document(uid)
                .get();
    }

    @NonNull
    public Task<com.google.firebase.firestore.QuerySnapshot> findByEmail(@NonNull String email) {
        return db.collection(FirestoreContract.Collections.USERS)
                .whereEqualTo(FirestoreContract.UserFields.EMAIL, email)
                .limit(1)
                .get();
    }

    @NonNull
    public Task<Void> updateFcmToken(@NonNull String uid, @NonNull String token) {
        return db.collection(FirestoreContract.Collections.USERS)
                .document(uid)
                .update(FirestoreContract.UserFields.FCM_TOKEN, token);
    }
}
