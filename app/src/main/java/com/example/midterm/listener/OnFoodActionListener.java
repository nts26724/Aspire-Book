package com.example.midterm.listener;

import com.example.midterm.model.Food;

public interface OnFoodActionListener {
    void onFavoriteClick(Food food);
    void onSavedClick(Food food);
    void onNameClick(Food food);
}
