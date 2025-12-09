package com.example.inventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class EditAssetActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "com.example.inventoryapp.EXTRA_ID";
    public static final String EXTRA_NAME = "com.example.inventoryapp.EXTRA_NAME";
    public static final String EXTRA_STATUS = "com.example.inventoryapp.EXTRA_STATUS";
    public static final String EXTRA_LOC = "com.example.inventoryapp.EXTRA_LOC";

    private TextView textViewId;
    private EditText editTextName;
    private EditText editTextLoc;
    private Spinner spinnerStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_asset);

        textViewId = findViewById(R.id.text_view_asset_id_display);
        editTextName = findViewById(R.id.edit_text_name);
        editTextLoc = findViewById(R.id.edit_text_location);
        spinnerStatus = findViewById(R.id.spinner_status);
        Button buttonSave = findViewById(R.id.button_save);

        String[] statuses = {"Исправен", "В ремонте", "Списан"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_ID)) {
            textViewId.setText(intent.getStringExtra(EXTRA_ID));
            editTextName.setText(intent.getStringExtra(EXTRA_NAME));
            editTextLoc.setText(intent.getStringExtra(EXTRA_LOC));
            String currentStatus = intent.getStringExtra(EXTRA_STATUS);
            if (currentStatus != null) {
                int spinnerPosition = adapter.getPosition(currentStatus);
                spinnerStatus.setSelection(spinnerPosition);
            }
        }

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAsset();
            }
        });
    }

    private void saveAsset() {
        String name = editTextName.getText().toString();
        String status = spinnerStatus.getSelectedItem().toString();
        String location = editTextLoc.getText().toString();
        String id = textViewId.getText().toString();

        Intent data = new Intent();
        data.putExtra(EXTRA_NAME, name);
        data.putExtra(EXTRA_STATUS, status);
        data.putExtra(EXTRA_LOC, location);
        data.putExtra(EXTRA_ID, id);

        setResult(RESULT_OK, data);
        finish();
    }
}