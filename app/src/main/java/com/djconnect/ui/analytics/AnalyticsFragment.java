package com.djconnect.ui.analytics;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.djconnect.R;
import com.djconnect.viewmodel.AnalyticsViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Map;

public class AnalyticsFragment extends Fragment {

    private AnalyticsViewModel viewModel;
    private TextView tvStats;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);
        tvStats = view.findViewById(R.id.tvStats);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String currentDjId = FirebaseAuth.getInstance().getUid();
        if (currentDjId == null) return;

        viewModel = new ViewModelProvider(this).get(AnalyticsViewModel.class);
        viewModel.init(currentDjId);
        viewModel.getGenreStats().observe(getViewLifecycleOwner(), stats -> {
            if (stats != null) {
                displayStats(stats);
            }
        });
    }

    private void displayStats(Map<String, Integer> stats) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            sb.append(entry.getKey()).append(": ").append(entry.getValue()).append(" votes\n");
        }
        tvStats.setText(sb.toString());
    }
}