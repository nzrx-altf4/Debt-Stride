package com.debtstride.app.ui.ledger;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.repository.AuthRepository;
import com.debtstride.app.data.repository.DebtRepository;
import com.debtstride.app.util.Resource;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class LedgerViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final DebtRepository debtRepository = new DebtRepository();

    private ListenerRegistration registration;
    private final MutableLiveData<Resource<List<Debt>>> debts = new MutableLiveData<>();

    public LiveData<Resource<List<Debt>>> getDebts() {
        return debts;
    }

    public void start() {
        if (registration != null) return;
        FirebaseUser me = authRepository.getCurrentUser();
        if (me == null) {
            debts.setValue(Resource.error("Not signed in"));
            return;
        }
        debts.setValue(Resource.loading());
        registration = debtRepository.listenMyDebts(me.getUid(), (snapshot, error) -> {
            if (error != null) {
                debts.setValue(Resource.error(error.getMessage()));
                return;
            }
            List<Debt> list = new ArrayList<>();
            if (snapshot != null) {
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    Debt debt = doc.toObject(Debt.class);
                    if (debt != null) {
                        list.add(debt);
                    }
                }
            }
            debts.setValue(Resource.success(list));
        });
    }

    @Override
    protected void onCleared() {
        if (registration != null) {
            registration.remove();
            registration = null;
        }
    }
}
