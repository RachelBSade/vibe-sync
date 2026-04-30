package com.djconnect.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

@IgnoreExtraProperties
public class Vote {
    private String voteId;
    private String requestId;
    private String userId;
    private boolean isUpvote;

    public Vote() {
        // Required for Firestore
    }

    @PropertyName("vote_id")
    public String getVoteId() { return voteId; }
    @PropertyName("vote_id")
    public void setVoteId(String voteId) { this.voteId = voteId; }

    @PropertyName("request_id")
    public String getRequestId() { return requestId; }
    @PropertyName("request_id")
    public void setRequestId(String requestId) { this.requestId = requestId; }

    @PropertyName("user_id")
    public String getUserId() { return userId; }
    @PropertyName("user_id")
    public void setUserId(String userId) { this.userId = userId; }

    @PropertyName("is_upvote")
    public boolean isUpvote() { return isUpvote; }
    @PropertyName("is_upvote")
    public void setUpvote(boolean upvote) { isUpvote = upvote; }
}