package com.example.firstaidkit;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class AddCategoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        ImageButton backButton = findViewById(R.id.backButton);
        EditText categoryNameEditText = findViewById(R.id.categoryNameEditText);
        MaterialButton saveButton = findViewById(R.id.saveCategoryButton);

        backButton.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> {
            String name = categoryNameEditText.getText().toString().trim();

            if (!name.isEmpty()) {
                AppData.documentCategories.add(new DocumentCategory(name));
            }

            finish();
        });
    }
}