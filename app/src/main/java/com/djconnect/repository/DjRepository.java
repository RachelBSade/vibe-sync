package com.djconnect.repository;

import android.content.Context;
import android.location.Location;
import android.text.TextUtils;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.djconnect.data.local.AppDatabase;
import com.djconnect.data.local.DjDao;
import com.djconnect.data.local.DjEntity;
import com.djconnect.model.Club;
import com.djconnect.model.Dj;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DjRepository {
    private final CollectionReference djsRef;
    private final CollectionReference clubsRef;
    private final DjDao djDao;
    private final ExecutorService executorService;

    public DjRepository(Context context) {
        this(FirebaseFirestore.getInstance(),
             AppDatabase.getDatabase(context).djDao(),
             Executors.newFixedThreadPool(4));
    }

    public DjRepository(FirebaseFirestore db, DjDao djDao, ExecutorService executorService) {
        this.djsRef = db.collection("djs");
        this.clubsRef = db.collection("clubs");
        this.djDao = djDao;
        this.executorService = executorService;
    }

    public LiveData<List<Dj>> getAllDjs() {
        MediatorLiveData<List<Dj>> result = new MediatorLiveData<>();
        
        LiveData<List<DjEntity>> localData = djDao.getAllDjs();
        result.addSource(localData, entities -> {
            if (entities != null) {
                result.setValue(convertToModels(entities));
            }
        });

        djsRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<DjEntity> entities = new ArrayList<>();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Dj dj = document.toObject(Dj.class);
                    entities.add(convertToEntity(dj));
                }
                
                executorService.execute(() -> {
                    djDao.deleteAll();
                    djDao.insertAll(entities);
                });
            }
        });

        return result;
    }

    public LiveData<List<Dj>> getDjsSortedByDistance(Location userLocation) {
        MediatorLiveData<List<Dj>> result = new MediatorLiveData<>();

        // First, fetch all clubs to get their coordinates
        clubsRef.get().addOnSuccessListener(clubSnapshots -> {
            Map<String, Club> clubMap = new HashMap<>();
            for (QueryDocumentSnapshot doc : clubSnapshots) {
                Club club = doc.toObject(Club.class);
                clubMap.put(club.getClubId(), club);
            }

            // Then, fetch all DJs
            djsRef.get().addOnSuccessListener(djSnapshots -> {
                List<Dj> djList = new ArrayList<>();
                for (QueryDocumentSnapshot doc : djSnapshots) {
                    Dj dj = doc.toObject(Dj.class);
                    
                    if (userLocation != null && dj.getCurrentClubId() != null) {
                        Club club = clubMap.get(dj.getCurrentClubId());
                        if (club != null) {
                            float[] results = new float[1];
                            Location.distanceBetween(userLocation.getLatitude(), userLocation.getLongitude(),
                                    club.getLatitude(), club.getLongitude(), results);
                            dj.setDistance(results[0]);
                        } else {
                            dj.setDistance(Float.MAX_VALUE);
                        }
                    } else {
                        dj.setDistance(Float.MAX_VALUE);
                    }
                    djList.add(dj);
                }

                // Sort by distance
                Collections.sort(djList, (d1, d2) -> Float.compare(d1.getDistance(), d2.getDistance()));
                result.setValue(djList);
            });
        });

        return result;
    }

    private DjEntity convertToEntity(Dj dj) {
        DjEntity entity = new DjEntity();
        entity.djId = dj.getDjId();
        entity.name = dj.getName();
        entity.bio = dj.getBio();
        if (dj.getGenres() != null) {
            entity.genres = TextUtils.join(",", dj.getGenres());
        }
        entity.rating = dj.getRating();
        entity.isLive = dj.isLive();
        entity.currentClubId = dj.getCurrentClubId();
        entity.profileImageUrl = dj.getProfileImageUrl();
        return entity;
    }

    private List<Dj> convertToModels(List<DjEntity> entities) {
        List<Dj> djList = new ArrayList<>();
        for (DjEntity entity : entities) {
            Dj dj = new Dj();
            dj.setDjId(entity.djId);
            dj.setName(entity.name);
            dj.setBio(entity.bio);
            if (entity.genres != null) {
                dj.setGenres(Arrays.asList(entity.genres.split(",")));
            }
            dj.setRating(entity.rating);
            dj.setLive(entity.isLive);
            dj.setCurrentClubId(entity.currentClubId);
            dj.setProfileImageUrl(entity.profileImageUrl);
            djList.add(dj);
        }
        return djList;
    }
}