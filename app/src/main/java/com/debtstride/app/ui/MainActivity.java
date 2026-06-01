package com.debtstride.app.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.debtstride.app.ui.auth.LoginActivity;
import com.debtstride.app.ui.home.HomeActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        boolean signedIn = FirebaseAuth.getInstance().getCurrentUser() != null;
        Class<?> destination = signedIn ? HomeActivity.class : LoginActivity.class;
        startActivity(new Intent(this, destination));
        finish();
    }
}
