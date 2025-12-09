package com.example.midterm.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite")
public class Favorite {

    @NonNull
    @PrimaryKey(autoGenerate = false)
    private String idFood;

    private String ingredients;

    public Favorite(@NonNull String idFood, String ingredients) {
        this.idFood = idFood;
        this.ingredients = ingredients;
    }

    @NonNull
    public String getIdFood() {
        return idFood;
    }

    public String getIngredients() {
        return ingredients;
    }
}
