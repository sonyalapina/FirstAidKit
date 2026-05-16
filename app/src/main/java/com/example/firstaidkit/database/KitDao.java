package com.example.firstaidkit.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface KitDao {

    @Insert
    void insert(KitEntity kit);

    @Query("SELECT * FROM kits")
    List<KitEntity> getAllKits();
}