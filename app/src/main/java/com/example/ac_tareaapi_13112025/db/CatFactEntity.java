package com.example.ac_tareaapi_13112025.db;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cat_facts")
public class CatFactEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "text")
    public String text;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public CatFactEntity(@NonNull String text, long createdAt) {
        this.text = text;
        this.createdAt = createdAt;
    }
}


