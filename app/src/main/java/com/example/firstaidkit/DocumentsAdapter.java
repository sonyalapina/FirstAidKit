package com.example.firstaidkit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DocumentsAdapter extends RecyclerView.Adapter<DocumentsAdapter.DocumentViewHolder> {

    public interface OnDocumentClickListener {
        void onDocumentClick(int position);
    }

    private List<DocumentItem> documents;
    private OnDocumentClickListener listener;

    public DocumentsAdapter(List<DocumentItem> documents, OnDocumentClickListener listener) {
        this.documents = documents;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DocumentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);

        return new DocumentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull DocumentViewHolder holder,
            int position
    ) {
        DocumentItem document = documents.get(position);

        holder.nameText.setText(document.getTitle());
        holder.quantityText.setText("Документ");
        holder.expirationText.setText("Дата: " + document.getDate());

        holder.itemView.setOnClickListener(v -> {
            listener.onDocumentClick(position);
        });
    }

    @Override
    public int getItemCount() {
        return documents.size();
    }

    static class DocumentViewHolder extends RecyclerView.ViewHolder {

        TextView nameText;
        TextView quantityText;
        TextView expirationText;

        public DocumentViewHolder(@NonNull View itemView) {
            super(itemView);

            nameText = itemView.findViewById(R.id.medicineName);
            quantityText = itemView.findViewById(R.id.medicineQuantity);
            expirationText = itemView.findViewById(R.id.medicineExpiration);
        }
    }
}