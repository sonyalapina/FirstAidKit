package com.example.firstaidkit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firstaidkit.database.DatabaseClient;
import com.example.firstaidkit.database.KitEntity;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private RecyclerView kitsRecyclerView;
    private TextView emptyText;

    private KitAdapter kitAdapter;
    private AllMedicinesAdapter allMedicinesAdapter;

    private MaterialCardView kitsTabButton;
    private MaterialCardView medicinesTabButton;

    private boolean isKitsTabSelected = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        loadKitsFromDatabase();

        kitsRecyclerView = findViewById(R.id.kitsRecyclerView);
        emptyText = findViewById(R.id.emptyText);

        kitsTabButton = findViewById(R.id.kitsTabButton);
        medicinesTabButton = findViewById(R.id.medicinesTabButton);

        kitsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        kitAdapter = new KitAdapter(AppData.kits, (kit, position) -> {
            Intent intent = new Intent(MainActivity.this, KitActivity.class);
            intent.putExtra("kit_index", position);
            startActivity(intent);
        });

        allMedicinesAdapter = new AllMedicinesAdapter();

        showKitsTab();

        ImageButton addButton = findViewById(R.id.addButton);

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddKitActivity.class);
            startActivityForResult(intent, 1);
        });

        kitsTabButton.setOnClickListener(v -> showKitsTab());

        medicinesTabButton.setOnClickListener(v -> showMedicinesTab());

        findViewById(R.id.navShoppingList).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ShoppingListActivity.class));
        });

        findViewById(R.id.navDocuments).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, DocumentsActivity.class));
        });

        findViewById(R.id.settingsButton).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        updateEmptyState();
    }

    private void loadKitsFromDatabase() {
        AppData.kits.clear();

        for (KitEntity entity : DatabaseClient
                .getInstance(this)
                .kitDao()
                .getAllKits()) {

            AppData.kits.add(
                    new Kit(
                            entity.name,
                            entity.location,
                            entity.notes,
                            entity.photoUri
                    )
            );
        }
    }

    private void showKitsTab() {
        isKitsTabSelected = true;

        kitsRecyclerView.setAdapter(kitAdapter);

        kitsTabButton.setCardBackgroundColor(
                ContextCompat.getColor(this, R.color.super_light_turquoise)
        );

        medicinesTabButton.setCardBackgroundColor(
                ContextCompat.getColor(this, android.R.color.transparent)
        );

        findViewById(R.id.addButton)
                .setVisibility(View.VISIBLE);

        updateEmptyState();
    }

    private void showMedicinesTab() {
        isKitsTabSelected = false;

        kitsRecyclerView.setAdapter(allMedicinesAdapter);

        medicinesTabButton.setCardBackgroundColor(
                ContextCompat.getColor(this, R.color.super_light_turquoise)
        );

        kitsTabButton.setCardBackgroundColor(
                ContextCompat.getColor(this, android.R.color.transparent)
        );

        findViewById(R.id.addButton)
                .setVisibility(View.GONE);

        emptyText.setVisibility(View.GONE);
    }

    private void updateEmptyState() {
        if (emptyText == null) {
            return;
        }

        if (isKitsTabSelected && AppData.kits.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
        } else {
            emptyText.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (kitAdapter != null) {
            kitAdapter.notifyDataSetChanged();
        }

        if (allMedicinesAdapter != null) {
            allMedicinesAdapter.notifyDataSetChanged();
        }

        if (isKitsTabSelected) {
            showKitsTab();
        } else {
            showMedicinesTab();
        }

        updateEmptyState();
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1
                && resultCode == RESULT_OK
                && data != null) {

            String kitName = data.getStringExtra("kit_name");
            String kitLocation = data.getStringExtra("kit_location");
            String kitNotes = data.getStringExtra("kit_notes");
            String kitPhotoUri = data.getStringExtra("kit_photo_uri");

            AppData.kits.add(
                    new Kit(
                            kitName,
                            kitLocation,
                            kitNotes,
                            kitPhotoUri
                    )
            );

            KitEntity kitEntity = new KitEntity();
            kitEntity.name = kitName;
            kitEntity.location = kitLocation;
            kitEntity.notes = kitNotes;
            kitEntity.photoUri = kitPhotoUri;

            DatabaseClient
                    .getInstance(this)
                    .kitDao()
                    .insert(kitEntity);

            if (kitAdapter != null) {
                kitAdapter.notifyDataSetChanged();
            }

            updateEmptyState();
        }
    }
}