package com.activeclassroom.app.activities.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import java.util.ArrayList;
import java.util.List;

public class ExamDetailsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button btnBack;
    private TextView tvExamType;
    private Button btnInternal, btnExternal;
    private List<ExamItem> examList = new ArrayList<>();
    private ExamAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exam_details);

        bindViews();
        loadInternalExams(); // default view
    }

    private void bindViews() {
        recyclerView  = findViewById(R.id.recyclerView);
        btnBack       = findViewById(R.id.btnBack);
        tvExamType    = findViewById(R.id.tvExamType);
        btnInternal   = findViewById(R.id.btnInternal);
        btnExternal   = findViewById(R.id.btnExternal);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExamAdapter(examList);
        recyclerView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        btnInternal.setOnClickListener(v -> {
            setActiveTab(btnInternal, btnExternal);
            tvExamType.setText("Internal Assessment Schedule");
            loadInternalExams();
        });

        btnExternal.setOnClickListener(v -> {
            setActiveTab(btnExternal, btnInternal);
            tvExamType.setText("External Exam Schedule");
            loadExternalExams();
        });
    }

    private void setActiveTab(Button active, Button inactive) {
        active.setBackgroundColor(0xFF1A237E);
        active.setTextColor(0xFFFFFFFF);
        inactive.setBackgroundColor(0xFFE8EAF6);
        inactive.setTextColor(0xFF1A237E);
    }

    private void loadInternalExams() {
        examList.clear();
        // Cycle Test / Internal Assessment data for III CSE-E
        examList.add(new ExamItem("Data Science",               "21CSS303T", "Cycle Test I",  "May 10, 2026", "10:00 AM", "Hall A - 101", "blue"));
        examList.add(new ExamItem("Software Engineering & PM",  "21CSC303J", "Cycle Test I",  "May 11, 2026", "10:00 AM", "Hall A - 102", "blue"));
        examList.add(new ExamItem("Compiler Design",            "21CSC304J", "Cycle Test I",  "May 12, 2026", "10:00 AM", "Hall A - 103", "blue"));
        examList.add(new ExamItem("Cloud Computing",            "21CSE362T", "Cycle Test I",  "May 13, 2026", "10:00 AM", "Hall B - 201", "blue"));
        examList.add(new ExamItem("NLP",                        "21CSE356T", "Cycle Test I",  "May 14, 2026", "10:00 AM", "Hall B - 202", "blue"));
        examList.add(new ExamItem("AR-VR",                      "21CSE353T", "Cycle Test I",  "May 15, 2026", "10:00 AM", "Hall B - 203", "blue"));
        examList.add(new ExamItem("TQM & Reliability",          "21MEO104T", "Cycle Test I",  "May 16, 2026", "10:00 AM", "Hall C - 301", "blue"));
        examList.add(new ExamItem("Employability Skills",       "21PDM302L", "Internal",      "May 17, 2026", "10:00 AM", "Hall C - 302", "blue"));
        examList.add(new ExamItem("Indian Traditional Knowledge","21LEM302T","Internal",      "May 19, 2026", "10:00 AM", "Hall C - 303", "blue"));
        adapter.notifyDataSetChanged();
    }

    private void loadExternalExams() {
        examList.clear();
        // End Semester Exam data
        examList.add(new ExamItem("Data Science",               "21CSS303T", "End Semester", "Nov 10, 2026", "09:00 AM", "Main Hall - F1", "orange"));
        examList.add(new ExamItem("Software Engineering & PM",  "21CSC303J", "End Semester", "Nov 12, 2026", "09:00 AM", "Main Hall - F2", "orange"));
        examList.add(new ExamItem("Compiler Design",            "21CSC304J", "End Semester", "Nov 14, 2026", "09:00 AM", "Main Hall - F3", "orange"));
        examList.add(new ExamItem("Cloud Computing",            "21CSE362T", "End Semester", "Nov 16, 2026", "09:00 AM", "Main Hall - F4", "orange"));
        examList.add(new ExamItem("NLP",                        "21CSE356T", "End Semester", "Nov 18, 2026", "09:00 AM", "Main Hall - F5", "orange"));
        examList.add(new ExamItem("AR-VR",                      "21CSE353T", "End Semester", "Nov 20, 2026", "09:00 AM", "Main Hall - F6", "orange"));
        examList.add(new ExamItem("TQM & Reliability",          "21MEO104T", "End Semester", "Nov 22, 2026", "09:00 AM", "Main Hall - G1", "orange"));
        examList.add(new ExamItem("Employability Skills",       "21PDM302L", "End Semester", "Nov 24, 2026", "09:00 AM", "Main Hall - G2", "orange"));
        examList.add(new ExamItem("Indian Traditional Knowledge","21LEM302T","End Semester", "Nov 26, 2026", "09:00 AM", "Main Hall - G3", "orange"));
        adapter.notifyDataSetChanged();
    }

    // ── Model ──────────────────────────────────────────────
    public static class ExamItem {
        public String subject, code, examType, date, time, hall, color;
        public ExamItem(String subject, String code, String examType,
                        String date, String time, String hall, String color) {
            this.subject  = subject;
            this.code     = code;
            this.examType = examType;
            this.date     = date;
            this.time     = time;
            this.hall     = hall;
            this.color    = color;
        }
    }

    // ── Adapter ────────────────────────────────────────────
    static class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.VH> {
        private final List<ExamItem> list;
        ExamAdapter(List<ExamItem> list) { this.list = list; }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_exam, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int position) {
            ExamItem item = list.get(position);
            h.tvSubject.setText(item.subject);
            h.tvCode.setText(item.code);
            h.tvExamType.setText(item.examType);
            h.tvDate.setText("📅  " + item.date);
            h.tvTime.setText("⏰  " + item.time);
            h.tvHall.setText("📍  " + item.hall);

            // Color the exam type badge
            int badgeColor = item.color.equals("orange") ? 0xFFFF6F00 : 0xFF1565C0;
            h.tvExamType.setBackgroundColor(badgeColor);
        }

        @Override public int getItemCount() { return list.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvSubject, tvCode, tvExamType, tvDate, tvTime, tvHall;
            VH(View v) {
                super(v);
                tvSubject  = v.findViewById(R.id.tvSubject);
                tvCode     = v.findViewById(R.id.tvCode);
                tvExamType = v.findViewById(R.id.tvExamType);
                tvDate     = v.findViewById(R.id.tvDate);
                tvTime     = v.findViewById(R.id.tvTime);
                tvHall     = v.findViewById(R.id.tvHall);
            }
        }
    }
}