package com.example.ivanapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;

public class MainActivity extends AppCompatActivity {

    private ActivityResultLauncher<Intent> importDbLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Registracija ActivityResultLauncher-a za import baze
        importDbLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        importDatabaseFromUri(uri);
                    }
                }
        );
    }

    public void handleCLick(View v) {
        int id = v.getId();
        if (id == R.id.addItem) {
            startActivity(new Intent(this, NewUser.class));
        } else if (id == R.id.viewUsers) {
            startActivity(new Intent(this, UserListActivity.class));
        } else if (id == R.id.exportDb) {
            exportDatabaseToDownloads();
        } else if (id == R.id.importDb) {
            openDbPicker();
        }
    }

    // ---------- EXPORT baze u Downloads ----------
    private void exportDatabaseToDownloads() {
        AppDatabase db = AppDatabase.getInstance(this); // inicijalizacija baze
        db.close(); // zatvori Room instancu da svi podaci budu zapisani

        File dbFile = getDatabasePath("ivanapp_database");
        File downloadsFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File backupFile = new File(downloadsFolder, "ivanapp_backup.db");

        try (FileChannel src = new FileInputStream(dbFile).getChannel();
             FileChannel dst = new FileOutputStream(backupFile).getChannel()) {
            dst.transferFrom(src, 0, src.size());
            Toast.makeText(this, "Backup spremljen u Downloads: ivanapp_backup.db", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Greška kod backupa", Toast.LENGTH_SHORT).show();
        } finally {
            // ponovno inicijaliziraj Room
            AppDatabase.getInstance(this);
        }
    }

    // ---------- OPEN FILE PICKER u Downloads ----------
    private void openDbPicker() {
        File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        Uri uri = Uri.fromFile(downloads);

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, uri);

        importDbLauncher.launch(intent);
    }

    // ---------- IMPORT baze iz odabranog file-a ----------
    private void importDatabaseFromUri(Uri uri) {
        if (uri == null) return;

        try {
            // zatvori trenutnu Room instancu
            AppDatabase.closeInstance();

            File dbFile = getDatabasePath("ivanapp_database");

            try (InputStream input = getContentResolver().openInputStream(uri);
                 FileOutputStream output = new FileOutputStream(dbFile)) {

                byte[] buffer = new byte[1024];
                int length;
                while ((length = input.read(buffer)) > 0) {
                    output.write(buffer, 0, length);
                }
            }

            // ponovno inicijaliziraj Room
            AppDatabase.getInstance(this);
            Toast.makeText(this, "Baza uspješno uvezena!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Greška pri uvozu baze!", Toast.LENGTH_LONG).show();
        }
    }
}
