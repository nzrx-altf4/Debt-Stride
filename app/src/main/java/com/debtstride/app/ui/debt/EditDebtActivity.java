package com.debtstride.app.ui.debt;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.R;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.databinding.ActivityEditDebtBinding;
import com.debtstride.app.util.MoneyUtil;
import com.debtstride.app.util.Resource;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EditDebtActivity extends AppCompatActivity {

    public static final String EXTRA_DEBT_ID = "debtId";

    private ActivityEditDebtBinding binding;
    private EditDebtViewModel viewModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Nullable private Debt currentDebt;
    @Nullable private Long selectedDueDateMillis;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditDebtBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String debtId = getIntent().getStringExtra(EXTRA_DEBT_ID);
        if (debtId == null) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(EditDebtViewModel.class);
        binding.dueDateButton.setOnClickListener(v -> showDatePicker());
        binding.saveButton.setOnClickListener(v -> attemptSave());

        viewModel.getDebt().observe(this, this::renderDebt);
        viewModel.getSaveState().observe(this, this::renderSave);
        viewModel.load(debtId);
    }

    private void renderDebt(Resource<Debt> resource) {
        if (resource.status != Resource.Status.SUCCESS || resource.data == null) {
            if (resource.status == Resource.Status.ERROR) {
                toast(resource.message != null ? resource.message : "Error loading debt");
            }
            return;
        }
        currentDebt = resource.data;
        binding.principalInput.setText(MoneyUtil.fromMinor(currentDebt.getPrincipalMinor()));
        binding.interestInput.setText(MoneyUtil.bpsToPercent(currentDebt.getAnnualInterestRateBps()));
        binding.penaltyInput.setText(MoneyUtil.bpsToPercent(currentDebt.getPenaltyRateBps()));
        binding.termsInput.setText(currentDebt.getTerms());
        if (currentDebt.getDueDate() != null) {
            selectedDueDateMillis = currentDebt.getDueDate().toDate().getTime();
            binding.dueDateButton.setText(dateFormat.format(currentDebt.getDueDate().toDate()));
        }
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.label_due_date))
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            selectedDueDateMillis = selection;
            binding.dueDateButton.setText(dateFormat.format(new Date(selection)));
        });
        picker.show(getSupportFragmentManager(), "edit_due_date");
    }

    private void attemptSave() {
        if (currentDebt == null) {
            return;
        }
        String principal = textOf(binding.principalInput);
        if (TextUtils.isEmpty(principal)) {
            toast(getString(R.string.error_fields_required));
            return;
        }
        if (selectedDueDateMillis == null) {
            toast(getString(R.string.error_due_date_required));
            return;
        }
        long principalMinor = MoneyUtil.toMinor(principal);
        int interestBps = MoneyUtil.percentToBps(textOf(binding.interestInput));
        int penaltyBps = MoneyUtil.percentToBps(textOf(binding.penaltyInput));
        String terms = textOf(binding.termsInput);
        Timestamp dueDate = new Timestamp(new Date(selectedDueDateMillis));

        viewModel.save(currentDebt, principalMinor, interestBps, penaltyBps, dueDate, terms);
    }

    private void renderSave(Resource<Void> resource) {
        boolean loading = resource.status == Resource.Status.LOADING;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.saveButton.setEnabled(!loading);
        if (resource.status == Resource.Status.SUCCESS) {
            toast(getString(R.string.debt_edits_saved));
            finish();
        } else if (resource.status == Resource.Status.ERROR) {
            toast(resource.message != null ? resource.message : "Could not save");
        }
    }

    private String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
