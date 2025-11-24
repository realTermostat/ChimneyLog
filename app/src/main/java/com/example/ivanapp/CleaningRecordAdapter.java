package com.example.ivanapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

public class CleaningRecordAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> { // <-- PROMJENA: promijenjeno na RecyclerView.ViewHolder
    private static final int TYPE_HEADER = 0; // <-- PROMJENA
    private static final int TYPE_ITEM = 1;   // <-- PROMJENA

    private List<CleaningRecord> records = new ArrayList<>();
    private AppDatabase db;
    private Executor executor;
    private Runnable onDataChanged;

    private User user; // <-- PROMJENA: dodajemo korisnika za header

    // <-- PROMJENA: dodajemo User u konstruktor
    public CleaningRecordAdapter(AppDatabase db, Executor executor, Runnable onDataChanged, User user) {
        this.db = db;
        this.executor = executor;
        this.onDataChanged = onDataChanged;
        this.user = user;
    }

    public void setData(List<CleaningRecord> newData) {
        records = newData;
        notifyDataSetChanged();
    }

    // <-- PROMJENA: tip reda (header ili zapis)
    @Override
    public int getItemViewType(int position) {
        return (position == 0) ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) { // <-- PROMJENA: kreiramo header
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new HeaderViewHolder(view);
        } else { // <-- PROMJENA: kreiramo zapis
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_2, parent, false);
            return new RecordViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_HEADER) { // <-- PROMJENA: postavljamo header
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.text.setText("Adresa: " + user.getCity() + ", "
                    + user.getStreet() + " " + user.getHouseNumber());
        } else {
            CleaningRecord r = records.get(position - 1); // <-- PROMJENA: -1 jer prvi red je header
            RecordViewHolder vh = (RecordViewHolder) holder;

            // Datum
            vh.text1.setText("Datum: " + r.date);

            // Tekst s odvojenim opcijama crtom "|"
            StringBuilder options = new StringBuilder();
            if (r.dimnjak) options.append("Dimnjak | ");
            if (r.dimnjak_centralni) options.append("Dimnjak centralni | ");
            if (r.dimnjak_plinski) options.append("Dimnjak plinski | ");
            if (r.dimnjak_plinski_centralni) options.append("Dimnjak plinski centralni | ");
            if (r.pec_centralna) options.append("Peć centralna | ");
            if (r.stednjak) options.append("Štednjak | ");
            if (r.odbija_kontrolu) options.append("Odbija kontrolu | ");

            if (options.toString().endsWith(" | ")) {
                options.setLength(options.length() - 3);
            }

            vh.text2.setText(options.toString());

            // Naizmjenična boja reda (sada ne mijenjamo header)
            if ((position % 2) == 0) {
                vh.itemView.setBackgroundColor(Color.parseColor("#F9F9F9"));
            } else {
                vh.itemView.setBackgroundColor(Color.WHITE);
            }

            // Potvrda brisanja
            vh.itemView.setOnLongClickListener(v -> {
                new androidx.appcompat.app.AlertDialog.Builder(vh.itemView.getContext())
                        .setTitle("Potvrda brisanja")
                        .setMessage("Obriši zapis?")
                        .setPositiveButton("Da", (dialog, which) -> {
                            executor.execute(() -> {
                                db.cleaningRecordDao().delete(r);
                                onDataChanged.run();
                            });
                        })
                        .setNegativeButton("Ne", null)
                        .show();
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return records.size() + 1; // <-- PROMJENA: +1 zbog headera
    }

    // <-- PROMJENA: header ViewHolder
    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView text;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(android.R.id.text1);
        }
    }

    // Zadržavamo tvoj postojeći RecordViewHolder
    static class RecordViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;
        public RecordViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}


