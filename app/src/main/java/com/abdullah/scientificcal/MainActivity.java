package com.abdullah.scientificcal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize navigation buttons
        Button btnScientific  = findViewById(R.id.btnScientific);
        Button btnMatrix      = findViewById(R.id.btnMatrix);
        Button btnPermComb    = findViewById(R.id.btnPermComb);
        Button btnStats       = findViewById(R.id.btnStats);

        // Set up click listeners to navigate to different calculator modules
        btnScientific.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ScientificActivity.class);
            startActivity(intent);
        });

        btnMatrix.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MatrixActivity.class);
            startActivity(intent);
        });

        btnPermComb.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PermCombActivity.class);
            startActivity(intent);
        });

        btnStats.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatisticsActivity.class);
            startActivity(intent);
        });
    }
}