package com.activeclassroom.app.activities.student;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    private List<CourseListActivity.Course> courseList;

    public CourseAdapter(List<CourseListActivity.Course> courseList) {
        this.courseList = courseList;
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        CourseListActivity.Course course = courseList.get(position);
        holder.tvSlot.setText("Slot: " + course.slot);
        holder.tvCourseName.setText(course.courseName);
        holder.tvCourseCode.setText(course.courseCode);
        holder.tvProfessor.setText("👨‍🏫 " + course.professor);
        holder.tvRoom.setText("📍 " + course.room);
    }

    @Override
    public int getItemCount() {
        return courseList.size();
    }

    static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView tvSlot, tvCourseName, tvCourseCode, tvProfessor, tvRoom;

        CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSlot = itemView.findViewById(R.id.tvSlot);
            tvCourseName = itemView.findViewById(R.id.tvCourseName);
            tvCourseCode = itemView.findViewById(R.id.tvCourseCode);
            tvProfessor = itemView.findViewById(R.id.tvProfessor);
            tvRoom = itemView.findViewById(R.id.tvRoom);
        }
    }
}