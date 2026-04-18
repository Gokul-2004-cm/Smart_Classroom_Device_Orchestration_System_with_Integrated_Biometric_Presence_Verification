package com.activeclassroom.app.activities.professor;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import com.activeclassroom.app.models.StudentAttendanceRecord;
import java.util.ArrayList;
import java.util.List;

public class AttendanceActivity extends AppCompatActivity {

    private Button btnStartAttendance, btnStopAttendance, btnBack;
    private TextView tvStatus, tvLiveCount;
    private RecyclerView recyclerView;
    private AttendanceListAdapter adapter;
    private List<StudentAttendanceRecord> studentList = new ArrayList<>();
    private boolean isActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        btnStartAttendance = findViewById(R.id.btnStartAttendance);
        btnStopAttendance = findViewById(R.id.btnStopAttendance);
        btnBack = findViewById(R.id.btnBack);
        tvStatus = findViewById(R.id.tvStatus);
        tvLiveCount = findViewById(R.id.tvLiveCount);
        recyclerView = findViewById(R.id.recyclerView);

        setupRecyclerView();

        btnStartAttendance.setOnClickListener(v -> startAttendance());
        btnStopAttendance.setOnClickListener(v -> stopAttendance());
        btnBack.setOnClickListener(v -> finish());

        updateUI();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceListAdapter(studentList, (uid, action) -> {
            updateStudentStatus(uid, action);
        });
        recyclerView.setAdapter(adapter);
    }

    private void startAttendance() {
        isActive = true;
        studentList.clear();

        // Add 9 demo students
        for (int i = 1; i <= 9; i++) {
            studentList.add(new StudentAttendanceRecord(
                    "uid_00" + i,
                    "Student_00" + i,
                    "19BCS00" + i,
                    "pending",
                    null,
                    null
            ));
        }

        adapter.notifyDataSetChanged();
        updateUI();
        updateLiveCount();
        Toast.makeText(this, "✅ Attendance Started!", Toast.LENGTH_SHORT).show();
    }

    private void updateStudentStatus(String uid, String action) {
        for (StudentAttendanceRecord record : studentList) {
            if (record.uid.equals(uid)) {
                record.attendance = action;
                break;
            }
        }
        adapter.notifyDataSetChanged();
        updateLiveCount();
    }

    private void updateLiveCount() {
        int present = 0, absent = 0, pending = 0;
        for (StudentAttendanceRecord record : studentList) {
            if ("present".equals(record.attendance)) present++;
            else if ("absent".equals(record.attendance)) absent++;
            else pending++;
        }
        tvLiveCount.setText("✔ " + present + " | ❌ " + absent + " | ⚠️ " + pending);
    }

    private void stopAttendance() {
        isActive = false;
        studentList.clear();
        adapter.notifyDataSetChanged();
        updateUI();
        Toast.makeText(this, "✅ Attendance Stopped!", Toast.LENGTH_SHORT).show();
    }

    private void updateUI() {
        if (isActive) {
            btnStartAttendance.setVisibility(View.GONE);
            btnStopAttendance.setVisibility(View.VISIBLE);
            tvStatus.setText("✔ ATTENDANCE ACTIVE");
        } else {
            btnStartAttendance.setVisibility(View.VISIBLE);
            btnStopAttendance.setVisibility(View.GONE);
            tvStatus.setText("⏸ ATTENDANCE NOT STARTED");
            tvLiveCount.setText("✔ 0 | ❌ 0 | ⚠️ 0");
        }
    }

    // ── Adapter for RecyclerView ───────────────────────────────
    private static class AttendanceListAdapter
            extends RecyclerView.Adapter<AttendanceListAdapter.ViewHolder> {

        private final List<StudentAttendanceRecord> records;
        private final OnActionListener listener;

        interface OnActionListener {
            void onAction(String uid, String action);
        }

        AttendanceListAdapter(List<StudentAttendanceRecord> records, OnActionListener listener) {
            this.records = records;
            this.listener = listener;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_student_attendance, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            StudentAttendanceRecord rec = records.get(position);
            holder.tvName.setText(rec.name);
            holder.tvRoll.setText("Roll: " + rec.roll);

            if ("present".equals(rec.attendance)) {
                holder.tvStatus.setText("✅ PRESENT");
                holder.tvStatus.setTextColor(android.graphics.Color.GREEN);
                holder.btnPresent.setVisibility(View.GONE);
            } else if ("absent".equals(rec.attendance)) {
                holder.tvStatus.setText("❌ ABSENT");
                holder.tvStatus.setTextColor(android.graphics.Color.RED);
                holder.btnPresent.setVisibility(View.VISIBLE);
            } else {
                holder.tvStatus.setText("⚠️ PENDING");
                holder.tvStatus.setTextColor(android.graphics.Color.YELLOW);
                holder.btnPresent.setVisibility(View.VISIBLE);
            }

            holder.btnPresent.setOnClickListener(v -> listener.onAction(rec.uid, "present"));
        }

        @Override
        public int getItemCount() {
            return records.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvRoll, tvStatus;
            Button btnPresent;

            ViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvRoll = itemView.findViewById(R.id.tvRoll);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                btnPresent = itemView.findViewById(R.id.btnMarkPresent);
            }
        }
    }
}