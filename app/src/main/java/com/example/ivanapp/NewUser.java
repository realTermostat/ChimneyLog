package com.example.ivanapp;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class NewUser extends AppCompatActivity {
    private EditText editTextName, editTextCity, editTextStreet, editTextHouseNumber;
    private Button buttonSave;
    private AppDatabase db;
    private final Executor executor = Executors.newSingleThreadExecutor();

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_user);

        db = AppDatabase.getInstance(this);

        editTextName = findViewById(R.id.editTextName);
        editTextCity = findViewById(R.id.editTextCity);
        editTextStreet = findViewById(R.id.editTextStreet);
        editTextHouseNumber = findViewById(R.id.editTextHouseNumber);
        buttonSave = findViewById(R.id.buttonSave);

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveUserToDatabase();
            }
        });
    }

    private void saveUserToDatabase() {
        String name = editTextName.getText().toString().trim();
        String city = editTextCity.getText().toString().trim();
        String street = editTextStreet.getText().toString().trim();
        String houseNumber = editTextHouseNumber.getText().toString().trim();

        if (name.isEmpty() || city.isEmpty() || street.isEmpty() || houseNumber.isEmpty()) {
            Toast.makeText(this, "Molimo unesite sve podatke.", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = new User(name, city, street, houseNumber);

        executor.execute(() -> {
            db.userDao().insertUser(user);
            runOnUiThread(() -> {
                Toast.makeText(this, "Korisnik spremljen!", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}
