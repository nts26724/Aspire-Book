package com.example.midterm.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.midterm.database.AppDatabase;
import com.example.midterm.database.FoodDao;
import com.example.midterm.model.Food;
import com.example.midterm.repository.FoodRepository;

import java.util.List;

public class FoodViewModel extends AndroidViewModel  {
    private FoodRepository repoFood;
    private LiveData<List<Food>> foods;


    public FoodViewModel(@NonNull Application application) {
        super(application);
        repoFood = new FoodRepository(application);
        foods = repoFood.getFoods();
    }

    public LiveData<List<Food>> getFoods() {
        return foods;
    }

    public LiveData<List<Food>> getFoodsByIds(List<String> ids) {
        return repoFood.getFoodsByIds(ids);
    }

    public void insert(Food f) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            repoFood.insert(f);
        });
    }
}
