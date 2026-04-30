package com.djconnect.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

@IgnoreExtraProperties
public class Club {
    private String clubId;
    private String name;
    private String address;
    private double latitude;
    private double longitude;
    private String imageUrl;

    public Club() {
        // Required for Firestore
    }

    @PropertyName("club_id")
    public String getClubId() { return clubId; }
    @PropertyName("club_id")
    public void setClubId(String clubId) { this.clubId = clubId; }

    @PropertyName("name")
    public String getName() { return name; }
    @PropertyName("name")
    public void setName(String name) { this.name = name; }

    @PropertyName("address")
    public String getAddress() { return address; }
    @PropertyName("address")
    public void setAddress(String address) { this.address = address; }

    @PropertyName("latitude")
    public double getLatitude() { return latitude; }
    @PropertyName("latitude")
    public void setLatitude(double latitude) { this.latitude = latitude; }

    @PropertyName("longitude")
    public double getLongitude() { return longitude; }
    @PropertyName("longitude")
    public void setLongitude(double longitude) { this.longitude = longitude; }

    @PropertyName("image_url")
    public String getImageUrl() { return imageUrl; }
    @PropertyName("image_url")
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}