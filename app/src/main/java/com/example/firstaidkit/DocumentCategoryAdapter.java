package com.example.firstaidkit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DocumentCategoryAdapter extends RecyclerView.Adapter<DocumentCategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(int position);
    }

    private List<DocumentCategory> categories;
    private OnCategoryClickListener listener;

    public DocumentCategoryAdapter(List<DocumentCategory> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_kit, parent, false);

        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        DocumentCategory category = categories.get(position);

        holder.nameText.setText(category.getName());
        holder.countText.setText("Документов: " + category.getDocuments().size());
        holder.expiringText.setText("");

        holder.itemView.setOnClickListener(v -> listener.onCategoryClick(position));
        holder.itemView.setOnLongClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(v.getContext())
                    .setTitle("Удалить категорию?")
                    .setMessage("Все документы внутри этой категории тоже будут удалены.")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        categories.remove(position);
                        notifyDataSetChanged();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();

            return true;
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {

        TextView nameText;
        TextView countText;
        TextView expiringText;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);

            nameText = itemView.findViewById(R.id.kitNameText);
            countText = itemView.findViewById(R.id.kitCountText);
            expiringText = itemView.findViewById(R.id.kitExpiringText);
        }
    }
}