package com.example.firstaidkit.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MedicineDao {

    @Insert
    void insert(MedicineEntity medicine);

    @Delete
    void delete(MedicineEntity medicine);

    @Query("SELECT * FROM medicines")
    List<MedicineEntity> getAllMedicines();
}