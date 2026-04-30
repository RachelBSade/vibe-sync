package com.djconnect.ui.requests;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.djconnect.R;
import com.djconnect.model.SongRequest;
import com.djconnect.viewmodel.RequestViewModel;
import com.google.firebase.auth.FirebaseAuth;

public class RequestQueueFragment extends Fragment {

    private RequestAdapter adapter;
    private RequestViewModel viewModel;
    private TextView tvEmpty;
    private String currentDjId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_request_queue, container, false);

        tvEmpty = view.findViewById(R.id.tvEmptyQueue);
        RecyclerView recyclerView = view.findViewById(R.id.rvRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        currentDjId = FirebaseAuth.getInstance().getUid();

        adapter = new RequestAdapter(new RequestAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(SongRequest request) {
                viewModel.updateRequestStatus(currentDjId, request.getRequestId(), "ACCEPTED");
            }

            @Override
            public void onDecline(SongRequest request) {
                viewModel.updateRequestStatus(currentDjId, request.getRequestId(), "DECLINED");
            }
        });

        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(RequestViewModel.class);
        if (currentDjId != null) {
            viewModel.init(currentDjId);
            viewModel.getRequests().observe(getViewLifecycleOwner(), requests -> {
                if (requests == null || requests.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    adapter.setRequests(new java.util.ArrayList<>());
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    adapter.setRequests(requests);
                }
            });
        }
    }
}