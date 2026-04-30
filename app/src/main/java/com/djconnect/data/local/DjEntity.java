package com.djconnect.data.local;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "djs")
public class DjEntity {
    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "dj_id")
    public String djId;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "bio")
    public String bio;

    @ColumnInfo(name = "genres")
    public String genres; // Stored as comma-separated string

    @ColumnInfo(name = "rating")
    public double rating;

    @ColumnInfo(name = "is_live")
    public boolean isLive;

    @ColumnInfo(name = "current_club_id")
    public String currentClubId;

    @ColumnInfo(name = "profile_image_url")
    public String profileImageUrl;
}