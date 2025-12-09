package com.example.inventoryapp;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.inventoryapp.db.AppDatabase;
import com.example.inventoryapp.db.Asset;
import com.example.inventoryapp.db.AssetDao;
import java.util.List;

public class AssetViewModel extends AndroidViewModel {

    private AssetDao mAssetDao;
    private LiveData<List<Asset>> mAllAssets;

    public AssetViewModel(@NonNull Application application) {
        super(application);
        AppDatabase db = AppDatabase.getDatabase(application);
        mAssetDao = db.assetDao();
        mAllAssets = mAssetDao.getAllAssets();
    }

    public LiveData<List<Asset>> getAllAssets() {
        return mAllAssets;
    }

    public LiveData<Asset> getAssetById(String id) {
        return mAssetDao.getAssetById(id);
    }

    public void insert(Asset asset) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mAssetDao.insert(asset);
        });
    }

    public void update(Asset asset) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mAssetDao.update(asset);
        });
    }
}