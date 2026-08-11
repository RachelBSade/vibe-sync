package com.djconnect.ui.discover;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.djconnect.R;
import com.djconnect.util.NetworkMonitor;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Collections;

/**
 * Single-activity navigation shell. Contains NO auth or business logic:
 * the start destination is LoginFragment, which routes signed-in users to
 * their role's home screen via AuthViewModel. This activity only wires up
 * the NavController, bottom navigation visibility, connectivity feedback,
 * and the FCM token refresh.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private Snackbar networkSnackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupNavigation();
        setupNetworkMonitor();
        refreshFcmToken();
    }

    private void setupNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);

        // With FragmentContainerView, the NavController must be obtained from
        // the NavHostFragment (not Navigation.findNavController) in onCreate.
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) {
            throw new IllegalStateException(
                    "NavHostFragment not found — check activity_main.xml");
        }

        NavController navController = navHostFragment.getNavController();
        NavigationUI.setupWithNavController(bottomNav, navController);

        // Bottom navigation is hidden across the whole auth flow.
        navController.addOnDestinationChangedListener((controller, destination, args) -> {
            int id = destination.getId();
            boolean isAuthScreen = id == R.id.loginFragment
                    || id == R.id.registerFragment
                    || id == R.id.roleSelectionFragment;
            bottomNav.setVisibility(isAuthScreen ? View.GONE : View.VISIBLE);
        });
    }

    private void setupNetworkMonitor() {
        NetworkMonitor networkMonitor = new NetworkMonitor(this);
        networkMonitor.observeConnection().observe(this, isConnected -> {
            if (Boolean.FALSE.equals(isConnected)) {
                networkSnackbar = Snackbar.make(findViewById(android.R.id.content),
                        R.string.no_connection_msg, Snackbar.LENGTH_INDEFINITE);
                networkSnackbar.show();
            } else if (networkSnackbar != null && networkSnackbar.isShown()) {
                networkSnackbar.dismiss();
                Snackbar.make(findViewById(android.R.id.content),
                        R.string.back_online, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    /** Fetches the FCM token and stores it on the user's profile (merge). */
    private void refreshFcmToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                return;
            }
            String token = task.getResult();
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null && token != null) {
                FirebaseFirestore.getInstance().collection("users")
                        .document(user.getUid())
                        .set(Collections.singletonMap("fcm_token", token),
                                SetOptions.merge())
                        .addOnFailureListener(e ->
                                Log.w(TAG, "Failed to store FCM token", e));
            }
        });
    }
}
