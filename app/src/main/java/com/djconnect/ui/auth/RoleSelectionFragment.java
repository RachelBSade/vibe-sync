package com.djconnect.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.djconnect.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RoleSelectionFragment extends Fragment {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ProgressBar progressBar;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_role_selection, container, false);

        progressBar = view.findViewById(R.id.roleProgressBar);
        
        view.findViewById(R.id.cardPartygoer).setOnClickListener(v -> saveRole("partygoer"));
        view.findViewById(R.id.cardDj).setOnClickListener(v -> saveRole("dj"));
        view.findViewById(R.id.cardClub).setOnClickListener(v -> saveRole("club_owner"));

        return view;
    }

    private void saveRole(String role) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> userData = new HashMap<>();
        userData.put("role", role);
        userData.put("email", user.getEmail());
        userData.put("user_id", user.getUid());

        db.collection("users").document(user.getUid())
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Role saved: " + role, Toast.LENGTH_SHORT).show();
                    
                    if (role.equals("dj")) {
                        Navigation.findNavController(getView()).navigate(R.id.action_roleSelection_to_requestQueue);
                    } else {
                        Navigation.findNavController(getView()).navigate(R.id.action_roleSelection_to_djList);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}