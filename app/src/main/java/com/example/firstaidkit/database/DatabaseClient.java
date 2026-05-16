package com.example.firstaidkit.database;

import android.content.Context;

import androidx.room.Room;

public class DatabaseClient {

    private static AppDatabase database;

    public static AppDatabase getInstance(Context context) {

        if (database == null) {

            database = Room.databaseBuilder(
                            context,
                            AppDatabase.class,
                            "first_aid_kit_db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
        }

        return database;
    }
}