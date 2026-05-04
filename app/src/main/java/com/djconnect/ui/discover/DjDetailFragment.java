package com.djconnect.ui.discover;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.djconnect.R;
import com.djconnect.model.Dj;
import com.djconnect.model.SongRequest;
import com.djconnect.ui.requests.RequestAdapter;
import com.djconnect.ui.requests.SendRequestFragment;
import com.djconnect.viewmodel.RequestViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class DjDetailFragment extends Fragment {

    private Dj dj;
    private RequestAdapter adapter;
    private RequestViewModel requestViewModel;
    private SharedPreferences prefs;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dj = (Dj) getArguments().getSerializable("dj");
        }
        prefs = requireActivity().getSharedPreferences("vibe_sync_votes", Context.MODE_PRIVATE);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dj_detail, container, false);

        if (dj != null) {
            setupViews(view);
            setupRecyclerView(view);
        }

        return view;
    }

    private void setupViews(View view) {
        ImageView ivPhoto = view.findViewById(R.id.ivDjLargePhoto);
        TextView tvName = view.findViewById(R.id.tvDjDetailName);
        TextView tvPlayingAt = view.findViewById(R.id.tvPlayingAt);
        TextView tvBio = view.findViewById(R.id.tvDjBio);
        ChipGroup cgGenres = view.findViewById(R.id.cgDetailGenres);

        tvName.setText(dj.getName());
        tvBio.setText(dj.getBio());
        
        if (dj.getCurrentClubId() != null) {
            tvPlayingAt.setText(getString(R.string.playing_at_format, dj.getCurrentClubId()));
        } else {
            tvPlayingAt.setText(getString(R.string.not_playing_tonight));
        }

        Glide.with(this)
                .load(dj.getProfileImageUrl())
                .placeholder(R.drawable.ic_default_dj)
                .into(ivPhoto);

        if (dj.getGenres() != null) {
            for (String genre : dj.getGenres()) {
                Chip chip = new Chip(getContext());
                chip.setText(genre);
                cgGenres.addView(chip);
            }
        }
        
        view.findViewById(R.id.fabSendRequest).setOnClickListener(v -> {
            ArrayList<String> genreList = dj.getGenres() != null ? 
                    new ArrayList<>(dj.getGenres()) : new ArrayList<>();
            SendRequestFragment dialog = SendRequestFragment.newInstance(dj.getDjId(), genreList);
            dialog.show(getChildFragmentManager(), "SendRequestFragment");
        });
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.rvDjDetailRequests);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        adapter = new RequestAdapter(false, new RequestAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(SongRequest request) {}
            @Override
            public void onDecline(SongRequest request) {}

            @Override
            public void onVote(SongRequest request) {
                handleVote(request);
            }
        });
        
        recyclerView.setAdapter(adapter);

        requestViewModel = new ViewModelProvider(this).get(RequestViewModel.class);
        requestViewModel.init(dj.getDjId());
        requestViewModel.getRequests().observe(getViewLifecycleOwner(), requests -> {
            if (requests != null) {
                adapter.setRequests(requests);
            }
        });
    }

    private void handleVote(SongRequest request) {
        Set<String> votedIds = prefs.getStringSet("voted_requests", new HashSet<>());
        if (votedIds.contains(request.getRequestId())) {
            Toast.makeText(getContext(), "You already voted for this song!", Toast.LENGTH_SHORT).show();
            return;
        }

        requestViewModel.voteRequest(dj.getDjId(), request.getRequestId());
        
        Set<String> newVotedIds = new HashSet<>(votedIds);
        newVotedIds.add(request.getRequestId());
        prefs.edit().putStringSet("voted_requests", newVotedIds).apply();
        
        Toast.makeText(getContext(), "Vote added!", Toast.LENGTH_SHORT).show();
    }
}