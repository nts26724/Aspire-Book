package com.example.midterm.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.midterm.database.AppDatabase;
import com.example.midterm.database.FavoriteDao;
import com.example.midterm.model.Favorite;
import com.example.midterm.model.Food;
import com.example.midterm.model.Saved;

import java.util.List;

public class FavoriteRepository {

    private FavoriteDao favoriteDao;

    public FavoriteRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        favoriteDao = db.favoriteDao();
    }

    public LiveData<List<String>> getFavorite() {
        return favoriteDao.getAllFavorite();
    }

    public void insert(String id, String ingredients) {
        favoriteDao.insert(new Favorite(id, ingredients));
    }

    public void deleteById(String id) {
        favoriteDao.deleteById(id);
    }

    public LiveData<Boolean> isFavoriteLive(String id) {
        return favoriteDao.isFavoriteLive(id);
    }
    public Boolean isFavoriteSync(String id) {
        return favoriteDao.isFavoriteSync(id);
    }

    public LiveData<List<String>> getFavoriteByIngredient(String ingredient) {
        return favoriteDao.getFavoriteByIngredient(ingredient);
    }
}
