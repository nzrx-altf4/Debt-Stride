package com.debtstride.app.ui.debt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.R;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.model.DebtStatus;
import com.debtstride.app.databinding.ActivityDebtDetailBinding;
import com.debtstride.app.messaging.ReminderTemplate;
import com.debtstride.app.ui.admin.AuditLogActivity;
import com.debtstride.app.util.DebtMath;
import com.debtstride.app.util.InterestCalculator;
import com.debtstride.app.util.MoneyUtil;
import com.debtstride.app.util.Resource;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class DebtDetailActivity extends AppCompatActivity {

    public static final String EXTRA_DEBT_ID = "debtId";

    private ActivityDebtDetailBinding binding;
    private DebtDetailViewModel viewModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDebtDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String debtId = getIntent().getStringExtra(EXTRA_DEBT_ID);
        if (debtId == null) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(DebtDetailViewModel.class);
        viewModel.getDebt().observe(this, this::renderDebt);
        viewModel.getActionState().observe(this, this::renderAction);
        viewModel.getReminderState().observe(this, this::renderReminder);
        viewModel.start(debtId);
    }

    private void renderDebt(Resource<Debt> resource) {
        if (resource.status != Resource.Status.SUCCESS || resource.data == null) {
            if (resource.status == Resource.Status.ERROR) {
                toast(resource.message != null ? resource.message : "Error loading debt");
            }
            return;
        }
        Debt debt = resource.data;
        String uid = viewModel.getCurrentUid();
        boolean iAmLender = uid != null && uid.equals(debt.getLenderUid());

        binding.detailCounterparty.setText(iAmLender ? debt.getBorrowerEmail() : debt.getLenderEmail());
        binding.detailStatus.setText(debt.getStatus());
        binding.detailPrincipal.setText(debt.getCurrency() + " " + MoneyUtil.fromMinor(debt.getPrincipalMinor()));
        binding.detailInterest.setText(getString(R.string.value_rate_per_year,
                MoneyUtil.bpsToPercent(debt.getAnnualInterestRateBps())));
        binding.detailPenalty.setText(getString(R.string.value_penalty_per_year,
                MoneyUtil.bpsToPercent(debt.getPenaltyRateBps())));
        binding.detailDueDate.setText(debt.getDueDate() != null
                ? dateFormat.format(debt.getDueDate().toDate()) : "—");
        binding.detailTerms.setText(debt.getTerms() == null || debt.getTerms().isEmpty()
                ? "—" : debt.getTerms());
        binding.detailSignoffState.setText(getString(R.string.value_signoff_state,
                debt.isLenderSignedOff() ? "✓" : "…",
                debt.isBorrowerSignedOff() ? "✓" : "…"));

        InterestCalculator.Accrual accrual = DebtMath.accrualOf(debt, System.currentTimeMillis());
        binding.detailBalance.setText(debt.getCurrency() + " " + MoneyUtil.fromMinor(accrual.outstandingMinor));
        binding.detailAccrual.setText(getString(R.string.value_accrual_breakdown,
                debt.getCurrency() + " " + MoneyUtil.fromMinor(accrual.interestMinor),
                debt.getCurrency() + " " + MoneyUtil.fromMinor(accrual.penaltyMinor)));

        boolean pending = DebtStatus.PENDING_CONFIRMATION.name().equals(debt.getStatus());
        boolean myselfNotSigned = iAmLender ? !debt.isLenderSignedOff() : !debt.isBorrowerSignedOff();
        boolean canSignOff = pending && myselfNotSigned;
        boolean canSettle = DebtStatus.ACTIVE.name().equals(debt.getStatus());

        binding.signOffButton.setVisibility(canSignOff ? View.VISIBLE : View.GONE);
        binding.signOffButton.setOnClickListener(v -> viewModel.signOff(debt));
        binding.settleButton.setVisibility(canSettle ? View.VISIBLE : View.GONE);
        binding.settleButton.setOnClickListener(v -> viewModel.markSettled(debt.getDebtId()));

        boolean canRemind = pending || canSettle;
        binding.sendReminderButton.setVisibility(canRemind ? View.VISIBLE : View.GONE);
        binding.sendReminderButton.setOnClickListener(v -> showReminderPicker(debt));

        binding.detailComplianceFlag.setVisibility(debt.isComplianceFlagged() ? View.VISIBLE : View.GONE);

        boolean editable = !DebtStatus.SETTLED.name().equals(debt.getStatus());
        binding.editButton.setVisibility(editable ? View.VISIBLE : View.GONE);
        binding.editButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditDebtActivity.class);
            intent.putExtra(EditDebtActivity.EXTRA_DEBT_ID, debt.getDebtId());
            startActivity(intent);
        });
        binding.viewAuditButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, AuditLogActivity.class);
            intent.putExtra(AuditLogActivity.EXTRA_DEBT_ID, debt.getDebtId());
            startActivity(intent);
        });
    }

    private void showReminderPicker(Debt debt) {
        ReminderTemplate[] templates = ReminderTemplate.values();
        CharSequence[] labels = new CharSequence[templates.length];
        for (int i = 0; i < templates.length; i++) {
            labels[i] = getString(templates[i].labelRes);
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.reminder_picker_title)
                .setItems(labels, (dialog, which) -> {
                    ReminderTemplate template = templates[which];
                    String due = debt.getDueDate() != null
                            ? dateFormat.format(debt.getDueDate().toDate()) : "";
                    String body = getString(template.bodyRes, due);
                    String title = getString(R.string.reminder_notification_title);
                    viewModel.sendReminder(debt, template.name(), title, body);
                })
                .show();
    }

    private void renderReminder(Resource<Void> resource) {
        if (resource.status == Resource.Status.SUCCESS) {
            toast(getString(R.string.reminder_sent));
        } else if (resource.status == Resource.Status.ERROR) {
            toast(resource.message != null ? resource.message : "Could not send reminder");
        }
    }

    private void renderAction(Resource<Void> resource) {
        boolean loading = resource.status == Resource.Status.LOADING;
        binding.actionProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.signOffButton.setEnabled(!loading);
        binding.settleButton.setEnabled(!loading);
        if (resource.status == Resource.Status.ERROR) {
            toast(resource.message != null ? resource.message : "Action failed");
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
