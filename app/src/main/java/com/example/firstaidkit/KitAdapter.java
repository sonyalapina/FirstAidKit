package com.example.firstaidkit;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class KitAdapter extends RecyclerView.Adapter<KitAdapter.KitViewHolder> {

    private static final int EXPIRING_SOON_DAYS = 30;

    public interface OnKitClickListener {
        void onKitClick(Kit kit, int position);
    }

    private List<Kit> kits;
    private OnKitClickListener listener;

    public KitAdapter(List<Kit> kits, OnKitClickListener listener) {
        this.kits = kits;
        this.listener = listener;
    }

    @NonNull
    @Override
    public KitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_kit, parent, false);

        return new KitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KitViewHolder holder, int position) {

        Kit kit = kits.get(position);

        holder.kitName.setText(kit.getName());

        int totalMedicines = kit.getMedicines().size();
        int expiringCount = countExpiringMedicines(kit);

        holder.kitCount.setText("Всего препаратов: " + totalMedicines);

        holder.kitExpiring.setText(
                "Заканчивается срок годности: " + expiringCount
        );

        String photoUri = kit.getPhotoUri();

        if (photoUri != null && !photoUri.isEmpty()) {

            holder.kitPhotoImage.setImageURI(Uri.parse(photoUri));

            holder.kitPhotoImage.setVisibility(View.VISIBLE);

            holder.kitIcon.setVisibility(View.GONE);

        } else {

            holder.kitPhotoImage.setVisibility(View.GONE);

            holder.kitIcon.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> {
            listener.onKitClick(kit, position);
        });
    }

    @Override
    public int getItemCount() {
        return kits.size();
    }

    private int countExpiringMedicines(Kit kit) {

        int count = 0;

        for (Medicine medicine : kit.getMedicines()) {

            if (isExpiredOrExpiringSoon(medicine.getExpiration())) {
                count++;
            }
        }

        return count;
    }

    private boolean isExpiredOrExpiringSoon(String expirationText) {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd.MM.yyyy",
                        Locale.getDefault()
                );

        try {

            Date expirationDate = format.parse(expirationText);

            Date today = new Date();

            if (expirationDate == null) {
                return false;
            }

            long diffMillis =
                    expirationDate.getTime() - today.getTime();

            long diffDays =
                    TimeUnit.MILLISECONDS.toDays(diffMillis);

            return diffDays <= EXPIRING_SOON_DAYS;

        } catch (ParseException e) {

            return false;
        }
    }

    static class KitViewHolder extends RecyclerView.ViewHolder {

        TextView kitName;
        TextView kitCount;
        TextView kitExpiring;

        ImageView kitPhotoImage;
        ImageView kitIcon;

        public KitViewHolder(@NonNull View itemView) {
            super(itemView);

            kitName = itemView.findViewById(R.id.kitNameText);

            kitCount = itemView.findViewById(R.id.kitCountText);

            kitExpiring =
                    itemView.findViewById(R.id.kitExpiringText);

            kitPhotoImage =
                    itemView.findViewById(R.id.kitPhotoImage);

            kitIcon =
                    itemView.findViewById(R.id.kitIcon);
        }
    }
}