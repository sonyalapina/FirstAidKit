package com.example.firstaidkit;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class AllMedicinesAdapter extends RecyclerView.Adapter<AllMedicinesAdapter.ViewHolder> {

    private static final int EXPIRING_SOON_DAYS = 30;

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        int current = 0;

        for (Kit kit : AppData.kits) {
            for (Medicine medicine : kit.getMedicines()) {
                if (current == position) {
                    holder.nameText.setText(medicine.getName());
                    holder.quantityText.setText("Аптечка: " + kit.getName());
                    holder.expirationText.setText("Годен до: " + medicine.getExpiration());

                    holder.cardView.setCardBackgroundColor(
                            getCardColorByExpiration(
                                    holder.itemView.getContext(),
                                    medicine.getExpiration()
                            )
                    );

                    return;
                }

                current++;
            }
        }
    }

    @Override
    public int getItemCount() {
        int count = 0;

        for (Kit kit : AppData.kits) {
            count += kit.getMedicines().size();
        }

        return count;
    }

    private int getCardColorByExpiration(Context context, String expirationText) {
        SimpleDateFormat format = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

        try {
            Date expirationDate = format.parse(expirationText);
            Date today = new Date();

            if (expirationDate == null) {
                return ContextCompat.getColor(context, R.color.medicine_green);
            }

            long diffMillis = expirationDate.getTime() - today.getTime();
            long diffDays = TimeUnit.MILLISECONDS.toDays(diffMillis);

            if (diffDays < 0) {
                return ContextCompat.getColor(context, R.color.medicine_red);
            }

            if (diffDays <= EXPIRING_SOON_DAYS) {
                return ContextCompat.getColor(context, R.color.medicine_yellow);
            }

            return ContextCompat.getColor(context, R.color.medicine_green);

        } catch (ParseException e) {
            return ContextCompat.getColor(context, R.color.medicine_green);
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardView;
        TextView nameText;
        TextView quantityText;
        TextView expirationText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = (MaterialCardView) itemView;
            nameText = itemView.findViewById(R.id.medicineName);
            quantityText = itemView.findViewById(R.id.medicineQuantity);
            expirationText = itemView.findViewById(R.id.medicineExpiration);
        }
    }
}