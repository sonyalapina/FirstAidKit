package com.example.firstaidkit;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class AddShoppingItemActivity extends AppCompatActivity {

    private EditText nameEditText;
    private EditText quantityEditText;
    private TextView unitText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_shopping_item);

        ImageButton backButton = findViewById(R.id.backButton);
        MaterialButton saveButton = findViewById(R.id.saveShoppingButton);

        nameEditText = findViewById(R.id.shoppingNameEditText);
        quantityEditText = findViewById(R.id.shoppingQuantityEditText);
        unitText = findViewById(R.id.shoppingUnitText);

        backButton.setOnClickListener(v -> finish());

        unitText.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(this, unitText);

            popupMenu.getMenu().add("упаковок");
            popupMenu.getMenu().add("таблеток");
            popupMenu.getMenu().add("капсул");
            popupMenu.getMenu().add("ампул");
            popupMenu.getMenu().add("мл");
            popupMenu.getMenu().add("шт");

            popupMenu.setOnMenuItemClickListener(item -> {
                unitText.setText(item.getTitle());
                return true;
            });

            popupMenu.show();
        });

        saveButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString();
            String quantity = quantityEditText.getText().toString()
                    + " "
                    + unitText.getText().toString();

            AppData.shoppingItems.add(
                    new ShoppingItem(name, quantity, false)
            );

            finish();
        });
    }
}