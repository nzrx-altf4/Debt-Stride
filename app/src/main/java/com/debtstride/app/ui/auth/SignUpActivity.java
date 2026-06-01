package com.debtstride.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.R;
import com.debtstride.app.data.model.Role;
import com.debtstride.app.databinding.ActivitySignupBinding;
import com.debtstride.app.ui.home.HomeActivity;
import com.debtstride.app.util.Resource;
import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.signUpButton.setOnClickListener(v -> attemptSignUp());
        binding.goLoginButton.setOnClickListener(v -> finish());

        viewModel.getAuthResult().observe(this, this::render);
    }

    private void attemptSignUp() {
        String name = textOf(binding.nameInput);
        String email = textOf(binding.emailInput);
        String password = textOf(binding.passwordInput);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            toast(getString(R.string.error_fields_required));
            return;
        }

        Role role = resolveRole();
        if (role == null) {
            toast(getString(R.string.error_role_required));
            return;
        }

        viewModel.signUp(email, password, name, role);
    }

    @Nullable
    private Role resolveRole() {
        int checkedId = binding.roleGroup.getCheckedButtonId();
        if (checkedId == R.id.roleLender) {
            return Role.LENDER;
        } else if (checkedId == R.id.roleBorrower) {
            return Role.BORROWER;
        }
        return null;
    }

    private void render(Resource<?> resource) {
        boolean loading = resource.status == Resource.Status.LOADING;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.signUpButton.setEnabled(!loading);

        if (resource.status == Resource.Status.SUCCESS) {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else if (resource.status == Resource.Status.ERROR) {
            toast(resource.message != null ? resource.message : "Sign-up failed");
        }
    }

    private String textOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
