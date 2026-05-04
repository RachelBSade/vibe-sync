package com.djconnect.ui.requests;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.djconnect.R;
import com.djconnect.model.SongRequest;

import java.util.ArrayList;
import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {

    private List<SongRequest> requests = new ArrayList<>();
    private final OnRequestActionListener listener;
    private final boolean isDjView;

    public interface OnRequestActionListener {
        void onAccept(SongRequest request);
        void onDecline(SongRequest request);
        void onVote(SongRequest request);
    }

    public RequestAdapter(boolean isDjView, OnRequestActionListener listener) {
        this.isDjView = isDjView;
        this.listener = listener;
    }

    public void setRequests(List<SongRequest> requests) {
        this.requests = requests;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        holder.bind(requests.get(position));
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    class RequestViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle, tvArtist, tvStatus, tvTime, tvVoteCount;
        private final Button btnAccept, btnDecline;
        private final ImageButton btnVote;
        private final LinearLayout llActions, llVote;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvReqSongTitle);
            tvArtist = itemView.findViewById(R.id.tvReqArtist);
            tvStatus = itemView.findViewById(R.id.tvReqStatus);
            tvTime = itemView.findViewById(R.id.tvReqTime);
            tvVoteCount = itemView.findViewById(R.id.tvVoteCount);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnDecline = itemView.findViewById(R.id.btnDecline);
            btnVote = itemView.findViewById(R.id.btnVote);
            llActions = itemView.findViewById(R.id.llActions);
            llVote = itemView.findViewById(R.id.llVote);
        }

        public void bind(SongRequest request) {
            tvTitle.setText(request.getSongTitle());
            tvArtist.setText(request.getArtistName());
            tvStatus.setText(request.getStatus());
            tvVoteCount.setText(String.valueOf(request.getVoteCount()));
            
            CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(request.getTimestamp(), 
                    System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS);
            tvTime.setText(timeAgo);

            if (isDjView) {
                llActions.setVisibility(View.VISIBLE);
                llVote.setVisibility(View.GONE);
                if ("PENDING".equals(request.getStatus())) {
                    btnAccept.setVisibility(View.VISIBLE);
                    btnDecline.setVisibility(View.VISIBLE);
                } else {
                    btnAccept.setVisibility(View.GONE);
                    btnDecline.setVisibility(View.GONE);
                }
            } else {
                llActions.setVisibility(View.GONE);
                llVote.setVisibility(View.VISIBLE);
                btnVote.setEnabled("PENDING".equals(request.getStatus()));
            }

            btnAccept.setOnClickListener(v -> listener.onAccept(request));
            btnDecline.setOnClickListener(v -> listener.onDecline(request));
            btnVote.setOnClickListener(v -> listener.onVote(request));
        }
    }
}