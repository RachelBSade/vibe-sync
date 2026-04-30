package com.djconnect.model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import com.google.firebase.firestore.PropertyName;

@IgnoreExtraProperties
public class User {
    private String userId;
    private String email;
    private String displayName;
    private String profileImageUrl;
    private String role;
    private String fcmToken;

    public User() {
        // Required for Firestore
    }

    public User(String userId, String email, String displayName, String role) {
        this.userId = userId;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
    }

    @PropertyName("user_id")
    public String getUserId() { return userId; }
    @PropertyName("user_id")
    public void setUserId(String userId) { this.userId = userId; }

    @PropertyName("email")
    public String getEmail() { return email; }
    @PropertyName("email")
    public void setEmail(String email) { this.email = email; }

    @PropertyName("display_name")
    public String getDisplayName() { return displayName; }
    @PropertyName("display_name")
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    @PropertyName("profile_image_url")
    public String getProfileImageUrl() { return profileImageUrl; }
    @PropertyName("profile_image_url")
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    @PropertyName("role")
    public String getRole() { return role; }
    @PropertyName("role")
    public void setRole(String role) { this.role = role; }

    @PropertyName("fcm_token")
    public String getFcmToken() { return fcmToken; }
    @PropertyName("fcm_token")
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
}