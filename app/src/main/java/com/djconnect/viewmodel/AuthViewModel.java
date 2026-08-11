package com.djconnect.viewmodel;

import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.djconnect.model.User;
import com.djconnect.util.Event;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Single source of truth for authentication state and the user's Firestore
 * profile (document id == FirebaseAuth UID). All Firebase calls live here so
 * Fragments only observe LiveData and never touch Firebase directly (MVVM).
 */
public class AuthViewModel extends ViewModel {

    /** Where the UI should go after the auth state has been resolved. */
    public enum Destination {
        ROLE_SELECTION,   // authenticated, but no profile / no role yet
        CLUBBER_HOME,     // role: partygoer / club_owner -> DJ list
        DJ_HOME           // role: dj -> request queue
    }

    public static final String ROLE_DJ = "dj";
    public static final String ROLE_PARTYGOER = "partygoer";
    public static final String ROLE_CLUB_OWNER = "club_owner";

    private static final String USERS_COLLECTION = "users";
    private static final String TAG = "AuthViewModel";

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> errorEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> messageEvent = new MutableLiveData<>();
    private final MutableLiveData<Event<Destination>> navigationEvent = new MutableLiveData<>();
    private final MutableLiveData<User> userProfile = new MutableLiveData<>();

    public AuthViewModel() {
        this(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance());
    }

    // Constructor injection for unit tests (Mockito).
    public AuthViewModel(FirebaseAuth auth, FirebaseFirestore db) {
        this.auth = auth;
        this.db = db;
    }

    // ---------------------------------------------------------------- state

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Event<String>> getErrorEvent() {
        return errorEvent;
    }

    /** Non-error notifications, e.g. "reset email sent". */
    public LiveData<Event<String>> getMessageEvent() {
        return messageEvent;
    }

    public LiveData<Event<Destination>> getNavigationEvent() {
        return navigationEvent;
    }

    public LiveData<User> getUserProfile() {
        return userProfile;
    }

    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    // ---------------------------------------------------------------- auth

    public void signInWithEmail(@NonNull String email, @NonNull String password) {
        isLoading.setValue(true);
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> resolveDestination())
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    errorEvent.setValue(new Event<>(mapAuthError(e)));
                });
    }

    public void registerWithEmail(@NonNull String email, @NonNull String password) {
        isLoading.setValue(true);
        auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> createProfileSkeletonThenRoute())
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    errorEvent.setValue(new Event<>(mapAuthError(e)));
                });
    }

    /** Called with the ID token obtained from Credential Manager. */
    public void signInWithGoogleToken(@NonNull String idToken) {
        isLoading.postValue(true);
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential)
                .addOnSuccessListener(result -> resolveDestination())
                .addOnFailureListener(e -> {
                    isLoading.postValue(false);
                    errorEvent.postValue(new Event<>(mapAuthError(e)));
                });
    }

    public void signOut() {
        auth.signOut();
        userProfile.setValue(null);
    }

    /** Sends a Firebase password-reset email. */
    public void sendPasswordReset(@NonNull String email) {
        isLoading.setValue(true);
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    messageEvent.setValue(new Event<>(
                            "Password reset email sent to " + email.trim()));
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    errorEvent.setValue(new Event<>(mapAuthError(e)));
                });
    }

    // ------------------------------------------------------------- routing

    /**
     * Loads users/{uid} from Firestore and emits the correct destination:
     * profile with a role -> home screen for that role, otherwise role selection.
     * Also used at app start when a cached session exists.
     */
    public void resolveDestination() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            isLoading.postValue(false);
            return; // stay on login
        }
        isLoading.postValue(true);
        db.collection(USERS_COLLECTION).document(user.getUid()).get()
                .addOnSuccessListener(this::routeFromProfile)
                .addOnFailureListener(e -> {
                    isLoading.postValue(false);
                    if (e instanceof FirebaseNetworkException) {
                        errorEvent.postValue(new Event<>(
                                "No connection. Check your network and try again."));
                    } else {
                        errorEvent.postValue(new Event<>(
                                "Could not load your profile. Please try again."));
                    }
                });
    }

    private void routeFromProfile(DocumentSnapshot snapshot) {
        isLoading.postValue(false);
        User profile = snapshot.exists() ? snapshot.toObject(User.class) : null;
        userProfile.postValue(profile);

        if (profile == null || TextUtils.isEmpty(profile.getRole())) {
            navigationEvent.postValue(new Event<>(Destination.ROLE_SELECTION));
        } else if (ROLE_DJ.equals(profile.getRole())) {
            navigationEvent.postValue(new Event<>(Destination.DJ_HOME));
        } else {
            navigationEvent.postValue(new Event<>(Destination.CLUBBER_HOME));
        }
    }

    /** After registration: write a skeleton profile keyed by UID, then route. */
    private void createProfileSkeletonThenRoute() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            isLoading.setValue(false);
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("user_id", user.getUid());
        data.put("email", user.getEmail());
        if (user.getDisplayName() != null) {
            data.put("display_name", user.getDisplayName());
        }
        db.collection(USERS_COLLECTION).document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnCompleteListener(t -> {
                    // Even if the write failed (e.g. offline), the account exists;
                    // role selection will retry the write with the role included.
                    isLoading.setValue(false);
                    navigationEvent.setValue(new Event<>(Destination.ROLE_SELECTION));
                });
    }

    /**
     * Persists the chosen role into users/{uid} using merge() so existing
     * profile fields (display name, FCM token, ...) are never wiped.
     */
    public void saveUserRole(@NonNull String role) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            errorEvent.setValue(new Event<>("Session expired. Please log in again."));
            return;
        }
        isLoading.setValue(true);

        Map<String, Object> data = new HashMap<>();
        data.put("user_id", user.getUid());
        data.put("email", user.getEmail());
        data.put("role", role);

        db.collection(USERS_COLLECTION).document(user.getUid())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    isLoading.setValue(false);
                    navigationEvent.setValue(new Event<>(ROLE_DJ.equals(role)
                            ? Destination.DJ_HOME
                            : Destination.CLUBBER_HOME));
                })
                .addOnFailureListener(e -> {
                    isLoading.setValue(false);
                    errorEvent.setValue(new Event<>(e instanceof FirebaseNetworkException
                            ? "No connection. Check your network and try again."
                            : "Could not save your role. Please try again."));
                });
    }

    // -------------------------------------------------------------- errors

    private String mapAuthError(Exception e) {
        Log.e(TAG, "Auth error", e);
        if (e instanceof FirebaseNetworkException) {
            return "No connection. Check your network and try again.";
        }
        if (e instanceof FirebaseTooManyRequestsException) {
            return "Too many attempts. Please wait a few minutes and try again.";
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak. Use at least 6 characters.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No account found with this email. Try registering instead.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Invalid email or password.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists. Try logging in.";
        }
        if (e instanceof FirebaseAuthException) {
            String code = ((FirebaseAuthException) e).getErrorCode();
            if ("ERROR_OPERATION_NOT_ALLOWED".equals(code)) {
                // Developer-facing: the sign-in provider is switched off.
                return "This sign-in method is disabled. Enable it in Firebase "
                        + "Console → Authentication → Sign-in method.";
            }
            if ("ERROR_USER_DISABLED".equals(code)) {
                return "This account has been disabled.";
            }
            return "Authentication failed (" + code + "). Please try again.";
        }
        return "Authentication failed. Please try again.";
    }
}
