package com.djconnect.viewmodel;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.djconnect.model.SongRequest;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class RequestViewModel extends ViewModel {

    private final MutableLiveData<List<SongRequest>> requestsLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private DatabaseReference djRequestsRef;
    private ValueEventListener listener;

    public void init(String djId) {
        if (djRequestsRef != null) return;
        
        isLoading.setValue(true);
        djRequestsRef = FirebaseDatabase.getInstance().getReference("requests").child(djId);
        listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                isLoading.setValue(false);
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
                isLoading.setValue(false);
            }
        };
        djRequestsRef.addValueEventListener(listener);
    }

    public LiveData<List<SongRequest>> getRequests() {
        return requestsLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void updateRequestStatus(String djId, String requestId, String status) {
        FirebaseDatabase.getInstance().getReference("requests")
                .child(djId).child(requestId).child("status").setValue(status);
    }

    public void voteRequest(String djId, String requestId) {
        DatabaseReference voteRef = FirebaseDatabase.getInstance().getReference("requests")
                .child(djId).child(requestId).child("vote_count");
        
        voteRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Integer count = currentData.getValue(Integer.class);
                if (count == null) {
                    currentData.setValue(1);
                } else {
                    currentData.setValue(count + 1);
                }
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (djRequestsRef != null && listener != null) {
            djRequestsRef.removeEventListener(listener);
        }
    }
}