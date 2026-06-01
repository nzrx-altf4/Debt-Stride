package com.debtstride.app.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.model.AuditLog;
import com.debtstride.app.data.repository.AuditRepository;
import com.debtstride.app.util.Resource;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditLogViewModel extends ViewModel {

    private final AuditRepository auditRepository = new AuditRepository();
    private final MutableLiveData<Resource<List<AuditLog>>> logs = new MutableLiveData<>();

    public LiveData<Resource<List<AuditLog>>> getLogs() {
        return logs;
    }

    public void load(@NonNull String debtId) {
        logs.setValue(Resource.loading());
        auditRepository.listForDebt(debtId)
                .addOnSuccessListener(snapshot -> {
                    List<AuditLog> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        AuditLog log = doc.toObject(AuditLog.class);
                        if (log != null) {
                            list.add(log);
                        }
                    }
                    Collections.sort(list, (a, b) -> {
                        Timestamp ta = a.getTimestamp();
                        Timestamp tb = b.getTimestamp();
                        if (ta == null && tb == null) return 0;
                        if (ta == null) return 1;
                        if (tb == null) return -1;
                        return tb.compareTo(ta);
                    });
                    logs.setValue(Resource.success(list));
                })
                .addOnFailureListener(e -> logs.setValue(Resource.error(e.getMessage())));
    }
}
