package com.example.firstaidkit;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddMedicineActivity extends AppCompatActivity {

    private EditText nameEditText;
    private EditText quantityEditText;
    private EditText expirationEditText;

    private TextView unitText;

    private MaterialCardView sameExpirationYesButton;
    private MaterialCardView sameExpirationNoButton;

    private LinearLayout multipleExpirationContainer;
    private LinearLayout dynamicExpirationContainer;

    private final ArrayList<ChipGroup> allTagGroups = new ArrayList<>();

    private String selectedPhotoUri = "";

    private ActivityResultLauncher<String> photoPickerLauncher;

    private int expirationFieldCount = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        photoPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedPhotoUri = uri.toString();

                        MaterialButton addPhotoButton =
                                findViewById(R.id.addPhotoButton);

                        addPhotoButton.setText("Фото выбрано");
                    }
                }
        );

        nameEditText = findViewById(R.id.nameEditText);
        quantityEditText = findViewById(R.id.quantityEditText);
        expirationEditText = findViewById(R.id.expirationEditText);
        unitText = findViewById(R.id.unitText);

        multipleExpirationContainer =
                findViewById(R.id.multipleExpirationContainer);

        dynamicExpirationContainer =
                findViewById(R.id.dynamicExpirationContainer);

        sameExpirationYesButton =
                findViewById(R.id.sameExpirationYesButton);

        sameExpirationNoButton =
                findViewById(R.id.sameExpirationNoButton);

        MaterialButton addPhotoButton =
                findViewById(R.id.addPhotoButton);

        MaterialButton saveMedicineButton =
                findViewById(R.id.saveMedicineButton);

        MaterialButton addExpirationButton =
                findViewById(R.id.addExpirationButton);

        ImageButton backButton =
                findViewById(R.id.backButton);

        setupAllTagGroups();

        addPhotoButton.setOnClickListener(v -> {
            photoPickerLauncher.launch("image/*");
        });

        setupDatePicker(expirationEditText);

        EditText firstExpiration =
                findViewById(R.id.expirationUnit1EditText);

        setupDatePicker(firstExpiration);

        setupUnitDropdown();

        backButton.setOnClickListener(v -> finish());

        setSameExpirationSelected(true);

        sameExpirationYesButton.setOnClickListener(
                v -> setSameExpirationSelected(true)
        );

        sameExpirationNoButton.setOnClickListener(
                v -> setSameExpirationSelected(false)
        );

        addExpirationButton.setOnClickListener(v -> addExpirationField());

        saveMedicineButton.setOnClickListener(v -> saveMedicine());
    }

    private void setupAllTagGroups() {
        View root = findViewById(android.R.id.content);
        findChipGroups(root);

        for (ChipGroup group : allTagGroups) {
            addEmptyTagIfNeeded(group);
            setupCustomTagClicks(group);
        }
    }

    private void findChipGroups(View view) {
        if (view instanceof ChipGroup) {
            allTagGroups.add((ChipGroup) view);
            return;
        }

        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup viewGroup = (android.view.ViewGroup) view;

            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                findChipGroups(viewGroup.getChildAt(i));
            }
        }
    }

    private void addEmptyTagIfNeeded(ChipGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);

            if (child instanceof Chip) {
                Chip chip = (Chip) child;

                if ("Без тега".contentEquals(chip.getText())) {
                    return;
                }
            }
        }

        Chip emptyChip = new Chip(this);
        emptyChip.setText("Без тега");
        emptyChip.setCheckable(true);
        emptyChip.setClickable(true);
        emptyChip.setFocusable(true);

        group.addView(emptyChip, 0);
    }

    private void setupCustomTagClicks(ChipGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);

            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                String text = chip.getText().toString().trim().toLowerCase();

                if (text.contains("свой") || text.contains("добавить")) {
                    chip.setOnClickListener(v -> showAddCustomTagDialog(group));
                }
            }
        }
    }

    private void showAddCustomTagDialog(ChipGroup group) {
        EditText input = new EditText(this);
        input.setHint("Название тега");

        new AlertDialog.Builder(this)
                .setTitle("Добавить свой тег")
                .setView(input)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String tagText = input.getText().toString().trim();

                    if (tagText.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Введите название тега",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    Chip newChip = new Chip(this);
                    newChip.setText(tagText);
                    newChip.setCheckable(true);
                    newChip.setChecked(true);
                    newChip.setClickable(true);

                    int insertIndex = Math.max(0, group.getChildCount() - 1);
                    group.addView(newChip, insertIndex);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void addExpirationField() {
        String quantityText =
                quantityEditText.getText().toString().trim();

        if (quantityText.isEmpty()) {
            quantityEditText.setError("Введите количество");
            Toast.makeText(
                    this,
                    "Сначала введите количество",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int maxCount;

        try {
            maxCount = Integer.parseInt(quantityText);
        } catch (Exception e) {
            quantityEditText.setError("Введите целое число");
            Toast.makeText(
                    this,
                    "Количество должно быть целым числом",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (expirationFieldCount >= maxCount) {
            Toast.makeText(
                    this,
                    "Нельзя добавить больше сроков, чем единиц",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        expirationFieldCount++;

        EditText newField = new EditText(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(58)
                );

        params.topMargin = dpToPx(10);

        newField.setLayoutParams(params);

        newField.setBackgroundResource(R.drawable.bg_input);

        newField.setCompoundDrawablesWithIntrinsicBounds(
                0,
                0,
                R.drawable.gray_calendar,
                0
        );

        newField.setCompoundDrawablePadding(dpToPx(8));

        newField.setHint(
                "Срок для "
                        + expirationFieldCount
                        + " единицы:"
        );

        newField.setPadding(
                dpToPx(20),
                0,
                dpToPx(20),
                0
        );

        newField.setTextColor(
                ContextCompat.getColor(this, R.color.dark)
        );

        newField.setHintTextColor(
                ContextCompat.getColor(this, R.color.dark)
        );

        newField.setTextSize(16);

        newField.setFocusable(false);

        setupDatePicker(newField);

        dynamicExpirationContainer.addView(newField);
    }

    private void saveMedicine() {
        String name =
                nameEditText.getText().toString().trim();

        String quantityValue =
                quantityEditText.getText().toString().trim();

        String unit =
                unitText.getText().toString().trim();

        if (name.isEmpty()) {
            nameEditText.setError("Введите название");
            return;
        }

        if (quantityValue.isEmpty()) {
            quantityEditText.setError("Введите количество");
            return;
        }

        int quantityCount;

        try {
            quantityCount = Integer.parseInt(quantityValue);
        } catch (Exception e) {
            quantityEditText.setError("Введите целое число");
            Toast.makeText(
                    this,
                    "Количество должно быть целым числом",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (quantityCount <= 0) {
            quantityEditText.setError("Количество должно быть больше 0");
            return;
        }

        if (unit.equals("Единица:")
                || unit.equals("Единица")
                || unit.equals("Выберите единицу")
                || unit.equals(getString(R.string.unit))
                || unit.isEmpty()) {

            unitText.setText("Выберите единицу");
            unitText.setError("Выберите единицу");

            Toast.makeText(
                    this,
                    "Выберите единицу измерения",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        ArrayList<String> expirationList =
                collectExpirationDates(quantityCount);

        if (expirationList == null) {
            return;
        }

        String expiration =
                expirationList.get(0);

        String quantity =
                quantityValue + " " + unit;

        EditText substanceEditText =
                findViewById(R.id.substanceEditText);

        EditText notesEditText =
                findViewById(R.id.notesEditText);

        String substance =
                substanceEditText.getText()
                        .toString()
                        .trim();

        String notes =
                notesEditText.getText()
                        .toString()
                        .trim();

        ArrayList<String> selectedTags =
                collectSelectedTags();

        Medicine medicine = new Medicine(
                name,
                quantity,
                expiration,
                selectedPhotoUri,
                substance,
                notes,
                selectedTags,
                expirationList
        );

        int kitIndex =
                getIntent().getIntExtra(
                        "kit_index",
                        -1
                );

        if (kitIndex != -1
                && kitIndex < AppData.kits.size()) {

            AppData.kits
                    .get(kitIndex)
                    .getMedicines()
                    .add(medicine);
        }

        finish();
    }

    private ArrayList<String> collectExpirationDates(int quantityCount) {
        ArrayList<String> dates = new ArrayList<>();

        if (expirationEditText.getVisibility() == View.VISIBLE) {
            String expiration =
                    expirationEditText.getText()
                            .toString()
                            .trim();

            if (expiration.isEmpty()) {
                expirationEditText.setError("Введите срок годности");
                Toast.makeText(
                        this,
                        "Введите срок годности",
                        Toast.LENGTH_SHORT
                ).show();

                return null;
            }

            for (int i = 0; i < quantityCount; i++) {
                dates.add(expiration);
            }

            return dates;
        }

        if (dynamicExpirationContainer.getChildCount() != quantityCount) {
            Toast.makeText(
                    this,
                    "Количество сроков должно совпадать с количеством единиц",
                    Toast.LENGTH_LONG
            ).show();

            return null;
        }

        for (int i = 0;
             i < dynamicExpirationContainer.getChildCount();
             i++) {

            EditText field =
                    (EditText)
                            dynamicExpirationContainer.getChildAt(i);

            String value =
                    field.getText().toString().trim();

            if (value.isEmpty()) {
                field.setError("Введите срок");

                Toast.makeText(
                        this,
                        "Введите срок для каждой единицы",
                        Toast.LENGTH_SHORT
                ).show();

                return null;
            }

            dates.add(value);
        }

        return dates;
    }

    private ArrayList<String> collectSelectedTags() {
        ArrayList<String> selectedTags =
                new ArrayList<>();

        for (ChipGroup group : allTagGroups) {
            for (int i = 0;
                 i < group.getChildCount();
                 i++) {

                View child =
                        group.getChildAt(i);

                if (child instanceof Chip) {
                    Chip chip =
                            (Chip) child;

                    String text =
                            chip.getText().toString();

                    String lowerText =
                            text.toLowerCase();

                    if (chip.isChecked()
                            && !lowerText.contains("свой")
                            && !lowerText.contains("добавить")) {

                        if (!selectedTags.contains(text)) {
                            selectedTags.add(text);
                        }
                    }
                }
            }
        }

        return selectedTags;
    }

    private void setupDatePicker(EditText editText) {
        editText.setFocusable(false);

        editText.setOnClickListener(v -> {
            Calendar calendar =
                    Calendar.getInstance();

            int year =
                    calendar.get(Calendar.YEAR);

            int month =
                    calendar.get(Calendar.MONTH);

            int day =
                    calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            AddMedicineActivity.this,
                            (view, selectedYear,
                             selectedMonth,
                             selectedDay) -> {

                                Calendar selectedDate =
                                        Calendar.getInstance();

                                selectedDate.set(
                                        selectedYear,
                                        selectedMonth,
                                        selectedDay
                                );

                                SimpleDateFormat format =
                                        new SimpleDateFormat(
                                                "dd.MM.yyyy",
                                                Locale.getDefault()
                                        );

                                editText.setText(
                                        format.format(
                                                selectedDate.getTime()
                                        )
                                );
                            },
                            year,
                            month,
                            day
                    );

            datePickerDialog.show();
        });
    }

    private void setupUnitDropdown() {
        unitText.setOnClickListener(v -> {
            PopupMenu popupMenu =
                    new PopupMenu(
                            AddMedicineActivity.this,
                            unitText
                    );

            popupMenu.getMenu().add("упаковок");
            popupMenu.getMenu().add("таблеток");
            popupMenu.getMenu().add("капсул");
            popupMenu.getMenu().add("ампул");
            popupMenu.getMenu().add("мл");
            popupMenu.getMenu().add("шт");

            popupMenu.setOnMenuItemClickListener(item -> {
                unitText.setText(item.getTitle());
                unitText.setError(null);

                return true;
            });

            popupMenu.show();
        });
    }

    private void setSameExpirationSelected(
            boolean isYesSelected
    ) {
        if (isYesSelected) {
            expirationEditText.setVisibility(
                    View.VISIBLE
            );

            multipleExpirationContainer.setVisibility(
                    View.GONE
            );

            sameExpirationYesButton
                    .setCardBackgroundColor(
                            ContextCompat.getColor(
                                    this,
                                    R.color.super_light_turquoise
                            )
                    );

            sameExpirationNoButton
                    .setCardBackgroundColor(
                            ContextCompat.getColor(
                                    this,
                                    android.R.color.transparent
                            )
                    );

        } else {
            expirationEditText.setVisibility(
                    View.GONE
            );

            multipleExpirationContainer.setVisibility(
                    View.VISIBLE
            );

            sameExpirationYesButton
                    .setCardBackgroundColor(
                            ContextCompat.getColor(
                                    this,
                                    android.R.color.transparent
                            )
                    );

            sameExpirationNoButton
                    .setCardBackgroundColor(
                            ContextCompat.getColor(
                                    this,
                                    R.color.super_light_turquoise
                            )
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
