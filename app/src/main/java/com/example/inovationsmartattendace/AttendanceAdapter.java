package com.example.inovationsmartattendace;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<AttendanceWithUser> attendanceList;

    public AttendanceAdapter(List<AttendanceWithUser> attendanceList) {
        this.attendanceList = attendanceList;
    }

    public void updateList(List<AttendanceWithUser> newList) {
        this.attendanceList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceWithUser item = attendanceList.get(position);
        
        User user = item.user;
        Attendance att = item.attendance;

        if (user == null || att == null) return;

        String day = "";
        String month = "";
        String yearStr = "";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(att.date);
            if (date != null) {
                day = new SimpleDateFormat("EEEE", Locale.getDefault()).format(date);
                month = new SimpleDateFormat("MMMM", Locale.getDefault()).format(date);
                yearStr = new SimpleDateFormat("yyyy", Locale.getDefault()).format(date);
            }
        } catch (Exception ignored) {}

        holder.tvTitle.setText("✅ ATTENDANCE MARKED!");
        
        StringBuilder details = new StringBuilder();
        details.append("Full Name: ").append(user.name).append("\n");
        details.append("ID: ").append(user.universityId).append("\n");
        details.append("Department: ").append(user.department).append("\n");
        details.append("Phone Number: ").append(user.phone).append("\n");
        details.append("Role: ").append(user.role).append("\n");
        details.append("Year: ").append(user.year).append("\n");
        details.append("Course Name: ").append(att.courseName).append("\n");
        details.append("Course Code: ").append(att.courseCode != null ? att.courseCode : "N/A").append("\n");
        details.append("Lecturer: Assigned\n");
        details.append("Day: ").append(day).append("\n");
        details.append("Month: ").append(month).append("\n");
        details.append("Year: ").append(yearStr).append("\n");
        details.append("Time: ").append(att.time).append("\n");
        details.append("Location: ").append(att.location).append("\n");
        details.append("Longitude: ").append(att.longitude).append("\n");
        details.append("Latitude: ").append(att.latitude).append("\n");
        details.append("Specific Location Name: ").append(att.location);

        holder.tvDetails.setText(details.toString());
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDetails = itemView.findViewById(R.id.tvDetails);
        }
    }
}
