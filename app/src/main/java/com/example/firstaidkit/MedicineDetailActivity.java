package com.example.firstaidkit;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MedicineDetailActivity extends AppCompatActivity {

    private static final int EXPIRING_SOON_DAYS = 30;

    private int kitIndex;
    private int medicineIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_detail);

        kitIndex = getIntent().getIntExtra("kit_index", -1);
        medicineIndex = getIntent().getIntExtra("medicine_index", -1);

        if (kitIndex == -1
                || medicineIndex == -1
                || kitIndex >= AppData.kits.size()
                || medicineIndex >= AppData.kits.get(kitIndex).getMedicines().size()) {
            finish();
            return;
        }

        Medicine medicine = AppData.kits
                .get(kitIndex)
                .getMedicines()
                .get(medicineIndex);

        ImageButton backButton = findViewById(R.id.backButton);
        ImageButton editButton = findViewById(R.id.editButton);

        ImageView medicinePhoto = findViewById(R.id.medicinePhoto);
        TextView noPhotoText = findViewById(R.id.noPhotoText);

        TextView medicineNameText = findViewById(R.id.medicineNameText);
        TextView quantityText = findViewById(R.id.quantityText);
        TextView unitText = findViewById(R.id.unitText);
        TextView substanceText = findViewById(R.id.substanceText);
        TextView mainExpirationText = findViewById(R.id.mainExpirationText);
        TextView notesText = findViewById(R.id.notesText);

        ChipGroup tagsChipGroup = findViewById(R.id.tagsChipGroup);

        LinearLayout expirationListContainer =
                findViewById(R.id.expirationListContainer);

        ImageView expirationArrow =
                findViewById(R.id.expirationArrow);

        MaterialCardView expirationHeaderCard =
                findViewById(R.id.expirationHeaderCard);

        medicineNameText.setText(medicine.getName());

        setQuantityTexts(medicine, quantityText, unitText);

        if (medicine.getSubstance() == null
                || medicine.getSubstance().trim().isEmpty()) {

            substanceText.setText("Действующее вещество: —");

        } else {

            substanceText.setText(
                    "Действующее вещество: "
                            + medicine.getSubstance()
            );
        }

        String mainExpiration = medicine.getExpiration();

        if (medicine.getExpirations() != null
                && !medicine.getExpirations().isEmpty()) {
            mainExpiration = medicine.getExpirations().get(0);
        }

        mainExpirationText.setText(
                "Годен до: " + mainExpiration
        );

        expirationHeaderCard.setCardBackgroundColor(
                getExpirationColor(mainExpiration)
        );

        if (medicine.getNotes() == null
                || medicine.getNotes().trim().isEmpty()) {

            notesText.setText("Заметки: —");

        } else {

            notesText.setText(
                    "Заметки: " + medicine.getNotes()
            );
        }

        String photoUri = medicine.getPhotoUri();

        if (photoUri != null && !photoUri.isEmpty()) {

            medicinePhoto.setImageURI(Uri.parse(photoUri));
            medicinePhoto.setVisibility(View.VISIBLE);
            noPhotoText.setVisibility(View.GONE);

        } else {

            medicinePhoto.setVisibility(View.GONE);
            noPhotoText.setVisibility(View.VISIBLE);
        }

        fillExpirationList(
                expirationListContainer,
                medicine
        );

        expirationListContainer.setVisibility(View.GONE);
        expirationArrow.setRotation(0f);

        View.OnClickListener expirationToggleListener = v -> {
            if (expirationListContainer.getVisibility() == View.VISIBLE) {
                expirationListContainer.setVisibility(View.GONE);
                expirationArrow.setRotation(0f);
            } else {
                expirationListContainer.setVisibility(View.VISIBLE);
                expirationArrow.setRotation(180f);
            }
        };

        expirationArrow.setOnClickListener(expirationToggleListener);
        expirationHeaderCard.setOnClickListener(expirationToggleListener);

        tagsChipGroup.removeAllViews();

        if (medicine.getTags() != null
                && !medicine.getTags().isEmpty()) {

            for (String tag : medicine.getTags()) {
                Chip chip = new Chip(this);
                chip.setText(tag);
                chip.setClickable(false);
                chip.setFocusable(false);
                tagsChipGroup.addView(chip);
            }

        } else {

            Chip chip = new Chip(this);
            chip.setText("Без тега");
            chip.setClickable(false);
            chip.setFocusable(false);
            tagsChipGroup.addView(chip);
        }

        editButton.setOnClickListener(v -> {
            Toast.makeText(
                    MedicineDetailActivity.this,
                    "Редактирование препарата пока не реализовано",
                    Toast.LENGTH_SHORT
            ).show();
        });

        backButton.setOnClickListener(v -> finish());
    }

    private void setQuantityTexts(
            Medicine medicine,
            TextView quantityText,
            TextView unitText
    ) {
        String quantity = medicine.getQuantity();

        if (quantity == null || quantity.trim().isEmpty()) {
            quantityText.setText("0");
            unitText.setText("");
            return;
        }

        String[] parts = quantity.trim().split("\\s+", 2);

        quantityText.setText(parts[0]);

        if (parts.length > 1) {
            unitText.setText(parts[1]);
        } else {
            unitText.setText("");
        }
    }

    private void fillExpirationList(
            LinearLayout container,
            Medicine medicine
    ) {
        container.removeAllViews();

        if (medicine.getExpirations() == null
                || medicine.getExpirations().isEmpty()) {

            addExpirationRow(
                    container,
                    "1 единица: " + medicine.getExpiration(),
                    medicine.getExpiration()
            );

            return;
        }

        for (int i = 0; i < medicine.getExpirations().size(); i++) {
            String expiration = medicine.getExpirations().get(i);

            addExpirationRow(
                    container,
                    (i + 1) + " единица: " + expiration,
                    expiration
            );
        }
    }

    private void addExpirationRow(
            LinearLayout container,
            String text,
            String expiration
    ) {
        TextView row = new TextView(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(52)
                );

        if (container.getChildCount() > 0) {
            params.topMargin = dpToPx(10);
        }

        row.setLayoutParams(params);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(dpToPx(20), 0, dpToPx(20), 0);
        row.setText(text);
        row.setTextSize(15);
        row.setTextColor(
                ContextCompat.getColor(this, R.color.dark)
        );
        row.setBackgroundColor(getExpirationColor(expiration));

        container.addView(row);
    }

    private int getExpirationColor(String expirationText) {
        SimpleDateFormat format =
                new SimpleDateFormat(
                        "dd.MM.yyyy",
                        Locale.getDefault()
                );

        try {
            Date expirationDate =
                    format.parse(expirationText);

            Date today =
                    new Date();

            if (expirationDate == null) {
                return ContextCompat.getColor(
                        this,
                        R.color.medicine_green
                );
            }

            long diffMillis =
                    expirationDate.getTime()
                            - today.getTime();

            long diffDays =
                    TimeUnit.MILLISECONDS.toDays(diffMillis);

            if (diffDays < 0) {
                return ContextCompat.getColor(
                        this,
                        R.color.medicine_red
                );
            }

            if (diffDays <= EXPIRING_SOON_DAYS) {
                return ContextCompat.getColor(
                        this,
                        R.color.medicine_yellow
                );
            }

            return ContextCompat.getColor(
                    this,
                    R.color.medicine_green
            );

        } catch (ParseException e) {
            return ContextCompat.getColor(
                    this,
                    R.color.medicine_green
            );
        }
    }

    private int dpToPx(int dp) {
        float density =
                getResources()
                        .getDisplayMetrics()
                        .density;

        return (int) (dp * density);
    }
}
