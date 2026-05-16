package com.example.firstaidkit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class ShoppingListActivity extends AppCompatActivity {

    private TextView allCountText;
    private TextView notBoughtCountText;
    private TextView boughtCountText;
    private TextView emptyText;

    private MaterialCardView allTab;
    private MaterialCardView notBoughtTab;
    private MaterialCardView boughtTab;

    private ShoppingAdapter adapter;

    private ArrayList<ShoppingItem> filteredItems =
            new ArrayList<>();

    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_shopping_list
        );

        allCountText =
                findViewById(R.id.allCountText);

        notBoughtCountText =
                findViewById(R.id.notBoughtCountText);

        boughtCountText =
                findViewById(R.id.boughtCountText);

        emptyText =
                findViewById(R.id.emptyText);

        allTab =
                findViewById(R.id.allTab);

        notBoughtTab =
                findViewById(R.id.notBoughtTab);

        boughtTab =
                findViewById(R.id.boughtTab);

        RecyclerView recyclerView =
                findViewById(R.id.shoppingRecyclerView);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new ShoppingAdapter(
                filteredItems,
                this::updateUi
        );

        recyclerView.setAdapter(adapter);

        allTab.setOnClickListener(v -> {

            currentFilter = "all";

            updateUi();
        });

        notBoughtTab.setOnClickListener(v -> {

            currentFilter = "not_bought";

            updateUi();
        });

        boughtTab.setOnClickListener(v -> {

            currentFilter = "bought";

            updateUi();
        });

        ImageButton addButton =
                findViewById(R.id.addButton);

        addButton.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            ShoppingListActivity.this,
                            AddShoppingItemActivity.class
                    )
            );
        });

        findViewById(R.id.navKits)
                .setOnClickListener(v -> {

                    startActivity(
                            new Intent(
                                    ShoppingListActivity.this,
                                    MainActivity.class
                            )
                    );
                });

        findViewById(R.id.navDocuments)
                .setOnClickListener(v -> {

                    startActivity(
                            new Intent(
                                    ShoppingListActivity.this,
                                    DocumentsActivity.class
                            )
                    );
                });

        findViewById(R.id.settingsButton)
                .setOnClickListener(v -> {

                    startActivity(
                            new Intent(
                                    ShoppingListActivity.this,
                                    SettingsActivity.class
                            )
                    );
                });

        updateUi();
    }

    @Override
    protected void onResume() {

        super.onResume();

        updateUi();
    }

    private void updateUi() {

        updateCounts();

        updateFilteredItems();

        updateTabs();

        emptyText.setVisibility(
                filteredItems.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );

        adapter.notifyDataSetChanged();
    }

    private void updateFilteredItems() {

        filteredItems.clear();

        for (ShoppingItem item :
                AppData.shoppingItems) {

            if (SettingsActivity.hideBoughtShoppingItems
                    && item.isBought()) {

                continue;
            }

            if (currentFilter.equals("all")) {

                filteredItems.add(item);

            } else if (currentFilter.equals("not_bought")
                    && !item.isBought()) {

                filteredItems.add(item);

            } else if (currentFilter.equals("bought")
                    && item.isBought()) {

                filteredItems.add(item);
            }
        }
    }

    private void updateTabs() {

        int selectedColor =
                ContextCompat.getColor(
                        this,
                        R.color.super_light_turquoise
                );

        int transparentColor =
                ContextCompat.getColor(
                        this,
                        android.R.color.transparent
                );

        allTab.setCardBackgroundColor(
                currentFilter.equals("all")
                        ? selectedColor
                        : transparentColor
        );

        notBoughtTab.setCardBackgroundColor(
                currentFilter.equals("not_bought")
                        ? selectedColor
                        : transparentColor
        );

        boughtTab.setCardBackgroundColor(
                currentFilter.equals("bought")
                        ? selectedColor
                        : transparentColor
        );
    }

    private void updateCounts() {

        int all =
                AppData.shoppingItems.size();

        int bought = 0;

        for (ShoppingItem item :
                AppData.shoppingItems) {

            if (item.isBought()) {
                bought++;
            }
        }

        int notBought = all - bought;

        allCountText.setText(
                String.valueOf(all)
        );

        boughtCountText.setText(
                String.valueOf(bought)
        );

        notBoughtCountText.setText(
                String.valueOf(notBought)
        );
    }
}