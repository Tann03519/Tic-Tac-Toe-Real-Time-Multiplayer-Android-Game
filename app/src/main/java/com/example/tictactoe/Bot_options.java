package com.example.tictactoe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Bot_options extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bot_options);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void easyButtonClick(View view) {
        Intent intent = new Intent(this, GameDisplay.class);
        intent.putExtra("mode", "vs_ai");
        intent.putExtra("difficulty", "easy");
        startActivity(intent);
    }

    public void mediumButtonClick(View view) {
        Intent intent = new Intent(this, GameDisplay.class);
        intent.putExtra("mode", "vs_ai");
        intent.putExtra("difficulty", "medium");
        startActivity(intent);
    }

    public void hardButtonClick(View view) {
        Intent intent = new Intent(this, GameDisplay.class);
        intent.putExtra("mode", "vs_ai");
        intent.putExtra("difficulty", "hard");
        startActivity(intent);
    }
}