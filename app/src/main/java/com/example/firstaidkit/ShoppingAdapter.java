package com.example.firstaidkit;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.ShoppingViewHolder> {

    public interface OnShoppingChangedListener {
        void onShoppingChanged();
    }

    private List<ShoppingItem> items;
    private OnShoppingChangedListener listener;

    public ShoppingAdapter(
            List<ShoppingItem> items,
            OnShoppingChangedListener listener
    ) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ShoppingViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping, parent, false);

        return new ShoppingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ShoppingViewHolder holder,
            int position
    ) {

        ShoppingItem item = items.get(position);

        holder.nameText.setText(item.getName());

        holder.quantityText.setText(item.getQuantity());

        if (item.isBought()) {

            holder.statusText.setText("Куплено");

            holder.nameText.setPaintFlags(
                    holder.nameText.getPaintFlags()
                            | Paint.STRIKE_THRU_TEXT_FLAG
            );

        } else {

            holder.statusText.setText("Не куплено");

            holder.nameText.setPaintFlags(
                    holder.nameText.getPaintFlags()
                            & (~Paint.STRIKE_THRU_TEXT_FLAG)
            );
        }

        holder.deleteButton.setOnClickListener(v -> {

            AppData.shoppingItems.remove(item);

            listener.onShoppingChanged();
        });

        holder.boughtButton.setOnClickListener(v -> {

            item.setBought(!item.isBought());

            listener.onShoppingChanged();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ShoppingViewHolder extends RecyclerView.ViewHolder {

        TextView nameText;
        TextView quantityText;
        TextView statusText;

        ImageButton deleteButton;
        ImageButton boughtButton;

        public ShoppingViewHolder(@NonNull View itemView) {
            super(itemView);

            nameText = itemView.findViewById(R.id.shoppingName);
            quantityText = itemView.findViewById(R.id.shoppingQuantity);
            statusText = itemView.findViewById(R.id.shoppingStatus);

            deleteButton = itemView.findViewById(R.id.deleteShoppingButton);
            boughtButton = itemView.findViewById(R.id.boughtShoppingButton);
        }
    }
}