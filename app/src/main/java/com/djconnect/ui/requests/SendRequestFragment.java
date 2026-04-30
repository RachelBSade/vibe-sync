package com.djconnect.ui.requests;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.djconnect.R;
import com.djconnect.model.SongRequest;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SendRequestFragment extends BottomSheetDialogFragment {

    private String djId;
    private TextInputEditText etSongTitle, etArtistName, etMessage;

    public static SendRequestFragment newInstance(String djId) {
        SendRequestFragment fragment = new SendRequestFragment();
        Bundle args = new Bundle();
        args.putString("dj_id", djId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            djId = getArguments().getString("dj_id");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_send_request, container, false);

        etSongTitle = view.findViewById(R.id.etSongTitle);
        etArtistName = view.findViewById(R.id.etArtistName);
        etMessage = view.findViewById(R.id.etMessage);
        Button btnSubmit = view.findViewById(R.id.btnSubmitRequest);

        btnSubmit.setOnClickListener(v -> submitRequest());

        return view;
    }

    private void submitRequest() {
        String title = etSongTitle.getText().toString().trim();
        String artist = etArtistName.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(artist)) {
            Toast.makeText(getContext(), "Please enter song title and artist", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getUid();
        if (userId == null) return;

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("requests").child(djId).push();
        String requestId = ref.getKey();

        SongRequest request = new SongRequest(requestId, userId, djId, title, artist, System.currentTimeMillis(), "PENDING");
        if (!TextUtils.isEmpty(message)) {
            request.setMessage(message);
        }

        ref.setValue(request).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(getContext(), "Request sent!", Toast.LENGTH_SHORT).show();
                dismiss();
            } else {
                Toast.makeText(getContext(), "Failed to send request", Toast.LENGTH_SHORT).show();
            }
        });
    }
}