package com.example.firstaidkit.database;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(
        entities = {
                MedicineEntity.class,
                KitEntity.class
        },
        version = 2
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract MedicineDao medicineDao();

    public abstract KitDao kitDao();
}