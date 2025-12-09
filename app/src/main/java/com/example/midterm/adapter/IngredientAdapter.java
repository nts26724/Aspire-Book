package com.example.midterm.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.example.midterm.R;
import com.example.midterm.listener.OnFoodActionListener;
import com.example.midterm.model.Food;
import com.example.midterm.viewmodel.FavoriteViewModel;
import com.example.midterm.viewmodel.SavedViewModel;

import java.util.ArrayList;
import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.IngredientViewHolder> {

    private List<String> ingredientList = new ArrayList<>();
    private List<String> measureList = new ArrayList<>();



    public IngredientAdapter(List<String> ingredientList, List<String> measureList) {
        this.ingredientList = ingredientList;
        this.measureList = measureList;
    }
    public void setData(List<String> ingredientList, List<String> measureList) {
        this.ingredientList = ingredientList;
        this.measureList = measureList;
        notifyDataSetChanged();
    }


    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_list_ingredient, parent, false);

        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        holder.ingredientField.setText(
            measureList.get(position) + " " + ingredientList.get(position)
        );
    }

    @Override
    public int getItemCount() {
        return ingredientList.size();
    }

    public static class IngredientViewHolder extends RecyclerView.ViewHolder {

        TextView ingredientField;


        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);

            ingredientField = itemView.findViewById(R.id.ingredientField);
        }
    }
}


