package com.djconnect.ui.discover;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.djconnect.R;
import com.djconnect.model.Dj;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class DjAdapter extends RecyclerView.Adapter<DjAdapter.DjViewHolder> {

    private List<Dj> djs = new ArrayList<>();
    private OnDjClickListener listener;

    public interface OnDjClickListener {
        void onDjClick(Dj dj);
    }

    public void setOnDjClickListener(OnDjClickListener listener) {
        this.listener = listener;
    }

    public void setDjs(List<Dj> djs) {
        this.djs = djs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DjViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dj, parent, false);
        return new DjViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DjViewHolder holder, int position) {
        Dj dj = djs.get(position);
        holder.bind(dj);
    }

    @Override
    public int getItemCount() {
        return djs.size();
    }

    public class DjViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivPhoto;
        private final TextView tvName;
        private final TextView tvClub;
        private final ChipGroup cgGenres;

        public DjViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.ivDjPhoto);
            tvName = itemView.findViewById(R.id.tvDjName);
            tvClub = itemView.findViewById(R.id.tvClubName);
            cgGenres = itemView.findViewById(R.id.cgGenres);

            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onDjClick(djs.get(position));
                }
            });
        }

        public void bind(Dj dj) {
            tvName.setText(dj.getName());
            tvClub.setText(dj.getCurrentClubId() != null ? "Playing at: " + dj.getCurrentClubId() : "Not playing right now");
            
            Glide.with(itemView.getContext())
                    .load(dj.getProfileImageUrl())
                    .placeholder(R.drawable.ic_default_dj)
                    .error(R.drawable.ic_default_dj)
                    .into(ivPhoto);

            cgGenres.removeAllViews();
            if (dj.getGenres() != null) {
                for (String genre : dj.getGenres()) {
                    Chip chip = new Chip(itemView.getContext());
                    chip.setText(genre);
                    chip.setClickable(false);
                    chip.setCheckable(false);
                    cgGenres.addView(chip);
                }
            }
        }
    }
}