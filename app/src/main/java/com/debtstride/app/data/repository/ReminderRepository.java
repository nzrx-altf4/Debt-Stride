package com.debtstride.app.data.repository;

import androidx.annotation.NonNull;

import com.debtstride.app.data.FirestoreContract;
import com.debtstride.app.data.model.Reminder;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class ReminderRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    @NonNull
    public Task<Void> enqueue(@NonNull Reminder reminder) {
        DocumentReference ref = db.collection(FirestoreContract.Collections.REMINDERS).document();
        reminder.setReminderId(ref.getId());
        reminder.setStatus(FirestoreContract.ReminderStatus.PENDING);
        return ref.set(reminder);
    }
}
