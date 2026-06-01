package com.debtstride.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.debtstride.app.databinding.ActivityLoginBinding;
import com.debtstride.app.ui.home.HomeActivity;
import com.debtstride.app.util.Resource;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.loginButton.setOnClickListener(v -> attemptLogin());
        binding.goSignUpButton.setOnClickListener(v ->
                startActivity(new Intent(this, SignUpActivity.class)));

        viewModel.getAuthResult().observe(this, this::render);
    }

    private void attemptLogin() {
        String email = textOf(binding.emailInput);
        String password = textOf(binding.passwordInput);
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            toast(getString(com.debtstride.app.R.string.error_fields_required));
            return;
        }
        viewModel.login(email, password);
    }

    private void render(Resource<?> resource) {
        boolean loading = resource.status == Resource.Status.LOADING;
        binding.progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.loginButton.setEnabled(!loading);

        if (resource.status == Resource.Status.SUCCESS) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        } else if (resource.status == Resource.Status.ERROR) {
            toast(resource.message != null ? resource.message : "Login failed");
        }
    }

    private String textOf(com.google.android.material.textfield.TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString().trim();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
