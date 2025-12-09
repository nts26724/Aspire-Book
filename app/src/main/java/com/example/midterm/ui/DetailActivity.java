package com.example.midterm.ui;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.midterm.R;
import com.example.midterm.adapter.IngredientAdapter;
import com.example.midterm.database.AppDatabase;
import com.example.midterm.model.Food;
import com.example.midterm.viewmodel.FavoriteViewModel;
import com.example.midterm.viewmodel.FoodViewModel;
import com.example.midterm.viewmodel.SavedViewModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DetailActivity extends AppCompatActivity {
    private RecyclerView listIngredient;
    private TextView nameField, instructionField, linkVideo, btnFavorite,
                    btnSaved, informationName, informationCategory, informationArea;
    private ImageView back;
    private FavoriteViewModel favoriteViewModel;
    private SavedViewModel savedViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detail), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        nameField = findViewById(R.id.nameField);
        listIngredient = findViewById(R.id.listIngredient);
        instructionField = findViewById(R.id.instructionField);
        back = findViewById(R.id.back);
        linkVideo = findViewById(R.id.linkVideo);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnSaved = findViewById(R.id.btnSaved);
        informationName = findViewById(R.id.informationName);
        informationCategory = findViewById(R.id.informationCategory);
        informationArea = findViewById(R.id.informationArea);


        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String instruction = intent.getStringExtra("instruction");
        String ingredient = intent.getStringExtra("ingredient");
        String measure = intent.getStringExtra("measure");
        String youtubeURL = intent.getStringExtra("youtubeURL");
        String category = intent.getStringExtra("category");
        String area = intent.getStringExtra("area");
        String id = intent.getStringExtra("id");


        List<String> ingredients = new ArrayList<>(Arrays.asList(ingredient.split(",")));
        List<String> measures = new ArrayList<>(Arrays.asList(measure.split(",")));


        favoriteViewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);
        favoriteViewModel.toastMessage.observe(this, msg -> {
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });
        savedViewModel = new ViewModelProvider(this).get(SavedViewModel.class);
        savedViewModel.toastMessage.observe(this, msg -> {
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });



        IngredientAdapter adapter = new IngredientAdapter(ingredients, measures);

        nameField.setText(name);
        informationName.setText("Name: " + name);
        informationCategory.setText("Category: " + category);
        informationArea.setText("Area: " + area);
        listIngredient.setAdapter(adapter);
        instructionField.setText(instruction);


        favoriteViewModel.isFavorite(id).observe(this, isFavorite -> {
            btnFavorite.setBackgroundColor(
                isFavorite ? Color.parseColor("#feddbc") : Color.WHITE
            );
        });


        savedViewModel.isSaved(id).observe(this, isSaved -> {
            btnSaved.setBackgroundColor(
                isSaved ? Color.parseColor("#feddbc") : Color.WHITE
            );
        });


        back.setOnClickListener(v -> {
            finish();
        });

        linkVideo.setOnClickListener(v -> {
            Intent youtubeIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeURL));
            youtubeIntent.setPackage("com.google.android.youtube");

            try {
                this.startActivity(youtubeIntent);
            } catch (Exception e) {
                this.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeURL)));
            }
        });

        btnFavorite.setOnClickListener(v -> {
            favoriteViewModel.toggleFavorite(new Food(
                    id,
                    name,
                    category,
                    area,
                    instruction,
                    ingredient,
                    measure,
                    youtubeURL
            ));
        });

        btnSaved.setOnClickListener(v -> {
            savedViewModel.toggleSaved(new Food(
                    id,
                    name,
                    category,
                    area,
                    instruction,
                    ingredient,
                    measure,
                    youtubeURL
            ));
        });
    }
}
