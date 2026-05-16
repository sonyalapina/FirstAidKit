package com.example.firstaidkit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class AddKitActivity extends AppCompatActivity {

    private String selectedPhotoUri = "";

    private ActivityResultLauncher<String> kitPhotoPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_kit);

        kitPhotoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedPhotoUri = uri.toString();

                        MaterialButton addPhotoButton =
                                findViewById(R.id.addPhotoButton);

                        addPhotoButton.setText("Фото выбрано");
                    }
                }
        );

        ImageButton backButton = findViewById(R.id.backButton);

        MaterialButton addPhotoButton = findViewById(R.id.addPhotoButton);

        EditText nameEditText = findViewById(R.id.kitNameEditText);
        EditText locationEditText = findViewById(R.id.kitLocationEditText);
        EditText notesEditText = findViewById(R.id.kitNotesEditText);

        addPhotoButton.setOnClickListener(v -> {
            kitPhotoPickerLauncher.launch("image/*");
        });

        findViewById(R.id.saveKitButton).setOnClickListener(v -> {
            Intent resultIntent = new Intent();

            resultIntent.putExtra("kit_name", nameEditText.getText().toString());
            resultIntent.putExtra("kit_location", locationEditText.getText().toString());
            resultIntent.putExtra("kit_notes", notesEditText.getText().toString());
            resultIntent.putExtra("kit_photo_uri", selectedPhotoUri);

            setResult(RESULT_OK, resultIntent);
            finish();
        });

        backButton.setOnClickListener(v -> finish());
    }
}