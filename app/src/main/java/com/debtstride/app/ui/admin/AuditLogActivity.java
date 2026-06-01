package com.debtstride.app.ui.admin;

import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.R;
import com.debtstride.app.data.model.AuditLog;
import com.debtstride.app.databinding.ActivityAuditLogBinding;
import com.debtstride.app.util.Resource;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AuditLogActivity extends AppCompatActivity {

    public static final String EXTRA_DEBT_ID = "debtId";

    private ActivityAuditLogBinding binding;
    private ArrayAdapter<String> adapter;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuditLogBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String debtId = getIntent().getStringExtra(EXTRA_DEBT_ID);
        if (debtId == null) {
            finish();
            return;
        }

        adapter = new ArrayAdapter<>(this, R.layout.item_admin_row, R.id.adminRowText, new ArrayList<>());
        binding.auditList.setAdapter(adapter);
        binding.auditList.setEmptyView(binding.emptyView);

        AuditLogViewModel viewModel = new ViewModelProvider(this).get(AuditLogViewModel.class);
        viewModel.getLogs().observe(this, this::render);
        viewModel.load(debtId);
    }

    private void render(Resource<List<AuditLog>> resource) {
        if (resource.status != Resource.Status.SUCCESS || resource.data == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (AuditLog log : resource.data) {
            String when = log.getTimestamp() != null
                    ? dateFormat.format(log.getTimestamp().toDate()) : "(pending)";
            lines.add(log.getFieldName() + ":  " + log.getOldValue() + "  →  " + log.getNewValue()
                    + "\nby " + log.getEditedByEmail() + " · " + when);
        }
        adapter.clear();
        adapter.addAll(lines);
        adapter.notifyDataSetChanged();
    }
}
