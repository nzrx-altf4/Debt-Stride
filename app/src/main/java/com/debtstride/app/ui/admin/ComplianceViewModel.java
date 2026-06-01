package com.debtstride.app.ui.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.FirestoreContract;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.repository.AuthRepository;
import com.debtstride.app.data.repository.ConfigRepository;
import com.debtstride.app.data.repository.DebtRepository;
import com.debtstride.app.util.Resource;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ComplianceViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final DebtRepository debtRepository = new DebtRepository();
    private final ConfigRepository configRepository = new ConfigRepository();

    private final MutableLiveData<Integer> capBps = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Debt>>> debts = new MutableLiveData<>();
    private final MutableLiveData<Resource<Integer>> scanResult = new MutableLiveData<>();

    public LiveData<Integer> getCapBps() {
        return capBps;
    }

    public LiveData<Resource<List<Debt>>> getDebts() {
        return debts;
    }

    public LiveData<Resource<Integer>> getScanResult() {
        return scanResult;
    }

    public void loadCap() {
        configRepository.getComplianceConfig()
                .addOnSuccessListener(snapshot -> {
                    Integer cap = null;
                    if (snapshot.exists()) {
                        Long stored = snapshot.getLong(
                                FirestoreContract.AppConfig.MAX_ANNUAL_INTEREST_RATE_BPS);
                        if (stored != null) {
                            cap = stored.intValue();
                        }
                    }
                    capBps.setValue(cap != null ? cap : ConfigRepository.DEFAULT_MAX_INTEREST_BPS);
                })
                .addOnFailureListener(e -> capBps.setValue(ConfigRepository.DEFAULT_MAX_INTEREST_BPS));
    }

    public void loadDebts() {
        FirebaseUser me = authRepository.getCurrentUser();
        if (me == null) {
            debts.setValue(Resource.error("Not signed in"));
            return;
        }
        debts.setValue(Resource.loading());
        debtRepository.getMyDebts(me.getUid())
                .addOnSuccessListener(snapshot -> {
                    List<Debt> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Debt debt = doc.toObject(Debt.class);
                        if (debt != null) {
                            list.add(debt);
                        }
                    }
                    debts.setValue(Resource.success(list));
                })
                .addOnFailureListener(e -> debts.setValue(Resource.error(e.getMessage())));
    }

    public void scanAndFlag(int cap) {
        FirebaseUser me = authRepository.getCurrentUser();
        if (me == null) {
            scanResult.setValue(Resource.error("Not signed in"));
            return;
        }
        scanResult.setValue(Resource.loading());
        debtRepository.getMyDebts(me.getUid())
                .addOnSuccessListener(snapshot -> {
                    List<Task<Void>> writes = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Debt debt = doc.toObject(Debt.class);
                        if (debt != null
                                && debt.getAnnualInterestRateBps() > cap
                                && !debt.isComplianceFlagged()) {
                            writes.add(debtRepository.setComplianceFlag(debt.getDebtId(), true, cap));
                        }
                    }
                    int flagged = writes.size();
                    Tasks.whenAll(writes)
                            .addOnSuccessListener(v -> {
                                scanResult.setValue(Resource.success(flagged));
                                loadDebts();
                            })
                            .addOnFailureListener(e -> scanResult.setValue(Resource.error(e.getMessage())));
                })
                .addOnFailureListener(e -> scanResult.setValue(Resource.error(e.getMessage())));
    }
}
