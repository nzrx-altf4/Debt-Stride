package com.debtstride.app.ui.home;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.R;
import com.debtstride.app.data.model.Debt;
import com.debtstride.app.data.model.User;
import com.debtstride.app.databinding.ActivityHomeBinding;
import com.debtstride.app.ui.auth.LoginActivity;
import com.debtstride.app.ui.admin.ComplianceActivity;
import com.debtstride.app.ui.debt.CreateDebtActivity;
import com.debtstride.app.ui.debt.DebtDetailActivity;
import com.debtstride.app.ui.ledger.DebtAdapter;
import com.debtstride.app.ui.ledger.LedgerViewModel;
import com.debtstride.app.util.Resource;

import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private HomeViewModel homeViewModel;
    private LedgerViewModel ledgerViewModel;
    private DebtAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        ledgerViewModel = new ViewModelProvider(this).get(LedgerViewModel.class);

        if (!homeViewModel.isSignedIn()) {
            goToLogin();
            return;
        }

        adapter = new DebtAdapter(this, homeViewModel.getCurrentUid());
        binding.debtList.setAdapter(adapter);
        binding.debtList.setEmptyView(binding.emptyView);
        binding.debtList.setOnItemClickListener((parent, view, position, id) -> {
            Debt debt = adapter.getItem(position);
            Intent intent = new Intent(this, DebtDetailActivity.class);
            intent.putExtra(DebtDetailActivity.EXTRA_DEBT_ID, debt.getDebtId());
            startActivity(intent);
        });

        binding.newDebtButton.setOnClickListener(v ->
                startActivity(new Intent(this, CreateDebtActivity.class)));

        binding.toolbar.inflateMenu(R.menu.home_menu);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_compliance) {
                startActivity(new Intent(this, ComplianceActivity.class));
                return true;
            } else if (id == R.id.menu_signout) {
                homeViewModel.signOut();
                goToLogin();
                return true;
            }
            return false;
        });

        homeViewModel.getUserProfile().observe(this, this::renderProfile);
        ledgerViewModel.getDebts().observe(this, this::renderDebts);

        homeViewModel.loadProfile();
        ledgerViewModel.start();
        homeViewModel.registerFcmToken();
        maybeRequestNotificationPermission();
    }

    private void maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1001);
        }
    }

    private void renderProfile(Resource<User> resource) {
        if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
            binding.greeting.setText(getString(R.string.home_greeting, resource.data.getDisplayName()));
            binding.roleLabel.setText(getString(R.string.home_role_label, resource.data.getRole()));
        }
    }

    private void renderDebts(Resource<List<Debt>> resource) {
        if (resource.status == Resource.Status.SUCCESS) {
            adapter.submit(resource.data);
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
