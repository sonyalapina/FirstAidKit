package com.example.firstaidkit;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class SettingsActivity extends AppCompatActivity {

    public static int expirationWarningDays = 30;

    public static boolean hideBoughtShoppingItems = false;

    public static String medicinesSortType = "expiration";

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_settings);

        preferences =
                getSharedPreferences(
                        "app_settings",
                        MODE_PRIVATE
                );

        loadSettings();

        ImageButton backButton =
                findViewById(R.id.backButton);

        TextView expirationWarningText =
                findViewById(R.id.expirationWarningText);

        TextView sortMedicinesText =
                findViewById(R.id.sortMedicinesText);

        Switch hideBoughtSwitch =
                findViewById(R.id.hideBoughtSwitch);

        MaterialButton clearShoppingButton =
                findViewById(R.id.clearShoppingButton);

        updateExpirationText(expirationWarningText);

        updateSortText(sortMedicinesText);

        hideBoughtSwitch.setChecked(
                hideBoughtShoppingItems
        );

        backButton.setOnClickListener(v -> finish());

        expirationWarningText.setOnClickListener(v -> {

            PopupMenu popupMenu =
                    new PopupMenu(
                            this,
                            expirationWarningText
                    );

            popupMenu.getMenu().add("30 дней");
            popupMenu.getMenu().add("14 дней");
            popupMenu.getMenu().add("7 дней");
            popupMenu.getMenu().add("1 день");

            popupMenu.setOnMenuItemClickListener(item -> {

                String value =
                        item.getTitle().toString();

                if (value.startsWith("30")) {

                    expirationWarningDays = 30;

                } else if (value.startsWith("14")) {

                    expirationWarningDays = 14;

                } else if (value.startsWith("7")) {

                    expirationWarningDays = 7;

                } else {

                    expirationWarningDays = 1;
                }

                saveSettings();

                updateExpirationText(
                        expirationWarningText
                );

                Toast.makeText(
                        this,
                        "Настройка сохранена",
                        Toast.LENGTH_SHORT
                ).show();

                return true;
            });

            popupMenu.show();
        });

        sortMedicinesText.setOnClickListener(v -> {

            PopupMenu popupMenu =
                    new PopupMenu(
                            this,
                            sortMedicinesText
                    );

            popupMenu.getMenu()
                    .add("По сроку годности");

            popupMenu.getMenu()
                    .add("По названию");

            popupMenu.setOnMenuItemClickListener(item -> {

                String value =
                        item.getTitle().toString();

                if (value.contains("названию")) {

                    medicinesSortType = "name";

                } else {

                    medicinesSortType = "expiration";
                }

                saveSettings();

                updateSortText(sortMedicinesText);

                Toast.makeText(
                        this,
                        "Сортировка изменена",
                        Toast.LENGTH_SHORT
                ).show();

                return true;
            });

            popupMenu.show();
        });

        hideBoughtSwitch.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {

                    hideBoughtShoppingItems =
                            isChecked;

                    saveSettings();
                });

        clearShoppingButton.setOnClickListener(v -> {

            new AlertDialog.Builder(
                    SettingsActivity.this
            )
                    .setTitle(
                            "Очистить список покупок?"
                    )

                    .setMessage(
                            "Все позиции из списка покупок будут удалены."
                    )

                    .setPositiveButton(
                            "Очистить",
                            (dialog, which) -> {

                                AppData.shoppingItems.clear();

                                Toast.makeText(
                                        SettingsActivity.this,
                                        "Список покупок очищен",
                                        Toast.LENGTH_SHORT
                                ).show();
                            })

                    .setNegativeButton(
                            "Отмена",
                            null
                    )

                    .show();
        });
    }

    private void saveSettings() {

        SharedPreferences.Editor editor =
                preferences.edit();

        editor.putInt(
                "expiration_days",
                expirationWarningDays
        );

        editor.putBoolean(
                "hide_bought",
                hideBoughtShoppingItems
        );

        editor.putString(
                "sort_type",
                medicinesSortType
        );

        editor.apply();
    }

    private void loadSettings() {

        expirationWarningDays =
                preferences.getInt(
                        "expiration_days",
                        30
                );

        hideBoughtShoppingItems =
                preferences.getBoolean(
                        "hide_bought",
                        false
                );

        medicinesSortType =
                preferences.getString(
                        "sort_type",
                        "expiration"
                );
    }

    private void updateExpirationText(
            TextView textView
    ) {

        textView.setText(
                "Предупреждать за: "
                        + expirationWarningDays
                        + " "
                        + getDayWord(
                        expirationWarningDays
                )
        );
    }

    private void updateSortText(
            TextView textView
    ) {

        if (medicinesSortType.equals("name")) {

            textView.setText(
                    "Сортировка препаратов: по названию"
            );

        } else {

            textView.setText(
                    "Сортировка препаратов: по сроку"
            );
        }
    }

    private String getDayWord(int days) {

        if (days == 1) {
            return "день";
        }

        return "дней";
    }
}