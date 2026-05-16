package com.example.firstaidkit;

import java.util.ArrayList;

public class AppData {

    public static ArrayList<Kit> kits = new ArrayList<>();

    public static ArrayList<ShoppingItem> shoppingItems = new ArrayList<>();

    public static ArrayList<DocumentCategory> documentCategories = new ArrayList<>();

    static {
        documentCategories.add(new DocumentCategory("Рецепты"));
        documentCategories.add(new DocumentCategory("Справки"));
        documentCategories.add(new DocumentCategory("Заключения"));
    }
}