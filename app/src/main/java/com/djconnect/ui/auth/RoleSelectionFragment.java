package com.djconnect.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.djconnect.R;
import com.djconnect.viewmodel.AuthViewModel;
import com.google.android.material.snackbar.Snackbar;

/**
 * Lets a newly authenticated user pick their role. Persisting the role
 * (users/{uid}, merged — never overwritten) and deciding the next screen is
 * done by {@link AuthViewModel}; navigation happens via a lifecycle-safe
 * LiveData event, so there is no getView()/NPE window after async callbacks.
 */
public class RoleSelectionFragment extends Fragment {

    private AuthViewModel viewModel;
    private View loadingOverlay;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_role_selection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);

        view.findViewById(R.id.cardPartygoer).setOnClickListener(v ->
                viewModel.saveUserRole(AuthViewModel.ROLE_PARTYGOER));
        view.findViewById(R.id.cardDj).setOnClickListener(v ->
                viewModel.saveUserRole(AuthViewModel.ROLE_DJ));
        view.findViewById(R.id.cardClub).setOnClickListener(v ->
                viewModel.saveUserRole(AuthViewModel.ROLE_CLUB_OWNER));

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading ->
                loadingOverlay.setVisibility(Boolean.TRUE.equals(loading)
                        ? View.VISIBLE : View.GONE));

        viewModel.getErrorEvent().observe(getViewLifecycleOwner(), event -> {
            String message = event != null ? event.getContentIfNotHandled() : null;
            if (message != null && getView() != null) {
                Snackbar.make(getView(), message, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getNavigationEvent().observe(getViewLifecycleOwner(), event -> {
            AuthViewModel.Destination destination =
                    event != null ? event.getContentIfNotHandled() : null;
            if (destination == null) return;

            NavController navController = Navigation.findNavController(requireView());
            if (destination == AuthViewModel.Destination.DJ_HOME) {
                navController.navigate(R.id.action_roleSelection_to_requestQueue);
            } else if (destination == AuthViewModel.Destination.CLUBBER_HOME) {
                navController.navigate(R.id.action_roleSelection_to_djList);
            }
        });
    }
}
