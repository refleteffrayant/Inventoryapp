package com.example.inventoryapp.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "asset_table")
public class Asset {

    @PrimaryKey
    @NonNull
    public String assetId;

    public String name;
    public String description;
    public String location;
    public String status;
    public String responsiblePerson;
    public long lastChecked;

    public Asset(@NonNull String assetId, String name, String description, String location, String status, String responsiblePerson, long lastChecked) {
        this.assetId = assetId;
        this.name = name;
        this.description = description;
        this.location = location;
        this.status = status;
        this.responsiblePerson = responsiblePerson;
        this.lastChecked = lastChecked;
    }
}