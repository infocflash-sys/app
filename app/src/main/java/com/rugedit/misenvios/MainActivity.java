package com.rugedit.misenvios;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Usar la clase utilitaria EdgeToEdgeHelper
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(R.id.main));
    }
}