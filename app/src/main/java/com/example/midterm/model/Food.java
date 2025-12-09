package com.example.midterm.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;

@Entity(tableName = "foods")
public class Food {

    @NonNull
    @PrimaryKey(autoGenerate = false)
    private String id;
    private String name;
    private String category;
    private String area;
    private String instructions;
    private String ingredients;
    private String measures;
    private String youtubeURL;




    public Food(@NonNull String id, String name, String category,
                String area, String instructions, String ingredients,
                String measures, String youtubeURL) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.area = area;
        this.instructions = instructions;
        this.ingredients = ingredients;
        this.measures = measures;
        this.youtubeURL = youtubeURL;
    }

    public String getArea() {
        return area;
    }

    public String getCategory() {
        return category;
    }

    @NonNull
    public String getId() {
        return id;
    }

    public String getInstructions() {
        return instructions;
    }

    public String getName() {
        return name;
    }

    public String getIngredients() {
        return ingredients;
    }

    public String getMeasures() {
        return measures;
    }

    public String getYoutubeURL() {
        return youtubeURL;
    }
}

