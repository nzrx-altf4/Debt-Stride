package com.debtstride.app.ui.debt;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.model.Reminder;
import com.debtstride.app.data.repository.AuthRepository;
import com.debtstride.app.data.repository.DebtRepository;
import com.debtstride.app.data.repository.ReminderRepository;
import com.debtstride.app.util.Resource;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;

public class DebtDetailViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final DebtRepository debtRepository = new DebtRepository();
    private final ReminderRepository reminderRepository = new ReminderRepository();

    private ListenerRegistration registration;
    private final MutableLiveData<Resource<Debt>> debt = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> action = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> reminder = new MutableLiveData<>();

    public LiveData<Resource<Debt>> getDebt() {
        return debt;
    }

    public LiveData<Resource<Void>> getActionState() {
        return action;
    }

    public LiveData<Resource<Void>> getReminderState() {
        return reminder;
    }

    @Nullable
    public String getCurrentUid() {
        FirebaseUser user = authRepository.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public void start(@NonNull String debtId) {
        if (registration != null) return;
        debt.setValue(Resource.loading());
        registration = debtRepository.listenDebt(debtId, (snapshot, error) -> {
            if (error != null) {
                debt.setValue(Resource.error(error.getMessage()));
                return;
            }
            if (snapshot == null || !snapshot.exists()) {
                debt.setValue(Resource.error("Debt not found"));
                return;
            }
            debt.setValue(Resource.success(snapshot.toObject(Debt.class)));
        });
    }

    public void signOff(@NonNull Debt current) {
        String uid = getCurrentUid();
        if (uid == null) {
            action.setValue(Resource.error("Not signed in"));
            return;
        }
        action.setValue(Resource.loading());
        debtRepository.applySignOff(current, uid)
                .addOnSuccessListener(v -> action.setValue(Resource.success(null)))
                .addOnFailureListener(e -> action.setValue(Resource.error(e.getMessage())));
    }

    public void markSettled(@NonNull String debtId) {
        action.setValue(Resource.loading());
        debtRepository.markSettled(debtId)
                .addOnSuccessListener(v -> action.setValue(Resource.success(null)))
                .addOnFailureListener(e -> action.setValue(Resource.error(e.getMessage())));
    }

    public void sendReminder(@NonNull Debt current, @NonNull String templateId,
                             @NonNull String title, @NonNull String body) {
        String uid = getCurrentUid();
        if (uid == null) {
            reminder.setValue(Resource.error("Not signed in"));
            return;
        }
        String toUid = uid.equals(current.getLenderUid())
                ? current.getBorrowerUid() : current.getLenderUid();
        reminder.setValue(Resource.loading());
        Reminder request = new Reminder(current.getDebtId(), uid, toUid, templateId, title, body, null);
        reminderRepository.enqueue(request)
                .addOnSuccessListener(v -> reminder.setValue(Resource.success(null)))
                .addOnFailureListener(e -> reminder.setValue(Resource.error(e.getMessage())));
    }

    @Override
    protected void onCleared() {
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }
}
