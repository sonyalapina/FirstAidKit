package com.example.firstaidkit;

import android.content.Context;
import android.content.Intent;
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
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private static final int EXPIRING_SOON_DAYS = 30;

    private List<Medicine> medicines;
    private int kitIndex;

    public MedicineAdapter(List<Medicine> medicines, int kitIndex) {
        this.medicines = medicines;
        this.kitIndex = kitIndex;
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicine, parent, false);

        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicines.get(position);
        Context context = holder.itemView.getContext();

        holder.nameText.setText(medicine.getName());
        holder.quantityText.setText("Остаток: " + medicine.getQuantity());
        holder.expirationText.setText("Годен до: " + medicine.getExpiration());

        int cardColor = getCardColorByExpiration(context, medicine.getExpiration());
        holder.cardView.setCardBackgroundColor(cardColor);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MedicineDetailActivity.class);
            intent.putExtra("kit_index", kitIndex);
            intent.putExtra("medicine_index", position);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return medicines.size();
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

    static class MedicineViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardView;
        TextView nameText;
        TextView quantityText;
        TextView expirationText;

        public MedicineViewHolder(@NonNull View itemView) {
            super(itemView);

            cardView = (MaterialCardView) itemView;
            nameText = itemView.findViewById(R.id.medicineName);
            quantityText = itemView.findViewById(R.id.medicineQuantity);
            expirationText = itemView.findViewById(R.id.medicineExpiration);
        }
    }
}