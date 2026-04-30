package com.djconnect.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends ViewModel {
    private final FirebaseAuth auth;
    private final MutableLiveData<FirebaseUser> userLiveData;
    private final MutableLiveData<String> errorLiveData;

    public AuthViewModel() {
        auth = FirebaseAuth.getInstance();
        userLiveData = new MutableLiveData<>();
        errorLiveData = new MutableLiveData<>();
        
        if (auth.getCurrentUser() != null) {
            userLiveData.setValue(auth.getCurrentUser());
        }
    }

    public LiveData<FirebaseUser> getUserLiveData() {
        return userLiveData;
    }

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void signIn(String email, String password) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        userLiveData.setValue(auth.getCurrentUser());
                    } else {
                        errorLiveData.setValue(task.getException() != null ? 
                                task.getException().getMessage() : "Login failed");
                    }
                });
    }

    public void signUp(String email, String password) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        userLiveData.setValue(auth.getCurrentUser());
                    } else {
                        errorLiveData.setValue(task.getException() != null ? 
                                task.getException().getMessage() : "Registration failed");
                    }
                });
    }

    public void signOut() {
        auth.signOut();
        userLiveData.setValue(null);
    }
}