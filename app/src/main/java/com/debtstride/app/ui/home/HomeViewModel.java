package com.debtstride.app.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.debtstride.app.data.model.User;
import com.debtstride.app.data.repository.AuthRepository;
import com.debtstride.app.data.repository.UserRepository;
import com.debtstride.app.util.Resource;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.messaging.FirebaseMessaging;

public class HomeViewModel extends ViewModel {

    private final AuthRepository authRepository = new AuthRepository();
    private final UserRepository userRepository = new UserRepository();

    private final MutableLiveData<Resource<User>> userProfile = new MutableLiveData<>();

    public LiveData<Resource<User>> getUserProfile() {
        return userProfile;
    }

    public boolean isSignedIn() {
        return authRepository.getCurrentUser() != null;
    }

    public String getCurrentUid() {
        FirebaseUser user = authRepository.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public void loadProfile() {
        FirebaseUser current = authRepository.getCurrentUser();
        if (current == null) {
            userProfile.setValue(Resource.error("Not signed in"));
            return;
        }
        userProfile.setValue(Resource.loading());
        userRepository.getUser(current.getUid())
                .addOnSuccessListener(snapshot -> {
                    User user = snapshot.toObject(User.class);
                    if (user != null) {
                        userProfile.setValue(Resource.success(user));
                    } else {
                        userProfile.setValue(Resource.error("Profile not found"));
                    }
                })
                .addOnFailureListener(e -> userProfile.setValue(Resource.error(e.getMessage())));
    }

    public void signOut() {
        authRepository.signOut();
    }

    public void registerFcmToken() {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            return;
        }
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token ->
                userRepository.updateFcmToken(user.getUid(), token));
    }
}
