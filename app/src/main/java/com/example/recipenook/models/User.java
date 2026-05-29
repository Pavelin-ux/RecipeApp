package com.example.recipenook.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "users")
public class User {
    @PrimaryKey
    @NonNull
    public String email;

    public String password;
    public String name;

    public User(@NonNull String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }
}