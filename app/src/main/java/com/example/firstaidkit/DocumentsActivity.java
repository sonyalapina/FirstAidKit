package com.example.firstaidkit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class DocumentsActivity extends AppCompatActivity {

    private DocumentCategoryAdapter adapter;

    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_documents);

        RecyclerView recyclerView =
                findViewById(R.id.documentsRecyclerView);

        emptyText =
                findViewById(R.id.emptyText);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new DocumentCategoryAdapter(
                AppData.documentCategories,
                position -> {

                    Intent intent =
                            new Intent(
                                    DocumentsActivity.this,
                                    DocumentCategoryActivity.class
                            );

                    intent.putExtra(
                            "category_index",
                            position
                    );

                    startActivity(intent);
                }
        );

        recyclerView.setAdapter(adapter);

        ImageButton addButton =
                findViewById(R.id.addButton);

        addButton.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            DocumentsActivity.this,
                            AddCategoryActivity.class
                    )
            );
        });

        findViewById(R.id.navKits)
                .setOnClickListener(v -> {

                    startActivity(
                            new Intent(
                                    DocumentsActivity.this,
                                    MainActivity.class
                            )
                    );
                });

        findViewById(R.id.navShopping)
                .setOnClickListener(v -> {

                    startActivity(
                            new Intent(
                                    DocumentsActivity.this,
                                    ShoppingListActivity.class
                            )
                    );
                });

        findViewById(R.id.settingsButton)
                .setOnClickListener(v -> {

                    startActivity(
                            new Intent(
                                    DocumentsActivity.this,
                                    SettingsActivity.class
                            )
                    );
                });

        updateUi();
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        updateUi();
    }

    private void updateUi() {

        emptyText.setVisibility(
                AppData.documentCategories.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );
    }
}