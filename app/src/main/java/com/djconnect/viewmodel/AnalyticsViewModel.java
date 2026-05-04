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
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AnalyticsViewModel extends ViewModel {

    private final MutableLiveData<Map<String, Integer>> genreStatsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Map<Integer, Integer>> requestsPerHourLiveData = new MutableLiveData<>();
    private DatabaseReference djRequestsRef;
    private ValueEventListener listener;

    public void init(String djId) {
        if (djRequestsRef != null) return;

        djRequestsRef = FirebaseDatabase.getInstance().getReference("requests").child(djId);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<String, Integer> genreStats = new HashMap<>();
                Map<Integer, Integer> hourlyStats = new TreeMap<>(); // Sorted by hour

                for (DataSnapshot ds : snapshot.getChildren()) {
                    SongRequest request = ds.getValue(SongRequest.class);
                    if (request != null) {
                        // Genre stats
                        if (request.getGenre() != null) {
                            String genre = request.getGenre();
                            int votes = request.getVoteCount();
                            genreStats.put(genre, genreStats.getOrDefault(genre, 0) + votes);
                        }

                        // Hourly stats
                        Calendar cal = Calendar.getInstance();
                        cal.setTimeInMillis(request.getTimestamp());
                        int hour = cal.get(Calendar.HOUR_OF_DAY);
                        hourlyStats.put(hour, hourlyStats.getOrDefault(hour, 0) + 1);
                    }
                }
                genreStatsLiveData.setValue(sortStats(genreStats));
                requestsPerHourLiveData.setValue(hourlyStats);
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

    public LiveData<Map<Integer, Integer>> getRequestsPerHour() {
        return requestsPerHourLiveData;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (djRequestsRef != null && listener != null) {
            djRequestsRef.removeEventListener(listener);
        }
    }
}