package com.djconnect.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.djconnect.model.SongRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsViewModel extends ViewModel {

    private final MutableLiveData<Map<String, Integer>> genreStatsLiveData = new MutableLiveData<>();
    private DatabaseReference djRequestsRef;
    private ValueEventListener listener;

    public void init(String djId) {
        if (djRequestsRef != null) return;

        djRequestsRef = FirebaseDatabase.getInstance().getReference("requests").child(djId);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<String, Integer> stats = new HashMap<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    SongRequest request = ds.getValue(SongRequest.class);
                    if (request != null && request.getGenre() != null) {
                        String genre = request.getGenre();
                        int votes = request.getVoteCount();
                        stats.put(genre, stats.getOrDefault(genre, 0) + votes);
                    }
                }
                genreStatsLiveData.setValue(sortStats(stats));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        djRequestsRef.addValueEventListener(listener);
    }

    private Map<String, Integer> sortStats(Map<String, Integer> stats) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(stats.entrySet());
        list.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        Map<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : list) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    public LiveData<Map<String, Integer>> getGenreStats() {
        return genreStatsLiveData;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (djRequestsRef != null && listener != null) {
            djRequestsRef.removeEventListener(listener);
        }
    }
}