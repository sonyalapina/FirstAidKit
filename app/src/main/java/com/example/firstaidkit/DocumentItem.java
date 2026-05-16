package com.example.firstaidkit;

public class DocumentItem {

    private String title;
    private String date;
    private String notes;
    private String photoUri;

    public DocumentItem(
            String title,
            String date,
            String notes,
            String photoUri
    ) {
        this.title = title;
        this.date = date;
        this.notes = notes;
        this.photoUri = photoUri;
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }

    public String getPhotoUri() {
        return photoUri;
    }
}