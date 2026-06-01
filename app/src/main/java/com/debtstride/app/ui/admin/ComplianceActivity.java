package com.debtstride.app.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.R;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.databinding.ActivityComplianceBinding;
import com.debtstride.app.util.MoneyUtil;
import com.debtstride.app.util.Resource;

import java.util.ArrayList;
import java.util.List;

public class ComplianceActivity extends AppCompatActivity {

    private ActivityComplianceBinding binding;
    private ComplianceViewModel viewModel;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityComplianceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ComplianceViewModel.class);

        adapter = new ArrayAdapter<>(this, R.layout.item_admin_row, R.id.adminRowText, new ArrayList<>());
        binding.complianceList.setAdapter(adapter);

        binding.scanButton.setOnClickListener(v -> {
            int cap = MoneyUtil.percentToBps(text(binding.capInput.getText()));
            viewModel.scanAndFlag(cap);
        });

        viewModel.getCapBps().observe(this, cap ->
                binding.capInput.setText(MoneyUtil.bpsToPercent(cap)));
        viewModel.getDebts().observe(this, this::renderDebts);
        viewModel.getScanResult().observe(this, this::renderScan);

        viewModel.loadCap();
        viewModel.loadDebts();
    }

    private void renderDebts(Resource<List<Debt>> resource) {
        if (resource.status != Resource.Status.SUCCESS || resource.data == null) {
            return;
        }
        List<String> lines = new ArrayList<>();
        for (Debt debt : resource.data) {
            String flag = debt.isComplianceFlagged() ? getString(R.string.value_compliance_flagged) : "OK";
            lines.add(MoneyUtil.bpsToPercent(debt.getAnnualInterestRateBps()) + "% / yr   " + flag
                    + "\n" + debt.getLenderEmail() + " → " + debt.getBorrowerEmail());
        }
        adapter.clear();
        adapter.addAll(lines);
        adapter.notifyDataSetChanged();
    }

    private void renderScan(Resource<Integer> resource) {
        boolean loading = resource.status == Resource.Status.LOADING;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.scanButton.setEnabled(!loading);
        if (resource.status == Resource.Status.SUCCESS) {
            int count = resource.data != null ? resource.data : 0;
            toast(getString(R.string.compliance_result, count));
        } else if (resource.status == Resource.Status.ERROR) {
            toast(resource.message != null ? resource.message : "Scan failed");
        }
    }

    private String text(@Nullable CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
