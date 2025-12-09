package com.example.midterm.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.midterm.database.AppDatabase;
import com.example.midterm.model.Food;
import com.example.midterm.repository.FoodRepository;
import com.example.midterm.repository.SavedRepository;

import java.util.ArrayList;
import java.util.List;

public class SavedViewModel extends AndroidViewModel {

    private FoodRepository repoFood;
    private SavedRepository repoSaved;
    public LiveData<List<String>> ids;
    private MutableLiveData<String> _toastMessage = new MutableLiveData<>();
    public LiveData<String> toastMessage = _toastMessage;




    public SavedViewModel(@NonNull Application application) {
        super(application);
        repoFood = new FoodRepository(application);
        repoSaved = new SavedRepository(application);
        ids = repoSaved.getSaved();

    }

    public LiveData<List<String>> getSaved() {
        return repoSaved.getSaved();
    }


    public LiveData<Boolean> isSaved(String id) {
        return repoSaved.isSavedLive(id);
    }


    public void toggleSaved(Food food) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            repoFood.insert(food);

            if (repoSaved.isSavedSync(food.getId())) {
                repoSaved.deleteById(food.getId());
                _toastMessage.postValue("Removed from saved list");
            } else {
                repoSaved.insert(food.getId(), food.getIngredients());
                _toastMessage.postValue("Added to saved list");
            }
        });
    }

    public LiveData<List<String>> getSavedByIngredient(String ingredient) {
        return repoSaved.getSavedByIngredient(ingredient);
    }

    public void insert(String idFood, String ingredients) {
        repoSaved.insert(idFood, ingredients);
    }

}
