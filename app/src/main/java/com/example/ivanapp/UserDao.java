package com.example.ivanapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface UserDao {
    @Insert
    void insertUser(User user);

    @Query("SELECT * FROM users")
    List<User> getAllUsers();

    @Query("SELECT * FROM users WHERE name LIKE '%' || :query || '%'")
    List<User> searchUsersByName(String query);
    @Delete
    void delete(User user);

    @Query("SELECT * FROM users WHERE " +
            "name LIKE '%' || :query || '%' OR " +
            "city LIKE '%' || :query || '%' OR " +
            "street LIKE '%' || :query || '%' OR " +
            "houseNumber LIKE '%' || :query || '%'")
    List<User> searchUsers(String query);

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    User getUserById(int userId);
}
