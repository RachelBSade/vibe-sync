package com.djconnect.ui.requests;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.djconnect.R;
import com.djconnect.model.Club;
import com.djconnect.model.SongRequest;
import com.djconnect.viewmodel.RequestViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class RequestQueueFragment extends Fragment {

    private RequestAdapter adapter;
    private RequestViewModel viewModel;
    private ViewStub vsEmptyState;
    private View inflatedEmptyState;
    private ProgressBar progressBar;
    private String currentDjId;
    private List<Club> clubList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_request_queue, container, false);

        vsEmptyState = view.findViewById(R.id.vsEmptyState);
        progressBar = view.findViewById(R.id.progressBar);
        RecyclerView recyclerView = view.findViewById(R.id.rvRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        currentDjId = FirebaseAuth.getInstance().getUid();

        adapter = new RequestAdapter(true, new RequestAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(SongRequest request) {
                viewModel.updateRequestStatus(currentDjId, request.getRequestId(), "ACCEPTED");
            }

            @Override
            public void onDecline(SongRequest request) {
                viewModel.updateRequestStatus(currentDjId, request.getRequestId(), "DECLINED");
            }

            @Override
            public void onVote(SongRequest request) {
                // Not used in DJ view
            }
        });

        recyclerView.setAdapter(adapter);

        view.findViewById(R.id.btnCheckIn).setOnClickListener(v -> showClubSelectionDialog());
        fetchClubs();

        return view;
    }

    private void fetchClubs() {
        FirebaseFirestore.getInstance().collection("clubs").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    clubList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        clubList.add(doc.toObject(Club.class));
                    }
                });
    }

    private void showClubSelectionDialog() {
        if (clubList.isEmpty()) {
            Toast.makeText(getContext(), "No clubs available", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] clubNames = new String[clubList.size()];
        for (int i = 0; i < clubList.size(); i++) {
            clubNames[i] = clubList.get(i).getName();
        }

        new android.app.AlertDialog.Builder(getContext())
                .setTitle("Select a Club to Check In")
                .setItems(clubNames, (dialog, which) -> {
                    Club selectedClub = clubList.get(which);
                    checkInToClub(selectedClub);
                })
                .show();
    }

    private void checkInToClub(Club club) {
        if (currentDjId == null) return;
        
        FirebaseFirestore.getInstance().collection("djs").document(currentDjId)
                .update("current_club_id", club.getClubId(), "is_live", true)
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "Checked in to " + club.getName(), Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Check-in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RequestViewModel.class);
        
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> 
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE)
        );

        if (currentDjId != null) {
            viewModel.init(currentDjId);
            viewModel.getRequests().observe(getViewLifecycleOwner(), requests -> {
                adapter.setRequests(requests != null ? requests : new ArrayList<>());
                updateEmptyState(requests);
            });
        }
    }

    private void updateEmptyState(List<SongRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            if (inflatedEmptyState == null) {
                inflatedEmptyState = vsEmptyState.inflate();
                TextView tvMessage = inflatedEmptyState.findViewById(R.id.tvEmptyMessage);
                tvMessage.setText(R.string.no_requests_yet);
            }
            inflatedEmptyState.setVisibility(View.VISIBLE);
        } else {
            if (inflatedEmptyState != null) {
                inflatedEmptyState.setVisibility(View.GONE);
            }
        }
    }
}