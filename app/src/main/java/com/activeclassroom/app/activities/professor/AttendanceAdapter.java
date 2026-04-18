package com.activeclassroom.app.activities.professor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<AttendanceDetailsActivity.AttendanceRecord> records;

    public AttendanceAdapter(List<AttendanceDetailsActivity.AttendanceRecord> records) {
        this.records = records;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AttendanceDetailsActivity.AttendanceRecord record = records.get(position);

        holder.tvName.setText(record.studentName);
        holder.tvRoll.setText(record.rollNo);
        holder.tvPercentage.setText(record.percentage);
        holder.tvAttended.setText(record.attended + "/" + record.total + " classes");

        // Color code: Red if < 75%, Yellow if 75-85%, Green if > 85%
        int percentage = Integer.parseInt(record.percentage.replace("%", ""));
        if (percentage < 75) {
            holder.progressBar.setProgress(percentage);
            holder.progressBar.setProgressTintList(
                    androidx.core.content.res.ResourcesCompat.getColorStateList(
                            holder.itemView.getContext().getResources(),
                            android.R.color.holo_red_light, null));
        } else if (percentage < 85) {
            holder.progressBar.setProgress(percentage);
        } else {
            holder.progressBar.setProgress(percentage);
            holder.progressBar.setProgressTintList(
                    androidx.core.content.res.ResourcesCompat.getColorStateList(
                            holder.itemView.getContext().getResources(),
                            android.R.color.holo_green_light, null));
        }
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRoll, tvPercentage, tvAttended;
        ProgressBar progressBar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRoll = itemView.findViewById(R.id.tvRoll);
            tvPercentage = itemView.findViewById(R.id.tvPercentage);
            tvAttended = itemView.findViewById(R.id.tvAttended);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}