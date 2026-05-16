package com.example.firstaidkit;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class DocumentCategoryActivity extends AppCompatActivity {

    private int categoryIndex;
    private DocumentsAdapter adapter;
    private TextView emptyText;
    private DocumentCategory currentCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_category);

        categoryIndex = getIntent().getIntExtra("category_index", -1);

        if (categoryIndex == -1 || categoryIndex >= AppData.documentCategories.size()) {
            finish();
            return;
        }

        currentCategory = AppData.documentCategories.get(categoryIndex);

        ImageButton backButton = findViewById(R.id.backButton);
        ImageButton addButton = findViewById(R.id.addButton);
        TextView titleText = findViewById(R.id.titleText);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView recyclerView = findViewById(R.id.categoryDocumentsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        titleText.setText(currentCategory.getName());

        adapter = new DocumentsAdapter(currentCategory.getDocuments(), position -> {
            Intent intent = new Intent(DocumentCategoryActivity.this, DocumentDetailActivity.class);
            intent.putExtra("category_index", categoryIndex);
            intent.putExtra("document_index", position);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        backButton.setOnClickListener(v -> finish());

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(DocumentCategoryActivity.this, AddDocumentActivity.class);
            intent.putExtra("category_index", categoryIndex);
            startActivity(intent);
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
                currentCategory.getDocuments().isEmpty() ? View.VISIBLE : View.GONE
        );
    }
}