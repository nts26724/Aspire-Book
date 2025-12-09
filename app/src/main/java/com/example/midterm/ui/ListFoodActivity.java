package com.example.midterm.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Looper;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.midterm.R;
import com.example.midterm.adapter.ListFoodAdapter;
import com.example.midterm.database.AppDatabase;
import com.example.midterm.listener.OnFoodActionListener;
import com.example.midterm.model.Food;
import com.example.midterm.network.NetworkUtils;
import com.example.midterm.viewmodel.FavoriteViewModel;
import com.example.midterm.viewmodel.FoodViewModel;
import com.example.midterm.viewmodel.SavedViewModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ListFoodActivity extends AppCompatActivity {
    private FavoriteViewModel favoriteViewModel;
    private SavedViewModel savedViewModel;
    private FoodViewModel foodViewModel;
    ListFoodAdapter adapter;
    RecyclerView recyclerView;
    List<Food> listFood;
    TextView btnAll, btnFavorite, btnSaved, notification;
    MediatorLiveData<List<Food>> favoriteFoods;
    MediatorLiveData<List<Food>> savedFoods;
    MediatorLiveData<List<Food>> favoriteFoodsByIngredient;
    MediatorLiveData<List<Food>> savedFoodsByIngredient;
    SearchView search;
    private String status = "All";
    private long lastSubmitTime = 0;
    public final int REQUEST_CODE = 100;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_food);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.listFoodActivity), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.listFood);
        btnAll = findViewById(R.id.btnAll);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnSaved = findViewById(R.id.btnSaved);
        notification = findViewById(R.id.notification);
        search = findViewById(R.id.search);


        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                long now = System.currentTimeMillis();
                if (now - lastSubmitTime < 400) {
                    return true;
                }
                lastSubmitTime = now;

                search();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });


        foodViewModel = new ViewModelProvider(this).get(FoodViewModel.class);

        favoriteViewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);
        favoriteViewModel.toastMessage.observe(this, msg -> {
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });
        favoriteViewModel.ids.observe(this, ids -> {});



        savedViewModel = new ViewModelProvider(this).get(SavedViewModel.class);
        savedViewModel.toastMessage.observe(this, msg -> {
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });
        savedViewModel.ids.observe(this, ids -> {});


        favoriteFoods = new MediatorLiveData<>();
        savedFoods = new MediatorLiveData<>();
        favoriteFoodsByIngredient = new MediatorLiveData<>();
        savedFoodsByIngredient = new MediatorLiveData<>();


        listFood = new ArrayList<>();
        adapter = new ListFoodAdapter(favoriteViewModel, savedViewModel, this);
        adapter.setData(listFood);
        recyclerView.setAdapter(adapter);


        if (NetworkUtils.hasInternet(this)) {
            loadRandom10Foods();
        } else {
            loadFavorite();
        }





        btnAll.setOnClickListener(v -> {
            favoriteFoods.removeObservers(this);
            savedFoods.removeObservers(this);
            btnFavorite.setBackgroundColor(Color.WHITE);
            btnSaved.setBackgroundColor(Color.WHITE);
            btnAll.setBackgroundColor(Color.parseColor("#feddbc"));
            status = "All";

            new Thread(() -> {
                if (NetworkUtils.hasInternet(this)) {
                    loadRandom10Foods();
                } else {
                    runOnUiThread(() -> {
                        recyclerView.setVisibility(View.GONE);
                        notification.setText("No network connection");
                        notification.setVisibility(View.VISIBLE);
                    });
                }
            }).start();
        });

        btnFavorite.setOnClickListener(v -> {
            savedFoods.removeObservers(this);
            btnAll.setBackgroundColor(Color.WHITE);
            btnSaved.setBackgroundColor(Color.WHITE);
            btnFavorite.setBackgroundColor(Color.parseColor("#feddbc"));
            status = "Favorite";
            loadFavorite();
        });

        btnSaved.setOnClickListener(v -> {
            favoriteFoods.removeObservers(this);
            btnAll.setBackgroundColor(Color.WHITE);
            btnFavorite.setBackgroundColor(Color.WHITE);
            btnSaved.setBackgroundColor(Color.parseColor("#feddbc"));
            status = "Saved";
            loadSaved();
        });



        adapter.setListener(new OnFoodActionListener() {
            @Override
            public void onFavoriteClick(Food food) {
                favoriteViewModel.toggleFavorite(food);
            }

            @Override
            public void onSavedClick(Food food) {
                savedViewModel.toggleSaved(food);
            }

            @Override
            public void onNameClick(Food food) {
                Intent detailIntent = new Intent(ListFoodActivity.this, DetailActivity.class);
                detailIntent.putExtra("name", food.getName());
                detailIntent.putExtra("instruction", food.getInstructions());
                detailIntent.putExtra("ingredient", food.getIngredients());
                detailIntent.putExtra("measure", food.getMeasures());
                detailIntent.putExtra("youtubeURL", food.getYoutubeURL());
                detailIntent.putExtra("category", food.getCategory());
                detailIntent.putExtra("area", food.getArea());
                detailIntent.putExtra("id", food.getId());
                startActivity(detailIntent);
            }
        });
    }



    public void loadRandom10Foods() {
        listFood.clear();

        for (int j = 0; j < 10; j++) {
            new Thread(() -> {
                String url = "https://www.themealdb.com/api/json/v1/1/random.php";

                    JSONObject object = NetworkUtils.loadFromApi(url);

                    try {
                        JSONArray array = object.getJSONArray("meals");


                        for (int i = 0; i < array.length(); i++) {
                            JSONObject foodObj = array.getJSONObject(i);


                            listFood.add(extractFood(foodObj));
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }

                    runOnUiThread(() -> {
                        updateUI("No network connection");
                    });
            }).start();
        }

    }


    public void updateUI(String message){
        adapter.setData(listFood);
        if(adapter.getItemCount() == 0) {
            recyclerView.setVisibility(View.GONE);
            notification.setText(message);
            notification.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            notification.setVisibility(View.GONE);
        }
    }


    public void loadFavorite() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            runOnUiThread(() -> {
                favoriteFoods.addSource(favoriteViewModel.getFavorite(), ids -> {
                    favoriteFoods.addSource(foodViewModel.getFoodsByIds(ids), foods -> {
                        listFood.clear();
                        listFood.addAll(foods);
                        updateUI("No favorite dishes");

                    });
                });

                favoriteFoods.observe(this, foods -> {});
            });
        });
    }


    public void loadSaved() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            runOnUiThread(() -> {
                savedFoods.addSource(savedViewModel.getSaved(), ids -> {
                    savedFoods.addSource(foodViewModel.getFoodsByIds(ids), foods -> {
                        listFood.clear();
                        listFood.addAll(foods);
                        updateUI("No dishes saved");
                    });
                });

                savedFoods.observe(this, foods -> {});
            });
        });
    }


    public Food extractFood(JSONObject foodObj) throws JSONException {
        List<String> ingredientsList = new ArrayList<>();
        List<String> measuresList = new ArrayList<>();

        for(int k = 1; k <= 20; k++) {
            String ingredient = foodObj.optString("strIngredient" + k);
            String measure = foodObj.optString(("strMeasure" + k));

            if(!ingredient.isEmpty() && !ingredient.equals("null")) {
                ingredientsList.add(ingredient);
                measuresList.add(measure);
            }
        }


        return new Food(foodObj.getString("idMeal"),
                foodObj.getString("strMeal"),
                foodObj.getString("strCategory"),
                foodObj.getString("strArea"),
                foodObj.getString("strInstructions"),
                String.join(",", ingredientsList),
                String.join(",", measuresList),
                foodObj.getString("strYoutube"));
    }

    public void search() {
        listFood.clear();
        String query = search.getQuery().toString();

        if(status.equals("All")) {
            new Thread(() -> {
                JSONObject object = NetworkUtils.loadFromApi(
                        "https://www.themealdb.com/api/json/v1/1/filter.php?i=" + query
                );
                try {
                    if(object != null && !object.isNull("meals")) {
                        JSONArray array = object.getJSONArray("meals");
                        for (int i = 0; i < array.length(); i++) {
                                JSONObject foodObjCurrent = array.getJSONObject(i);

                                JSONObject foodObjByID = NetworkUtils.loadFromApi(
                                        "https://www.themealdb.com/api/json/v1/1/lookup.php?i=" +
                                                foodObjCurrent.getString("idMeal")
                                );

                                JSONObject foodObj = foodObjByID.getJSONArray("meals").getJSONObject(0);

                                listFood.add(extractFood(foodObj));
                        }
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

                runOnUiThread(() -> {
                    updateUI("No dishes found");
                });
            }).start();

        } else if(status.equals("Favorite")) {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                runOnUiThread(() -> {
                    favoriteFoodsByIngredient.addSource(favoriteViewModel.getFavoriteByIngredient(query), ids -> {
                        favoriteFoodsByIngredient.addSource(foodViewModel.getFoodsByIds(ids), foods -> {
                            listFood.clear();
                            listFood.addAll(foods);
                            updateUI("No dishes found");
                        });
                    });

                    favoriteFoodsByIngredient.observe(this, foods -> {});
                    favoriteFoodsByIngredient.removeObservers(this);

                });
            });
        } else {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                runOnUiThread(() -> {
                    savedFoodsByIngredient.addSource(savedViewModel.getSavedByIngredient(query), ids -> {
                        savedFoodsByIngredient.addSource(foodViewModel.getFoodsByIds(ids), foods -> {
                            listFood.clear();
                            listFood.addAll(foods);
                            updateUI("No dishes found");
                        });
                    });

                    savedFoodsByIngredient.observe(this, foods -> {});
                    savedFoodsByIngredient.removeObservers(this);
                });
            });
        }
    }
}
