package com.example.inovationsmartattendace;

import androidx.room.Embedded;
import androidx.room.Relation;

public class AttendanceWithUser {
    @Embedded
    public Attendance attendance;

    @Relation(
            parentColumn = "userId",
            entityColumn = "id"
    )
    public User user;
}
