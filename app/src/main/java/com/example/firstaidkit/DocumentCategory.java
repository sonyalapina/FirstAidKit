package com.example.firstaidkit;

import java.util.ArrayList;

public class DocumentCategory {

    private String name;
    private ArrayList<DocumentItem> documents = new ArrayList<>();

    public DocumentCategory(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public ArrayList<DocumentItem> getDocuments() {
        return documents;
    }
}