package com.djconnect.viewmodel;

import android.app.Application;
import android.location.Location;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.djconnect.model.Dj;
import com.djconnect.repository.DjRepository;

import java.util.List;

public class DjViewModel extends AndroidViewModel {
    private final DjRepository repository;
    private final LiveData<List<Dj>> djs;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public DjViewModel(@NonNull Application application) {
        super(application);
        repository = new DjRepository(application);
        djs = repository.getAllDjs();
    }

    public LiveData<List<Dj>> getDjs() {
        return djs;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    public LiveData<List<Dj>> getDjsSortedByDistance(Location location) {
        return repository.getDjsSortedByDistance(location);
    }
}