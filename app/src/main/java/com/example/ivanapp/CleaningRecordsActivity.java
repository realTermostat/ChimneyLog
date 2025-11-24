package com.example.ivanapp;

import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class CleaningRecordsActivity extends AppCompatActivity {
    private AppDatabase db;
    private Executor executor = Executors.newSingleThreadExecutor();
    private CleaningRecordAdapter adapter;
    private int userId;

    private EditText dateInput;
    private CheckBox checkDimnjak, checkDimnjakCentralni, checkDimnjakPlinski,
            checkDimnjakPlinskiCentralni, checkPecCentralna, checkStednjak,
            checkOdbijaKontrolu;

    private Button saveBtn;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cleaning_records);

        userId = getIntent().getIntExtra("userId", -1);
        db = AppDatabase.getInstance(this);

        recyclerView = findViewById(R.id.recordsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        dateInput = findViewById(R.id.dateInput);
        checkDimnjak = findViewById(R.id.checkDimnjak);
        checkDimnjakCentralni = findViewById(R.id.checkDimnjakCentralni);
        checkDimnjakPlinski = findViewById(R.id.checkDimnjakPlinski);
        checkDimnjakPlinskiCentralni = findViewById(R.id.checkDimnjakPlinskiCentralni);
        checkPecCentralna = findViewById(R.id.checkPecCentralna);
        checkStednjak = findViewById(R.id.checkStednjak);
        checkOdbijaKontrolu = findViewById(R.id.checkOdbijaKontrolu);
        saveBtn = findViewById(R.id.saveRecordBtn);

        // Automatski datum
        String today = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            today = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        }
        dateInput.setText(today);

        // Dohvati User iz baze i inicijaliziraj adapter s headerom
        executor.execute(() -> {
            User user = db.userDao().getUserById(userId);

            runOnUiThread(() -> {
                adapter = new CleaningRecordAdapter(db, executor, this::loadRecords, user);
                recyclerView.setAdapter(adapter);

                // učitaj postojeće zapise
                loadRecords();
            });
        });

        // Spremanje novog zapisa
        saveBtn.setOnClickListener(v -> {
            String dateStr = dateInput.getText().toString().trim();

            // Ako nema točke na kraju, dodaj je
            if (!dateStr.endsWith(".")) {
                dateStr += ".";
            }

            // Provjera ispravnog formata datuma
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy.");
            sdf.setLenient(false);
            try {
                Date date = sdf.parse(dateStr); // baca ParseException ako format nije ispravan
            } catch (ParseException e) {
                Toast.makeText(this, "Datum nije ispravno napisan! Koristi format dd.MM.yyyy.", Toast.LENGTH_SHORT).show();
                return; // prekid, zapis se ne sprema
            }

            // Provjera barem jednog checkboxa
            if (!checkDimnjak.isChecked() && !checkDimnjakCentralni.isChecked() &&
                    !checkDimnjakPlinski.isChecked() && !checkDimnjakPlinskiCentralni.isChecked() &&
                    !checkPecCentralna.isChecked() && !checkStednjak.isChecked() &&
                    !checkOdbijaKontrolu.isChecked()) {
                Toast.makeText(this, "Odaberite barem jednu opciju!", Toast.LENGTH_SHORT).show();
                return; // prekid, zapis se ne sprema
            }

            CleaningRecord record = new CleaningRecord(
                    userId,
                    dateStr,
                    checkDimnjak.isChecked(),
                    checkDimnjakCentralni.isChecked(),
                    checkDimnjakPlinski.isChecked(),
                    checkDimnjakPlinskiCentralni.isChecked(),
                    checkPecCentralna.isChecked(),
                    checkStednjak.isChecked(),
                    checkOdbijaKontrolu.isChecked()
            );

            executor.execute(() -> {
                db.cleaningRecordDao().insert(record);
                runOnUiThread(() -> {
                    loadRecords();
                    clearInputs();
                });
            });
        });
    }

    private void clearInputs() {
        dateInput.setText("");
        checkDimnjak.setChecked(false);
        checkDimnjakCentralni.setChecked(false);
        checkDimnjakPlinski.setChecked(false);
        checkDimnjakPlinskiCentralni.setChecked(false);
        checkPecCentralna.setChecked(false);
        checkStednjak.setChecked(false);
        checkOdbijaKontrolu.setChecked(false);
    }

    private void loadRecords() {
        executor.execute(() -> {
            List<CleaningRecord> records = db.cleaningRecordDao().getRecordsForUser(userId);
            runOnUiThread(() -> adapter.setData(records));
        });
    }
}
