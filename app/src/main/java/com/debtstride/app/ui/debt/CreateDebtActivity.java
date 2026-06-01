package com.debtstride.app.ui.debt;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.R;
import com.debtstride.app.databinding.ActivityCreateDebtBinding;
import com.debtstride.app.util.MoneyUtil;
import com.debtstride.app.util.Resource;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CreateDebtActivity extends AppCompatActivity {

    private ActivityCreateDebtBinding binding;
    private CreateDebtViewModel viewModel;

    @Nullable
    private Long selectedDueDateMillis;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateDebtBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(CreateDebtViewModel.class);

        binding.dueDateButton.setOnClickListener(v -> showDatePicker());
        binding.createButton.setOnClickListener(v -> attemptCreate());

        viewModel.getCreateState().observe(this, this::render);
    }

    private void showDatePicker() {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.label_due_date))
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            selectedDueDateMillis = selection;
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            binding.dueDateButton.setText(fmt.format(new Date(selection)));
        });
        picker.show(getSupportFragmentManager(), "due_date");
    }

    private void attemptCreate() {
        String email = textOf(binding.counterpartyEmailInput);
        String principal = textOf(binding.principalInput);

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(principal)) {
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

        viewModel.createDebt(email, principalMinor, interestBps, penaltyBps, dueDate, terms, "PHP");
    }

    private void render(Resource<String> resource) {
        boolean loading = resource.status == Resource.Status.LOADING;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.createButton.setEnabled(!loading);

        if (resource.status == Resource.Status.SUCCESS) {
            toast(getString(R.string.debt_sent_for_confirmation));
            finish();
        } else if (resource.status == Resource.Status.ERROR) {
            toast(resource.message != null ? resource.message : "Could not create debt");
        }
    }

    private String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
