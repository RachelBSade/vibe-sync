package com.djconnect.ui.discover;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.djconnect.R;
import com.djconnect.model.Dj;
import com.djconnect.ui.requests.SendRequestFragment;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

public class DjDetailFragment extends Fragment {

    private Dj dj;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            dj = (Dj) getArguments().getSerializable("dj");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dj_detail, container, false);

        if (dj != null) {
            ImageView ivPhoto = view.findViewById(R.id.ivDjLargePhoto);
            TextView tvName = view.findViewById(R.id.tvDjDetailName);
            TextView tvPlayingAt = view.findViewById(R.id.tvPlayingAt);
            TextView tvBio = view.findViewById(R.id.tvDjBio);
            ChipGroup cgGenres = view.findViewById(R.id.cgDetailGenres);

            tvName.setText(dj.getName());
            tvBio.setText(dj.getBio());
            tvPlayingAt.setText(dj.getCurrentClubId() != null ?
                    "Playing tonight at: " + dj.getCurrentClubId() : "Not playing tonight");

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
                SendRequestFragment dialog = SendRequestFragment.newInstance(dj.getDjId());
                dialog.show(getChildFragmentManager(), "SendRequestFragment");
            });
        }

        return view;
    }
}