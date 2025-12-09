package com.example.midterm.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.midterm.database.AppDatabase;
import com.example.midterm.database.SavedDao;
import com.example.midterm.model.Favorite;
import com.example.midterm.model.Saved;

import java.util.List;

public class SavedRepository {

    private SavedDao savedDao;

    public SavedRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        savedDao = db.savedDao();
    }

    public LiveData<List<String>> getSaved() {
        return savedDao.getAllSaved();
    }

    public void insert(String id, String ingredients) {
        savedDao.insert(new Saved(id, ingredients));
    }

    public void deleteById(String id) {
        savedDao.deleteById(id);
    }

    public LiveData<Boolean> isSavedLive(String id) {
        return savedDao.isSavedLive(id);
    }

    public boolean isSavedSync(String id) {
        return savedDao.isSavedSync(id);
    }

    public LiveData<List<String>> getSavedByIngredient(String ingredient) {
        return savedDao.getSavedByIngredient(ingredient);
    }
}
