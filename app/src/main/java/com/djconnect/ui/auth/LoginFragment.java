package com.djconnect.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException;
import androidx.credentials.exceptions.NoCredentialException;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.djconnect.R;
import com.djconnect.viewmodel.AuthViewModel;
import com.google.android.gms.common.SignInButton;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Entry screen. Pure UI: reads input, forwards to {@link AuthViewModel},
 * and reacts to LiveData (loading / error / navigation). If a session is
 * already cached, routing happens from here — not from MainActivity — so the
 * user always lands on the screen matching their Firestore role.
 */
public class LoginFragment extends Fragment {

    private static final String TAG = "LoginFragment";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private AuthViewModel viewModel;
    private CredentialManager credentialManager;
    private final Executor executor = Executors.newSingleThreadExecutor();

    private TextInputLayout emailLayout, passwordLayout;
    private TextInputEditText emailEditText, passwordEditText;
    private Button loginButton, registerButtonLink, forgotPasswordButton;
    private SignInButton googleLoginButton;
    private View loadingOverlay;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        credentialManager = CredentialManager.create(requireContext());

        emailLayout = view.findViewById(R.id.emailLayout);
        passwordLayout = view.findViewById(R.id.passwordLayout);
        emailEditText = view.findViewById(R.id.emailEditText);
        passwordEditText = view.findViewById(R.id.passwordEditText);
        loginButton = view.findViewById(R.id.loginButton);
        googleLoginButton = view.findViewById(R.id.googleLoginButton);
        registerButtonLink = view.findViewById(R.id.registerButtonLink);
        forgotPasswordButton = view.findViewById(R.id.forgotPasswordButton);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);

        loginButton.setOnClickListener(v -> attemptEmailLogin());
        googleLoginButton.setSize(SignInButton.SIZE_WIDE);
        googleLoginButton.setOnClickListener(v -> startGoogleSignIn());
        forgotPasswordButton.setOnClickListener(v -> attemptPasswordReset());
        registerButtonLink.setOnClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.action_loginFragment_to_registerFragment));

        observeViewModel();

        // Already signed in from a previous session? Route by Firestore role.
        if (savedInstanceState == null && viewModel.isSignedIn()) {
            viewModel.resolveDestination();
        }
    }

    // ------------------------------------------------------------ observers

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading ->
                loadingOverlay.setVisibility(Boolean.TRUE.equals(loading)
                        ? View.VISIBLE : View.GONE));

        viewModel.getErrorEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null) {
                showSnackbar(message);
            }
        });

        viewModel.getMessageEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null) {
                showSnackbar(message);
            }
        });

        viewModel.getNavigationEvent().observe(getViewLifecycleOwner(), event -> {
            AuthViewModel.Destination destination =
                    event != null ? event.getContentIfNotHandled() : null;
            if (destination == null) return;

            NavController navController = Navigation.findNavController(requireView());
            switch (destination) {
                case ROLE_SELECTION:
                    navController.navigate(R.id.action_loginFragment_to_roleSelectionFragment);
                    break;
                case DJ_HOME:
                    navController.navigate(R.id.action_loginFragment_to_requestQueue);
                    break;
                case CLUBBER_HOME:
                default:
                    navController.navigate(R.id.action_loginFragment_to_djList);
                    break;
            }
        });
    }

    // ---------------------------------------------------------- email login

    private void attemptEmailLogin() {
        String email = emailEditText.getText() != null
                ? emailEditText.getText().toString().trim() : "";
        String password = passwordEditText.getText() != null
                ? passwordEditText.getText().toString() : "";

        emailLayout.setError(null);
        passwordLayout.setError(null);

        boolean valid = true;
        if (TextUtils.isEmpty(email)) {
            emailLayout.setError(getString(R.string.error_email_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_email_invalid));
            valid = false;
        }
        if (TextUtils.isEmpty(password)) {
            passwordLayout.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            passwordLayout.setError(getString(R.string.error_password_short));
            valid = false;
        }
        if (!valid) return;

        viewModel.signInWithEmail(email, password);
    }

    private void attemptPasswordReset() {
        String email = emailEditText.getText() != null
                ? emailEditText.getText().toString().trim() : "";
        emailLayout.setError(null);
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_enter_email_first));
            return;
        }
        viewModel.sendPasswordReset(email);
    }

    // --------------------------------------------------------- google login

    private void startGoogleSignIn() {
        GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(getString(R.string.default_web_client_id))
                .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        credentialManager.getCredentialAsync(requireContext(), request, null, executor,
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        handleGoogleCredential(result.getCredential());
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        if (e instanceof GetCredentialCancellationException) {
                            return; // user dismissed the sheet — not an error
                        }
                        Log.e(TAG, "Credential Manager error", e);
                        // Actionable messages: the generic toast hid the real cause.
                        final int messageRes;
                        if (e instanceof NoCredentialException) {
                            messageRes = R.string.error_no_google_account;
                        } else if (e instanceof GetCredentialProviderConfigurationException) {
                            messageRes = R.string.error_google_config;
                        } else {
                            messageRes = R.string.error_google_sign_in;
                        }
                        showSnackbarOnUiThread(messageRes);
                    }
                });
    }

    private void handleGoogleCredential(Credential credential) {
        // Credential Manager delivers the Google ID token as a CustomCredential.
        if (credential instanceof CustomCredential
                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                        .equals(credential.getType())) {
            GoogleIdTokenCredential googleCredential =
                    GoogleIdTokenCredential.createFrom(((CustomCredential) credential).getData());
            viewModel.signInWithGoogleToken(googleCredential.getIdToken());
        } else {
            Log.w(TAG, "Unexpected credential type: " + credential.getType());
            showSnackbarOnUiThread(R.string.error_google_sign_in);
        }
    }

    // -------------------------------------------------------------- helpers

    private void showSnackbar(String message) {
        View view = getView();
        if (view != null) {
            Snackbar.make(view, message, Snackbar.LENGTH_LONG).show();
        }
    }

    private void showSnackbarOnUiThread(@StringRes int messageRes) {
        if (!isAdded()) return;
        requireActivity().runOnUiThread(() -> {
            if (isAdded()) {
                showSnackbar(getString(messageRes));
            }
        });
    }
}
