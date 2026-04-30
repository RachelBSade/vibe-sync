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
import java.util.List;

public class RequestViewModel extends ViewModel {

    private final MutableLiveData<List<SongRequest>> requestsLiveData = new MutableLiveData<>();
    private DatabaseReference djRequestsRef;
    private ValueEventListener listener;

    public void init(String djId) {
        if (djRequestsRef != null) return;
        
        djRequestsRef = FirebaseDatabase.getInstance().getReference("requests").child(djId);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<SongRequest> list = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    SongRequest request = ds.getValue(SongRequest.class);
                    if (request != null) {
                        list.add(request);
                    }
                }
                requestsLiveData.setValue(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        djRequestsRef.addValueEventListener(listener);
    }

    public LiveData<List<SongRequest>> getRequests() {
        return requestsLiveData;
    }

    public void updateRequestStatus(String djId, String requestId, String status) {
        FirebaseDatabase.getInstance().getReference("requests")
                .child(djId).child(requestId).child("status").setValue(status);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (djRequestsRef != null && listener != null) {
            djRequestsRef.removeEventListener(listener);
        }
    }
}