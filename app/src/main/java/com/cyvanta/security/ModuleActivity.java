package com.cyvanta.security;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;

public class ModuleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_module);

        TextView tvTitle = findViewById(R.id.tvModuleTitle);
        TextView tvDescription = findViewById(R.id.tvModuleDescription);

        String title = getIntent().getStringExtra("module_title");
        String description = getIntent().getStringExtra("module_description");

        tvTitle.setText(title);
        tvDescription.setText(description);
    }
}
