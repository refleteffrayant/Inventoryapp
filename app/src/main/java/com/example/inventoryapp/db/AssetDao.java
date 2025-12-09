package com.example.inventoryapp.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface AssetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Asset asset);

    @Update
    void update(Asset asset);

    @Query("SELECT * FROM asset_table ORDER BY assetId ASC")
    LiveData<List<Asset>> getAllAssets();

    @Query("SELECT * FROM asset_table WHERE assetId = :id LIMIT 1")
    LiveData<Asset> getAssetById(String id);

    @Query("SELECT * FROM asset_table WHERE name LIKE :searchQuery OR assetId LIKE :searchQuery")
    LiveData<List<Asset>> searchAssets(String searchQuery);
}