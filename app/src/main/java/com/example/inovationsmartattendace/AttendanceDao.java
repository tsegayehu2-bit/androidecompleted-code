package com.example.inovationsmartattendace;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface AttendanceDao {
    @Insert
    void insert(Attendance attendance);

    @Transaction
    @Query("SELECT * FROM attendance")
    List<AttendanceWithUser> getAllAttendance();

    @Transaction
    @Query("SELECT * FROM attendance WHERE userId = :uId")
    List<AttendanceWithUser> getAttendanceForUser(int uId);

    @Query("SELECT * FROM attendance WHERE userId = :uId AND date = :date LIMIT 1")
    Attendance getAttendanceForUserToday(int uId, String date);
}
