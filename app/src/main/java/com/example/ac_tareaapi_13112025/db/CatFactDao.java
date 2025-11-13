package com.example.ac_tareaapi_13112025.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CatFactDao {
    @Insert
    long insert(CatFactEntity fact);

    @Query("SELECT * FROM cat_facts ORDER BY created_at DESC")
    List<CatFactEntity> getAll();

    @Query("DELETE FROM cat_facts")
    void clear();

    @Update
    int update(CatFactEntity fact);

    @Delete
    int delete(CatFactEntity fact);

    @Query("DELETE FROM cat_facts WHERE id = :id")
    int deleteById(long id);
}


