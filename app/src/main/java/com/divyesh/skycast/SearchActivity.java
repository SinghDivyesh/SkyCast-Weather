package com.divyesh.skycast;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

public class SearchActivity extends AppCompatActivity {

    EditText etCity;
    Button btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        etCity = findViewById(R.id.etCity);
        btnSearch = findViewById(R.id.btnSearch);

        btnSearch.setOnClickListener(v -> {

            String cityName = etCity.getText().toString().trim();

            Intent intent = new Intent();
            intent.putExtra("city", cityName);
            setResult(RESULT_OK, intent);
            finish();

        });
    }
}