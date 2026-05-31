package com.djconnect.ui.discover;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.djconnect.R;
import com.djconnect.model.Dj;
import com.djconnect.viewmodel.DjViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import android.Manifest;
import android.content.pm.PackageManager;
import android.view.ViewStub;
import android.widget.TextView;

import java.util.List;

public class DjListFragment extends Fragment {

    private DjAdapter adapter;
    private ProgressBar progressBar;
    private ViewStub vsEmptyState;
    private View inflatedEmptyState;
    private DjViewModel viewModel;
    private FusedLocationProviderClient fusedLocationClient;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        fetchDjsWithLocation();
                    } else {
                        fetchDjsWithoutLocation();
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dj_list, container, false);

        progressBar = view.findViewById(R.id.progressBar);
        vsEmptyState = view.findViewById(R.id.vsEmptyState);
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
        
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> 
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE)
        );

        checkLocationPermission();
    }

    private void updateEmptyState(List<Dj> djs) {
        if (djs == null || djs.isEmpty()) {
            if (inflatedEmptyState == null) {
                inflatedEmptyState = vsEmptyState.inflate();
                TextView tvMessage = inflatedEmptyState.findViewById(R.id.tvEmptyMessage);
                tvMessage.setText(R.string.no_djs_found);
            }
            inflatedEmptyState.setVisibility(View.VISIBLE);
        } else {
            if (inflatedEmptyState != null) {
                inflatedEmptyState.setVisibility(View.GONE);
            }
        }
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fetchDjsWithLocation();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void fetchDjsWithLocation() {
        viewModel.setLoading(true);
        try {
            fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                if (location != null) {
                    viewModel.getDjsSortedByDistance(location).observe(getViewLifecycleOwner(), djs -> {
                        viewModel.setLoading(false);
                        adapter.setDjs(djs);
                        updateEmptyState(djs);
                    });
                } else {
                    fetchDjsWithoutLocation();
                }
            });
        } catch (SecurityException e) {
            fetchDjsWithoutLocation();
        }
    }

    private void fetchDjsWithoutLocation() {
        viewModel.setLoading(true);
        viewModel.getDjs().observe(getViewLifecycleOwner(), djs -> {
            viewModel.setLoading(false);
            adapter.setDjs(djs);
            updateEmptyState(djs);
        });
    }
}