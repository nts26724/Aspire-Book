package com.example.midterm.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.midterm.database.AppDatabase;
import com.example.midterm.model.Favorite;
import com.example.midterm.model.Food;
import com.example.midterm.repository.FavoriteRepository;
import com.example.midterm.repository.FoodRepository;

import java.util.ArrayList;
import java.util.List;

public class FavoriteViewModel extends AndroidViewModel {

    private FoodRepository repoFood;
    private FavoriteRepository repoFavorite;
    public LiveData<List<String>> ids;
    private MutableLiveData<String> _toastMessage = new MutableLiveData<>();
    public LiveData<String> toastMessage = _toastMessage;



    public FavoriteViewModel(@NonNull Application application) {
        super(application);
        repoFood = new FoodRepository(application);
        repoFavorite = new FavoriteRepository(application);
        ids = repoFavorite.getFavorite();
    }

    public LiveData<List<String>> getFavorite() {
        return repoFavorite.getFavorite();
    }


    public LiveData<Boolean> isFavorite(String id) {
        return repoFavorite.isFavoriteLive(id);
    }

    public void toggleFavorite(Food food) {
        AppDatabase.databaseWriteExecutor.execute(() -> {

            if (repoFavorite.isFavoriteSync(food.getId())) {
                repoFavorite.deleteById(food.getId());
                _toastMessage.postValue("Removed from favorites list");
            } else {
                repoFavorite.insert(food.getId(), food.getIngredients());
                repoFood.insert(food);
                _toastMessage.postValue("Added to favorites list");
            }
        });
    }

    public LiveData<List<String>> getFavoriteByIngredient(String ingredient) {
        return repoFavorite.getFavoriteByIngredient(ingredient);
    }

    public void insert(String idFood, String ingredients) {
        repoFavorite.insert(idFood, ingredients);
    }

}

