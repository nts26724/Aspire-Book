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

public class ListFoodAdapter extends RecyclerView.Adapter<ListFoodAdapter.FoodViewHolder> {

    private List<Food> foodList = new ArrayList<>();
    private OnFoodActionListener listener;
    private FavoriteViewModel favoriteViewModel;
    private SavedViewModel savedViewModel;
    private LifecycleOwner lifecycleOwner;




    public ListFoodAdapter(FavoriteViewModel favVm, SavedViewModel savVm, LifecycleOwner owner) {
        this.favoriteViewModel = favVm;
        this.savedViewModel = savVm;
        this.lifecycleOwner = owner;
    }

    public void setData(List<Food> foods) {
        this.foodList = foods;
        notifyDataSetChanged();
    }

    public void setListener(OnFoodActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_list_food, parent, false);

        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        Food f = foodList.get(position);
        holder.txtName.setText(f.getName());

        favoriteViewModel.isFavorite(f.getId()).observe(lifecycleOwner, isFav -> {
            holder.favorite.setImageResource(
                    isFav ? R.drawable.ic_favorite : R.drawable.ic_non_favorite
            );
        });

        savedViewModel.isSaved(f.getId()).observe(lifecycleOwner, isSav -> {
            holder.saved.setImageResource(
                    isSav ? R.drawable.ic_save : R.drawable.ic_non_save
            );
        });

        holder.favorite.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFavoriteClick(f);
            }
        });

        holder.saved.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSavedClick(f);
            }
        });

        holder.txtName.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNameClick(f);
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class FoodViewHolder extends RecyclerView.ViewHolder {

        TextView txtName;
        ImageView favorite, saved;



        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtFoodName);
            favorite = itemView.findViewById(R.id.favorite);
            saved = itemView.findViewById(R.id.saved);
        }
    }
}

