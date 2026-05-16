package com.example.firstaidkit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class KitActivity extends AppCompatActivity {

    private MedicineAdapter medicineAdapter;
    private int kitIndex;
    private Kit currentKit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kit);

        kitIndex = getIntent().getIntExtra("kit_index", -1);

        if (kitIndex == -1 || kitIndex >= AppData.kits.size()) {
            finish();
            return;
        }

        currentKit = AppData.kits.get(kitIndex);

        ImageButton backButton = findViewById(R.id.backButton);
        ImageButton addButton = findViewById(R.id.addButton);

        TextView titleText = findViewById(R.id.titleText);
        TextView kitLocationText = findViewById(R.id.kitLocationText);
        TextView kitNotesText = findViewById(R.id.kitNotesText);

        RecyclerView medicineRecyclerView = findViewById(R.id.medicineRecyclerView);

        titleText.setText(currentKit.getName());

        if (currentKit.getLocation() == null || currentKit.getLocation().trim().isEmpty()) {
            kitLocationText.setVisibility(View.GONE);
        } else {
            kitLocationText.setVisibility(View.VISIBLE);
            kitLocationText.setText(currentKit.getLocation());
        }

        if (currentKit.getNotes() == null || currentKit.getNotes().trim().isEmpty()) {
            kitNotesText.setVisibility(View.GONE);
        } else {
            kitNotesText.setVisibility(View.VISIBLE);
            kitNotesText.setText(currentKit.getNotes());
        }

        medicineAdapter = new MedicineAdapter(currentKit.getMedicines(), kitIndex);

        medicineRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        medicineRecyclerView.setAdapter(medicineAdapter);

        backButton.setOnClickListener(v -> finish());

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(KitActivity.this, AddMedicineActivity.class);
            intent.putExtra("kit_index", kitIndex);
            startActivity(intent);
        });

        findViewById(R.id.navKits).setOnClickListener(v -> {
            finish();
        });

        findViewById(R.id.navShoppingList).setOnClickListener(v -> {
            startActivity(new Intent(KitActivity.this, ShoppingListActivity.class));
        });

        findViewById(R.id.navDocuments).setOnClickListener(v -> {
            startActivity(new Intent(KitActivity.this, DocumentsActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (medicineAdapter != null) {
            medicineAdapter.notifyDataSetChanged();
        }
    }
}