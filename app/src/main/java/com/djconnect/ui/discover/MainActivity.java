package com.djconnect.ui.discover;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.djconnect.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.djconnect.util.NetworkMonitor;
import com.google.android.material.color.DynamicColors;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessaging;
import android.util.Log;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private Snackbar networkSnackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        DynamicColors.applyToActivitiesIfAvailable(getApplication());
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupNetworkMonitor();
        fetchFcmToken();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        
        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(bottomNav, navController);

            // Auth state navigation
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                // User is logged in, navigate to main screen and clear backstack
                navController.navigate(R.id.djListFragment, null, 
                    new NavOptions.Builder()
                        .setPopUpTo(R.id.loginFragment, true)
                        .build());
            }

            // Hide bottom navigation on auth screens
            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getId() == R.id.loginFragment || 
                    destination.getId() == R.id.roleSelectionFragment) {
                    bottomNav.setVisibility(View.GONE);
                } else {
                    bottomNav.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private void setupNetworkMonitor() {
        NetworkMonitor networkMonitor = new NetworkMonitor(this);
        networkMonitor.observeConnection().observe(this, isConnected -> {
            if (!isConnected) {
                networkSnackbar = Snackbar.make(findViewById(android.R.id.content),
                        R.string.no_connection_msg,
                        Snackbar.LENGTH_INDEFINITE);
                networkSnackbar.show();
            } else {
                if (networkSnackbar != null && networkSnackbar.isShown()) {
                    networkSnackbar.dismiss();
                    Snackbar.make(findViewById(android.R.id.content), R.string.back_online, Snackbar.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void fetchFcmToken() {
        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                    return;
                }

                // Get new FCM registration token
                String token = task.getResult();
                Log.d("FCM_TOKEN", "Your Token: " + token);
            });
    }
}