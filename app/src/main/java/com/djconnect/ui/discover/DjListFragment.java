package com.djconnect.ui.discover;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.djconnect.R;
import com.djconnect.viewmodel.DjViewModel;

public class DjListFragment extends Fragment {

    private DjAdapter adapter;
    private ProgressBar progressBar;
    private DjViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dj_list, container, false);

        progressBar = view.findViewById(R.id.progressBar);
        RecyclerView recyclerView = view.findViewById(R.id.rvDjs);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        adapter = new DjAdapter();
        recyclerView.setAdapter(adapter);

        adapter.setOnDjClickListener(dj -> {
            Bundle bundle = new Bundle();
            bundle.putSerializable("dj", dj);
            androidx.navigation.Navigation.findNavController(view).navigate(R.id.action_djList_to_djDetail, bundle);
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(DjViewModel.class);
        
        progressBar.setVisibility(View.VISIBLE);
        viewModel.getDjs().observe(getViewLifecycleOwner(), djs -> {
            progressBar.setVisibility(View.GONE);
            if (djs != null) {
                adapter.setDjs(djs);
            }
        });
    }
}