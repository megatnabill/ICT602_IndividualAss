
package com.example.energiq;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    Button btnAboutBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        btnAboutBack = findViewById(R.id.btnAboutBack);

        btnAboutBack.setOnClickListener(v -> finish());
    }
}
