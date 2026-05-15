package com.example.inovationsmartattendace;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "attendance")
public class Attendance {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public String barcode;
    public String status;
    public String device;
    public String location;
    public String latitude;
    public String longitude;
    public String courseName;
    public String courseCode;
    public String year;
    public String date;
    public String time;

    public Attendance(int userId, String barcode, String status, String device, String location, String latitude, String longitude, String courseName, String courseCode, String year, String date, String time) {
        this.userId = userId;
        this.barcode = barcode;
        this.status = status;
        this.device = device;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.year = year;
        this.date = date;
        this.time = time;
    }
}
