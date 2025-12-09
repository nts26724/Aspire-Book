package com.example.midterm.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.midterm.model.Food;

import java.util.List;

@Dao
public interface FoodDao {

    @Query("SELECT * FROM foods")
    LiveData<List<Food>> getAllFoods();

    @Query("SELECT * FROM foods WHERE id IN (:ids)")
    LiveData<List<Food>> getFoodsByIds(List<String> ids);

    @Insert
    void insert(Food food);

    @Query("DELETE FROM foods")
    void deleteAll();

    @Query("SELECT EXISTS(SELECT 1 FROM foods WHERE id = :id LIMIT 1)")
    boolean isExists(String id);

    @Query("DELETE FROM foods WHERE id = :id")
    void deleteByID(String id);
}

