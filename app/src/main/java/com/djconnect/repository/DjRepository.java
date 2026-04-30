package com.djconnect.repository;

import android.content.Context;
import android.text.TextUtils;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.djconnect.data.local.AppDatabase;
import com.djconnect.data.local.DjDao;
import com.djconnect.data.local.DjEntity;
import com.djconnect.model.Dj;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DjRepository {
    private final FirebaseFirestore db;
    private final CollectionReference djsRef;
    private final DjDao djDao;
    private final ExecutorService executorService;

    public DjRepository(Context context) {
        db = FirebaseFirestore.getInstance();
        djsRef = db.collection("djs");
        djDao = AppDatabase.getDatabase(context).djDao();
        executorService = Executors.newFixedThreadPool(4);
    }

    public LiveData<List<Dj>> getAllDjs() {
        MediatorLiveData<List<Dj>> result = new MediatorLiveData<>();
        
        // 1. Load from Room first
        LiveData<List<DjEntity>> localData = djDao.getAllDjs();
        result.addSource(localData, entities -> {
            if (entities != null) {
                result.setValue(convertToModels(entities));
            }
        });

        // 2. Fetch from Firestore and update Room
        djsRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<Dj> djList = new ArrayList<>();
                List<DjEntity> entities = new ArrayList<>();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Dj dj = document.toObject(Dj.class);
                    djList.add(dj);
                    entities.add(convertToEntity(dj));
                }
                
                // Update local cache
                executorService.execute(() -> {
                    djDao.deleteAll();
                    djDao.insertAll(entities);
                });
            }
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