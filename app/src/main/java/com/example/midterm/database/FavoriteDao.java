package com.example.midterm.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.midterm.model.Favorite;
import com.example.midterm.model.Food;

import java.util.List;

@Dao
public interface FavoriteDao {
    @Query("SELECT idFood FROM favorite")
    LiveData<List<String>> getAllFavorite();

    @Insert
    void insert(Favorite favorite);

    @Query("DELETE FROM favorite")
    void deleteAll();

    @Query("SELECT EXISTS(SELECT 1 FROM favorite WHERE idFood = :id LIMIT 1)")
    LiveData<Boolean> isFavoriteLive(String id);

    @Query("SELECT EXISTS(SELECT 1 FROM favorite WHERE idFood = :id LIMIT 1)")
    Boolean isFavoriteSync(String id);

    @Query("DELETE FROM favorite WHERE idFood = :id")
    void deleteById(String id);

    @Query("SELECT idFood FROM favorite WHERE ingredients LIKE '%' || :ingredient || '%' ")
    LiveData<List<String>> getFavoriteByIngredient(String ingredient);
}
