package com.djconnect.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

@IgnoreExtraProperties
public class SongRequest {
    private String requestId;
    private String clubberId;
    private String djId;
    private String songTitle;
    private String artistName;
    private long timestamp;
    private String status; // PENDING, PLAYED, REJECTED
    private int voteCount;
    private String message;
    private String genre;

    public SongRequest() {
        // Required for Firestore/Realtime DB
    }

    public SongRequest(String requestId, String clubberId, String djId, String songTitle, String artistName, long timestamp, String status) {
        this.requestId = requestId;
        this.clubberId = clubberId;
        this.djId = djId;
        this.songTitle = songTitle;
        this.artistName = artistName;
        this.timestamp = timestamp;
        this.status = status;
    }

    @PropertyName("genre")
    public String getGenre() { return genre; }
    @PropertyName("genre")
    public void setGenre(String genre) { this.genre = genre; }

    @PropertyName("message")
    public String getMessage() { return message; }
    @PropertyName("message")
    public void setMessage(String message) { this.message = message; }

    @PropertyName("request_id")
    public String getRequestId() { return requestId; }
    @PropertyName("request_id")
    public void setRequestId(String requestId) { this.requestId = requestId; }

    @PropertyName("clubber_id")
    public String getClubberId() { return clubberId; }
    @PropertyName("clubber_id")
    public void setClubberId(String clubberId) { this.clubberId = clubberId; }

    @PropertyName("dj_id")
    public String getDjId() { return djId; }
    @PropertyName("dj_id")
    public void setDjId(String djId) { this.djId = djId; }

    @PropertyName("song_title")
    public String getSongTitle() { return songTitle; }
    @PropertyName("song_title")
    public void setSongTitle(String songTitle) { this.songTitle = songTitle; }

    @PropertyName("artist_name")
    public String getArtistName() { return artistName; }
    @PropertyName("artist_name")
    public void setArtistName(String artistName) { this.artistName = artistName; }

    @PropertyName("timestamp")
    public long getTimestamp() { return timestamp; }
    @PropertyName("timestamp")
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @PropertyName("status")
    public String getStatus() { return status; }
    @PropertyName("status")
    public void setStatus(String status) { this.status = status; }

    @PropertyName("vote_count")
    public int getVoteCount() { return voteCount; }
    @PropertyName("vote_count")
    public void setVoteCount(int voteCount) { this.voteCount = voteCount; }
}