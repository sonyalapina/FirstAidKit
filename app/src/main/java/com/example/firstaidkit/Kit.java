package com.example.firstaidkit;

import java.util.ArrayList;

public class Kit {

    private String name;
    private String location;
    private String notes;
    private String photoUri;

    private ArrayList<Medicine> medicines = new ArrayList<>();

    public Kit(String name, String location, String notes, String photoUri) {
        this.name = name;
        this.location = location;
        this.notes = notes;
        this.photoUri = photoUri;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getNotes() {
        return notes;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public ArrayList<Medicine> getMedicines() {
        return medicines;
    }
}