package com.example.firstaidkit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "kits")
public class KitEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String location;
    public String notes;
    public String photoUri;
}