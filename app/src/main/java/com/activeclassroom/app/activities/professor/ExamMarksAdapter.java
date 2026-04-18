package com.activeclassroom.app.activities.professor;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import java.util.List;

public class ExamMarksAdapter extends RecyclerView.Adapter<ExamMarksAdapter.ViewHolder> {

    private List<ExamMarksActivity.ExamMarkRecord> records;
    private Context context;

    public ExamMarksAdapter(List<ExamMarksActivity.ExamMarkRecord> records, Context context) {
        this.records = records;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_exam_marks, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExamMarksActivity.ExamMarkRecord record = records.get(position);

        holder.tvName.setText(record.studentName);
        holder.tvExam.setText(record.examName);
        holder.tvMarks.setText(record.marks + "/" + record.maxMarks);

        int percentage = (record.marks * 100) / record.maxMarks;
        holder.progressBar.setProgress(percentage);
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvExam, tvMarks;
        ProgressBar progressBar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvExam = itemView.findViewById(R.id.tvExam);
            tvMarks = itemView.findViewById(R.id.tvMarks);
            progressBar = itemView.findViewById(R.id.progressBar);
        }
    }
}