package com.example.inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.inventoryapp.db.Asset;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private AssetViewModel assetViewModel;
    public static final int SCAN_REQUEST = 1;
    public static final int EDIT_REQUEST = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FloatingActionButton buttonScan = findViewById(R.id.button_scan);
        FloatingActionButton buttonExport = findViewById(R.id.button_export);

        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        final AssetAdapter adapter = new AssetAdapter();
        recyclerView.setAdapter(adapter);

        assetViewModel = new ViewModelProvider(this).get(AssetViewModel.class);
        assetViewModel.getAllAssets().observe(this, new Observer<List<Asset>>() {
            @Override
            public void onChanged(List<Asset> assets) {
                adapter.setAssets(assets);
            }
        });

        buttonScan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ScanActivity.class);
                startActivityForResult(intent, SCAN_REQUEST);
            }
        });

        buttonExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportToCSV();
            }
        });

        adapter.setOnItemClickListener(new AssetAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Asset asset) {
                Intent intent = new Intent(MainActivity.this, EditAssetActivity.class);
                intent.putExtra(EditAssetActivity.EXTRA_ID, asset.assetId);
                intent.putExtra(EditAssetActivity.EXTRA_NAME, asset.name);
                intent.putExtra(EditAssetActivity.EXTRA_STATUS, asset.status);
                intent.putExtra(EditAssetActivity.EXTRA_LOC, asset.location);
                startActivityForResult(intent, EDIT_REQUEST);
            }
        });
    }

    private void exportToCSV() {
        try {
            File file = new File(getExternalFilesDir(null), "inventory_report.csv");
            FileWriter writer = new FileWriter(file);
            writer.append("ID,Name,Status,Location\n");

            List<Asset> assets = assetViewModel.getAllAssets().getValue();
            if (assets != null) {
                for (Asset a : assets) {
                    writer.append(a.assetId).append(",")
                            .append(a.name).append(",")
                            .append(a.status).append(",")
                            .append(a.location).append("\n");
                }
            }
            writer.flush();
            writer.close();
            Toast.makeText(this, "Saved: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error exporting CSV", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SCAN_REQUEST && resultCode == RESULT_OK) {
            String id = data.getStringExtra("scanned_id");

            assetViewModel.getAssetById(id).observe(this, new Observer<Asset>() {
                @Override
                public void onChanged(Asset asset) {
                    assetViewModel.getAssetById(id).removeObserver(this);
                    if (asset == null) {
                        Asset newAsset = new Asset(id, "New Asset", "", "Warehouse", "Свободен", "None", System.currentTimeMillis());
                        assetViewModel.insert(newAsset);
                        Toast.makeText(MainActivity.this, "Asset created", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(MainActivity.this, EditAssetActivity.class);
                        intent.putExtra(EditAssetActivity.EXTRA_ID, id);
                        startActivityForResult(intent, EDIT_REQUEST);
                    } else {
                        Intent intent = new Intent(MainActivity.this, EditAssetActivity.class);
                        intent.putExtra(EditAssetActivity.EXTRA_ID, asset.assetId);
                        intent.putExtra(EditAssetActivity.EXTRA_NAME, asset.name);
                        intent.putExtra(EditAssetActivity.EXTRA_STATUS, asset.status);
                        intent.putExtra(EditAssetActivity.EXTRA_LOC, asset.location);
                        startActivityForResult(intent, EDIT_REQUEST);
                    }
                }
            });
        } else if (requestCode == EDIT_REQUEST && resultCode == RESULT_OK) {
            String id = data.getStringExtra(EditAssetActivity.EXTRA_ID);
            String name = data.getStringExtra(EditAssetActivity.EXTRA_NAME);
            String status = data.getStringExtra(EditAssetActivity.EXTRA_STATUS);
            String loc = data.getStringExtra(EditAssetActivity.EXTRA_LOC);

            Asset updatedAsset = new Asset(id, name, "", loc, status, "User", System.currentTimeMillis());
            assetViewModel.update(updatedAsset);
            Toast.makeText(this, "Asset updated", Toast.LENGTH_SHORT).show();
        }
    }
}