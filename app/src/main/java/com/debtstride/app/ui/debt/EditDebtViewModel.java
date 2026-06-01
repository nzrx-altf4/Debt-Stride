package com.debtstride.app.ui.debt;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.FirestoreContract;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.repository.AuthRepository;
import com.debtstride.app.data.repository.DebtRepository;
import com.debtstride.app.util.Resource;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;

import java.util.HashMap;
import java.util.Map;

public class EditDebtViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final DebtRepository debtRepository = new DebtRepository();

    private final MutableLiveData<Resource<Debt>> debt = new MutableLiveData<>();
    private final MutableLiveData<Resource<Void>> saveState = new MutableLiveData<>();

    public LiveData<Resource<Debt>> getDebt() {
        return debt;
    }

    public LiveData<Resource<Void>> getSaveState() {
        return saveState;
    }

    public void load(@NonNull String debtId) {
        debt.setValue(Resource.loading());
        debtRepository.getDebt(debtId)
                .addOnSuccessListener(snapshot -> {
                    Debt loaded = snapshot.toObject(Debt.class);
                    if (loaded != null) {
                        debt.setValue(Resource.success(loaded));
                    } else {
                        debt.setValue(Resource.error("Debt not found"));
                    }
                })
                .addOnFailureListener(e -> debt.setValue(Resource.error(e.getMessage())));
    }

    public void save(@NonNull Debt current, long principalMinor, int interestBps,
                     int penaltyBps, @NonNull Timestamp dueDate, String terms) {
        FirebaseUser me = authRepository.getCurrentUser();
        if (me == null) {
            saveState.setValue(Resource.error("Not signed in"));
            return;
        }
        Map<String, Object> newValues = new HashMap<>();
        newValues.put(FirestoreContract.DebtFields.PRINCIPAL_MINOR, principalMinor);
        newValues.put(FirestoreContract.DebtFields.ANNUAL_INTEREST_RATE_BPS, interestBps);
        newValues.put(FirestoreContract.DebtFields.PENALTY_RATE_BPS, penaltyBps);
        newValues.put(FirestoreContract.DebtFields.DUE_DATE, dueDate);
        newValues.put(FirestoreContract.DebtFields.TERMS, terms);

        saveState.setValue(Resource.loading());
        String email = me.getEmail() != null ? me.getEmail() : "";
        debtRepository.applyEdits(current, newValues, me.getUid(), email)
                .addOnSuccessListener(v -> saveState.setValue(Resource.success(null)))
                .addOnFailureListener(e -> saveState.setValue(Resource.error(e.getMessage())));
    }
}
