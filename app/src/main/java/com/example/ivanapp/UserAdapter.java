package com.example.ivanapp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filterable;
import android.widget.TextView;
import android.widget.Filter;
import android.widget.Filterable;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> implements Filterable {
    private Context context;
    private List<User> userList;

    private List<User> fullList;
    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
        this.fullList = new ArrayList<>(userList);
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.user_item, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.tvName.setText(user.getName());
        holder.tvAddress.setText(user.getCity() + ", " + user.getStreet() + " " + user.getHouseNumber());

        // Klik otvara CleaningRecordsActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, CleaningRecordsActivity.class);
            intent.putExtra("userId", user.getId());
            context.startActivity(intent);
        });

        // Dugi klik za brisanje korisnika
        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Brisanje korisnika")
                    .setMessage("Želite li obrisati korisnika " + user.getName() + "?")
                    .setPositiveButton("Da", (dialog, which) -> {
                        // Brisanje iz baze u background threadu
                        new Thread(() -> {
                            AppDatabase db = AppDatabase.getInstance(context);
                            db.userDao().delete(user);

                            // Ažuriraj listu na glavnom threadu
                            ((Activity) context).runOnUiThread(() -> {
                                userList.remove(position);
                                notifyItemRemoved(position);
                            });
                        }).start();
                    })
                    .setNegativeButton("Ne", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddress;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvAddress = itemView.findViewById(R.id.tvUserAddress);
        }
    }

    public void updateData(List<User> newList) {
        userList = newList;
        fullList = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String query = constraint.toString().trim().toLowerCase();
                List<User> filteredList = new ArrayList<>(fullList); // startamo s punom listom

                if (!query.isEmpty()) {
                    String[] words = query.split("\\s+"); // razdvoji po razmacima

                    for (String word : words) {
                        List<User> tempList = new ArrayList<>();
                        for (User u : filteredList) {
                            boolean wordMatches = u.getName().toLowerCase().contains(word)
                                    || u.getCity().toLowerCase().contains(word)
                                    || u.getStreet().toLowerCase().contains(word)
                                    || String.valueOf(u.getHouseNumber()).contains(word); // točno podudaranje broja

                            if (wordMatches) {
                                tempList.add(u); // samo oni koji odgovaraju ovoj riječi
                            }
                        }
                        filteredList = tempList; // suzimo listu za sljedeću riječ
                    }
                }

                FilterResults results = new FilterResults();
                results.values = filteredList;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                userList.clear();
                userList.addAll((List<User>) results.values);
                notifyDataSetChanged();
            }
        };
    }
}