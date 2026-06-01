package com.debtstride.app.ui.auth;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.model.Role;
import com.debtstride.app.data.model.User;
import com.debtstride.app.data.repository.AuthRepository;
import com.debtstride.app.data.repository.UserRepository;
import com.debtstride.app.util.Resource;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();

    private final MutableLiveData<Resource<FirebaseUser>> authResult = new MutableLiveData<>();

    public LiveData<Resource<FirebaseUser>> getAuthResult() {
        return authResult;
    }

    public FirebaseUser getCurrentUser() {
        return authRepository.getCurrentUser();
    }

    public void signUp(@NonNull String email, @NonNull String password,
                       @NonNull String displayName, @NonNull Role role) {
        authResult.setValue(Resource.loading());
        authRepository.signUp(email, password)
                .addOnSuccessListener(result -> {
                    FirebaseUser fbUser = result.getUser();
                    if (fbUser == null) {
                        authResult.setValue(Resource.error("Sign-up failed: no user returned"));
                        return;
                    }
                    User profile = new User(fbUser.getUid(), email, displayName, role.name());
                    userRepository.createUser(profile)
                            .addOnSuccessListener(v -> authResult.setValue(Resource.success(fbUser)))
                            .addOnFailureListener(e -> authResult.setValue(Resource.error(e.getMessage())));
                })
                .addOnFailureListener(e -> authResult.setValue(Resource.error(e.getMessage())));
    }

    public void login(@NonNull String email, @NonNull String password) {
        authResult.setValue(Resource.loading());
        authRepository.signIn(email, password)
                .addOnSuccessListener(result -> authResult.setValue(Resource.success(result.getUser())))
                .addOnFailureListener(e -> authResult.setValue(Resource.error(e.getMessage())));
    }
}
