package com.example.firstaidkit;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class DocumentDetailActivity extends AppCompatActivity {

    private int categoryIndex;
    private int documentIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_detail);

        categoryIndex = getIntent().getIntExtra("category_index", -1);
        documentIndex = getIntent().getIntExtra("document_index", -1);

        if (categoryIndex == -1
                || documentIndex == -1
                || categoryIndex >= AppData.documentCategories.size()
                || documentIndex >= AppData.documentCategories.get(categoryIndex).getDocuments().size()) {
            finish();
            return;
        }

        DocumentItem document = AppData.documentCategories
                .get(categoryIndex)
                .getDocuments()
                .get(documentIndex);

        ImageButton backButton = findViewById(R.id.backButton);
        TextView titleText = findViewById(R.id.documentTitleText);
        TextView dateText = findViewById(R.id.documentDateText);
        TextView notesText = findViewById(R.id.documentNotesText);
        TextView noDocumentPreviewText = findViewById(R.id.noDocumentPreviewText);
        ImageView documentPreviewImage = findViewById(R.id.documentPreviewImage);
        MaterialButton deleteButton = findViewById(R.id.deleteDocumentButton);

        titleText.setText(document.getTitle());
        dateText.setText("Дата: " + document.getDate());

        if (document.getNotes() == null || document.getNotes().trim().isEmpty()) {
            notesText.setText("Заметки: —");
        } else {
            notesText.setText("Заметки: " + document.getNotes());
        }

        String photoUri = document.getPhotoUri();

        if (photoUri != null && !photoUri.isEmpty()) {
            documentPreviewImage.setImageURI(Uri.parse(photoUri));
            documentPreviewImage.setVisibility(ImageView.VISIBLE);
            noDocumentPreviewText.setVisibility(TextView.GONE);
        } else {
            documentPreviewImage.setVisibility(ImageView.GONE);
            noDocumentPreviewText.setVisibility(TextView.VISIBLE);
        }

        backButton.setOnClickListener(v -> finish());

        deleteButton.setOnClickListener(v -> {
            new AlertDialog.Builder(DocumentDetailActivity.this)
                    .setTitle("Удалить документ?")
                    .setMessage("Это действие нельзя будет отменить.")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        AppData.documentCategories
                                .get(categoryIndex)
                                .getDocuments()
                                .remove(documentIndex);

                        finish();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });
    }
}