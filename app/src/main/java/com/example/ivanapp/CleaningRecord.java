package com.example.ivanapp;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "cleaning_records",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("userId")} // <-- PRAVILNO, stavlja se u @Entity
)
public class CleaningRecord {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;

    public String date; // Format: "dd.MM.yyyy"
    public boolean dimnjak;
    public boolean dimnjak_centralni;
    public boolean dimnjak_plinski;
    public boolean dimnjak_plinski_centralni;

    public boolean pec_centralna;
    public boolean stednjak;
    public boolean odbija_kontrolu;


    public CleaningRecord(int userId, String date, boolean dimnjak, boolean dimnjak_centralni, boolean dimnjak_plinski,
                          boolean dimnjak_plinski_centralni, boolean pec_centralna, boolean stednjak,
                          boolean odbija_kontrolu) {
        this.userId = userId;
        this.date = date;
        this.dimnjak = dimnjak;
        this.dimnjak_centralni = dimnjak_centralni;
        this.dimnjak_plinski = dimnjak_plinski;
        this.dimnjak_plinski_centralni = dimnjak_plinski_centralni;
        this.pec_centralna = pec_centralna;
        this.stednjak = stednjak;
        this.odbija_kontrolu = odbija_kontrolu;
    }
}
