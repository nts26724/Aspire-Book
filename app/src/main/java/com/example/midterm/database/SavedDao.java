package com.example.midterm.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.midterm.model.Food;
import com.example.midterm.model.Saved;

import java.util.List;

@Dao
public interface SavedDao {
    @Query("SELECT idFood FROM saved")
    LiveData<List<String>> getAllSaved();

    @Insert
    void insert(Saved saved);

    @Query("DELETE FROM saved")
    void deleteAll();

    @Query("SELECT EXISTS(SELECT 1 FROM saved WHERE idFood = :id LIMIT 1)")
    LiveData<Boolean> isSavedLive(String id);

    @Query("SELECT EXISTS(SELECT 1 FROM saved WHERE idFood = :id LIMIT 1)")
    boolean isSavedSync(String id);

    @Query("DELETE FROM saved WHERE idFood = :id")
    void deleteById(String id);

    @Query("SELECT idFood FROM saved WHERE ingredients LIKE '%' || :ingredient || '%' ")
    LiveData<List<String>> getSavedByIngredient(String ingredient);
}
