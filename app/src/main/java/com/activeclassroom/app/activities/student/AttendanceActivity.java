package com.activeclassroom.app.activities.student;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class AttendanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvNoData;
    private FirebaseFirestore db;
    private String studentId;

    // Simple data class
    static class AttendanceItem {
        String courseName, courseCode;
        int present, total;
        float percentage;

        AttendanceItem(String name, String code,
                       int present, int total) {
            this.courseName = name;
            this.courseCode = code;
            this.present    = present;
            this.total      = total;
            this.percentage = total > 0
                    ? (present * 100f / total) : 0;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        db        = FirebaseFirestore.getInstance();
        studentId = FirebaseAuth.getInstance()
                .getCurrentUser().getUid();

        recyclerView = findViewById(R.id.recyclerView);
        progressBar  = findViewById(R.id.progressBar);
        tvNoData     = findViewById(R.id.tvNoData);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this));

        // Back button
        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        loadAttendance();
    }

    private void loadAttendance() {
        progressBar.setVisibility(View.VISIBLE);

        // Load courses first
        db.collection("courses")
                .whereArrayContains(
                        "enrolledStudents", studentId)
                .get()
                .addOnSuccessListener(courseDocs -> {
                    if (courseDocs.isEmpty()) {
                        // Show demo data if no courses
                        showDemoData();
                        return;
                    }

                    List<AttendanceItem> items =
                            new ArrayList<>();
                    int[] remaining = {
                            courseDocs.size()};

                    for (QueryDocumentSnapshot course
                            : courseDocs) {
                        String courseId   = course.getId();
                        String courseName = course
                                .getString("courseName");
                        String courseCode = course
                                .getString("courseCode");

                        // Count attendance for this course
                        db.collection("attendance")
                                .document(courseId)
                                .collection("records")
                                .whereEqualTo(
                                        "studentId", studentId)
                                .get()
                                .addOnSuccessListener(records -> {
                                    int total   = records.size();
                                    int present = 0;
                                    for (QueryDocumentSnapshot r
                                            : records) {
                                        String status =
                                                r.getString("status");
                                        if ("present"
                                                .equals(status)) {
                                            present++;
                                        }
                                    }
                                    items.add(new AttendanceItem(
                                            courseName, courseCode,
                                            present, total));

                                    remaining[0]--;
                                    if (remaining[0] == 0) {
                                        showData(items);
                                    }
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    showDemoData();
                });
    }

    private void showDemoData() {
        // Demo data to show UI while no real data
        List<AttendanceItem> demo = new ArrayList<>();
        demo.add(new AttendanceItem(
                "Data Science", "21CSS303T", 18, 22));
        demo.add(new AttendanceItem(
                "Software Engineering", "21CSC303J",
                20, 22));
        demo.add(new AttendanceItem(
                "Compiler Design", "21CSC304J", 15, 22));
        demo.add(new AttendanceItem(
                "Cloud Computing", "21CSE362T", 10, 22));
        demo.add(new AttendanceItem(
                "NLP", "21CSE356T", 20, 22));
        demo.add(new AttendanceItem(
                "TQM & Reliability", "21MEO104T", 16, 22));
        showData(demo);
    }

    private void showData(List<AttendanceItem> items) {
        progressBar.setVisibility(View.GONE);

        if (items.isEmpty()) {
            tvNoData.setVisibility(View.VISIBLE);
            return;
        }

        // Sort — lowest attendance first (warning)
        items.sort((a, b) ->
                Float.compare(a.percentage, b.percentage));

        // Simple adapter inline
        recyclerView.setAdapter(
                new RecyclerView.Adapter<
                        RecyclerView.ViewHolder>() {

                    @Override
                    public RecyclerView.ViewHolder onCreateViewHolder(
                            android.view.ViewGroup parent,
                            int viewType) {
                        View v = getLayoutInflater().inflate(
                                R.layout.item_attendance,
                                parent, false);
                        return new RecyclerView.ViewHolder(v){};
                    }

                    @Override
                    public void onBindViewHolder(
                            RecyclerView.ViewHolder holder,
                            int position) {
                        AttendanceItem item =
                                items.get(position);
                        View v = holder.itemView;

                        ((TextView) v.findViewById(
                                R.id.tvCourseName))
                                .setText(item.courseName);
                        ((TextView) v.findViewById(
                                R.id.tvCourseCode))
                                .setText(item.courseCode);
                        ((TextView) v.findViewById(
                                R.id.tvAttendance))
                                .setText(item.present
                                        + "/" + item.total
                                        + " classes");

                        String pct = String.format(
                                "%.1f%%", item.percentage);
                        TextView tvPct = v.findViewById(
                                R.id.tvPercentage);
                        tvPct.setText(pct);

                        // Red warning if < 75%
                        if (item.percentage < 75f) {
                            tvPct.setTextColor(
                                    0xFFE53935);
                            v.findViewById(R.id.warningBadge)
                                    .setVisibility(View.VISIBLE);
                        } else {
                            tvPct.setTextColor(
                                    0xFF4CAF50);
                            v.findViewById(R.id.warningBadge)
                                    .setVisibility(View.GONE);
                        }

                        // Progress bar
                        android.widget.ProgressBar pb =
                                v.findViewById(R.id.pbAttendance);
                        pb.setProgress(
                                (int) item.percentage);
                    }

                    @Override
                    public int getItemCount() {
                        return items.size();
                    }
                });
    }
}