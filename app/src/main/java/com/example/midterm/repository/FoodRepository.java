package com.example.midterm.repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.midterm.database.AppDatabase;
import com.example.midterm.database.FoodDao;
import com.example.midterm.model.Food;
import com.example.midterm.network.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

public class FoodRepository {

    private FoodDao foodDao;

    public FoodRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        foodDao = db.foodDao();
    }

    public LiveData<List<Food>> getFoods() {
        return foodDao.getAllFoods();
    }

    public LiveData<List<Food>> getFoodsByIds(List<String> ids) {
        return foodDao.getFoodsByIds(ids);
    }

    public void insert(Food f) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (!foodDao.isExists(f.getId())) {
                foodDao.insert(f);
            }
        });
    }

    public void deleteByID(String id) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            foodDao.deleteByID(id);
        });
    }
}

