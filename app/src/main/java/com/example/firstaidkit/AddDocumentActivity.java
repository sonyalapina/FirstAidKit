package com.example.firstaidkit;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddDocumentActivity extends AppCompatActivity {

    private EditText titleEditText;
    private EditText dateEditText;
    private EditText notesEditText;

    private String selectedPhotoUri = "";

    private ActivityResultLauncher<String> documentFilePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_document);

        documentFilePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedPhotoUri = uri.toString();

                        MaterialButton addPhotoButton =
                                findViewById(R.id.addDocumentPhotoButton);

                        addPhotoButton.setText("Файл выбран");
                    }
                }
        );

        ImageButton backButton = findViewById(R.id.backButton);
        MaterialButton saveButton = findViewById(R.id.saveDocumentButton);
        MaterialButton addPhotoButton = findViewById(R.id.addDocumentPhotoButton);

        titleEditText = findViewById(R.id.documentTitleEditText);
        dateEditText = findViewById(R.id.documentDateEditText);
        notesEditText = findViewById(R.id.documentNotesEditText);

        backButton.setOnClickListener(v -> finish());

        addPhotoButton.setOnClickListener(v -> {
            documentFilePickerLauncher.launch("*/*");
            addPhotoButton.setText("Фото/скан выбран");
        });

        setupDatePicker();

        saveButton.setOnClickListener(v -> {
            String title = titleEditText.getText().toString().trim();
            String date = dateEditText.getText().toString().trim();
            String notes = notesEditText.getText().toString().trim();

            int categoryIndex = getIntent().getIntExtra("category_index", -1);

            if (!title.isEmpty()
                    && categoryIndex != -1
                    && categoryIndex < AppData.documentCategories.size()) {

                AppData.documentCategories
                        .get(categoryIndex)
                        .getDocuments()
                        .add(new DocumentItem(
                                title,
                                date,
                                notes,
                                selectedPhotoUri
                        ));
            }

            finish();
        });
    }

    private void setupDatePicker() {
        dateEditText.setFocusable(false);

        dateEditText.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            AddDocumentActivity.this,
                            (view, selectedYear, selectedMonth, selectedDay) -> {
                                Calendar selectedDate = Calendar.getInstance();

                                selectedDate.set(
                                        selectedYear,
                                        selectedMonth,
                                        selectedDay
                                );

                                SimpleDateFormat format =
                                        new SimpleDateFormat(
                                                "dd.MM.yyyy",
                                                Locale.getDefault()
                                        );

                                dateEditText.setText(
                                        format.format(selectedDate.getTime())
                                );
                            },
                            year,
                            month,
                            day
                    );

            datePickerDialog.show();
        });
    }
}