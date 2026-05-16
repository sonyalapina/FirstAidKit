package com.example.firstaidkit;

import java.util.ArrayList;

public class Medicine {

    private String name;
    private String quantity;
    private String expiration;
    private String photoUri;

    private String substance;
    private String notes;

    private ArrayList<String> tags;
    private ArrayList<String> expirations;

    public Medicine(
            String name,
            String quantity,
            String expiration,
            String photoUri,
            String substance,
            String notes,
            ArrayList<String> tags
    ) {
        this(
                name,
                quantity,
                expiration,
                photoUri,
                substance,
                notes,
                tags,
                makeDefaultExpirations(expiration)
        );
    }

    public Medicine(
            String name,
            String quantity,
            String expiration,
            String photoUri,
            String substance,
            String notes,
            ArrayList<String> tags,
            ArrayList<String> expirations
    ) {
        this.name = name;
        this.quantity = quantity;
        this.expiration = expiration;
        this.photoUri = photoUri;
        this.substance = substance;
        this.notes = notes;

        if (tags == null) {
            this.tags = new ArrayList<>();
        } else {
            this.tags = tags;
        }

        if (expirations == null || expirations.isEmpty()) {
            this.expirations = makeDefaultExpirations(expiration);
        } else {
            this.expirations = expirations;
        }
    }

    private static ArrayList<String> makeDefaultExpirations(String expiration) {
        ArrayList<String> result = new ArrayList<>();

        if (expiration != null && !expiration.trim().isEmpty()) {
            result.add(expiration);
        }

        return result;
    }

    public String getName() {
        return name;
    }

    public String getQuantity() {
        return quantity;
    }

    public String getExpiration() {
        return expiration;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public String getSubstance() {
        return substance;
    }

    public String getNotes() {
        return notes;
    }

    public ArrayList<String> getTags() {
        return tags;
    }

    public ArrayList<String> getExpirations() {
        return expirations;
    }
}
