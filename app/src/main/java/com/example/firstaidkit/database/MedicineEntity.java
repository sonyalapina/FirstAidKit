package com.example.firstaidkit.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "medicines")
public class MedicineEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;

    public String quantity;

    public String expiration;
}