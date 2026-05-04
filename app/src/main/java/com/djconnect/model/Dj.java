package com.djconnect.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;
import java.io.Serializable;
import java.util.List;

@IgnoreExtraProperties
public class Dj implements Serializable {
    private String djId;
    private String name;
    private String bio;
    private List<String> genres;
    private double rating;
    private boolean isLive;
    private String currentClubId;
    private String profileImageUrl;
    private float distance;

    public Dj() {
        // Required for Firestore
    }

    public float getDistance() { return distance; }
    public void setDistance(float distance) { this.distance = distance; }

    @PropertyName("dj_id")
    public String getDjId() { return djId; }
    @PropertyName("dj_id")
    public void setDjId(String djId) { this.djId = djId; }

    @PropertyName("name")
    public String getName() { return name; }
    @PropertyName("name")
    public void setName(String name) { this.name = name; }

    @PropertyName("bio")
    public String getBio() { return bio; }
    @PropertyName("bio")
    public void setBio(String bio) { this.bio = bio; }

    @PropertyName("genres")
    public List<String> getGenres() { return genres; }
    @PropertyName("genres")
    public void setGenres(List<String> genres) { this.genres = genres; }

    @PropertyName("rating")
    public double getRating() { return rating; }
    @PropertyName("rating")
    public void setRating(double rating) { this.rating = rating; }

    @PropertyName("is_live")
    public boolean isLive() { return isLive; }
    @PropertyName("is_live")
    public void setLive(boolean live) { isLive = live; }

    @PropertyName("current_club_id")
    public String getCurrentClubId() { return currentClubId; }
    @PropertyName("current_club_id")
    public void setCurrentClubId(String currentClubId) { this.currentClubId = currentClubId; }

    @PropertyName("profile_image_url")
    public String getProfileImageUrl() { return profileImageUrl; }
    @PropertyName("profile_image_url")
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
}