package com.example.ivanapp;

import android.os.Bundle;
import android.widget.SearchView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UserListActivity extends AppCompatActivity {
    private AppDatabase db;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private RecyclerView recyclerView;
    private UserAdapter adapter;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        recyclerView = findViewById(R.id.usersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        searchView = findViewById(R.id.searchUsers);

        db = AppDatabase.getInstance(this);

        // Učitaj sve korisnike iz baze i postavi adapter
        executor.execute(() -> {
            List<User> users = db.userDao().getAllUsers();

            runOnUiThread(() -> {
                adapter = new UserAdapter(UserListActivity.this, users);
                recyclerView.setAdapter(adapter);
            });
        });

        // SearchView listener: filtriranje ide direktno kroz adapter
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterUsers(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterUsers(newText);
                return true;
            }
        });
    }

    private void filterUsers(String query) {
        // Koristi adapterov filter, step-by-step logika je u adapteru
        if (adapter != null) {
            adapter.getFilter().filter(query);
        }
    }
}
