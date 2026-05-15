package com.example.inovationsmartattendace;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String universityId;
    public String email;
    public String phone;
    public String department;
    public String gender;
    public String role; // student, admin, teacher, staff
    public String year; // 1st, 2nd, 3rd, 4th, 5th
    public String barcode;
    public String status;

    public User(String name, String universityId, String email, String phone, String department, String gender, String role, String year, String barcode, String status) {
        this.name = name;
        this.universityId = universityId;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.gender = gender;
        this.role = role;
        this.year = year;
        this.barcode = barcode;
        this.status = status;
    }
}
