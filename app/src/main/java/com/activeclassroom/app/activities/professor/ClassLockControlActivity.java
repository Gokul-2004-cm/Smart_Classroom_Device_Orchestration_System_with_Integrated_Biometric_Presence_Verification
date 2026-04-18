package com.activeclassroom.app.activities.professor;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import com.activeclassroom.app.adapters.ClassLockStudentAdapter;
import com.activeclassroom.app.models.ClassLockStudent;
import com.activeclassroom.app.utils.Constants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClassLockControlActivity extends AppCompatActivity {

    private Button btnStartLock, btnEndLock, btnBack;
    private TextView tvStatus, tvDuration, tvLiveCount;
    private RecyclerView recyclerView;
    private boolean isLocked = false;
    private long sessionStartTime;
    private CountDownTimer durationTimer;
    private List<ClassLockStudent> studentList = new ArrayList<>();
    private ClassLockStudentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_lock_control);

        bindViews();
        setupRecyclerView();
        updateUI();
    }

    private void bindViews() {
        btnStartLock = findViewById(R.id.btnStartLock);
        btnEndLock = findViewById(R.id.btnEndLock);
        btnBack = findViewById(R.id.btnBack);
        tvStatus = findViewById(R.id.tvStatus);
        tvDuration = findViewById(R.id.tvDuration);
        tvLiveCount = findViewById(R.id.tvLiveCount);
        recyclerView = findViewById(R.id.recyclerView);

        btnStartLock.setOnClickListener(v -> {
            Toast.makeText(this, "START LOCK clicked!", Toast.LENGTH_SHORT).show();
            startClassLock();
        });

        btnEndLock.setOnClickListener(v -> endClassLock());
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClassLockStudentAdapter(studentList, (uid, action) -> {
            if ("mark_present".equals(action)) {
                markStudentPresent(uid);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void startClassLock() {
        if (isLocked) {
            Toast.makeText(this, "Already locked!", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionStartTime = System.currentTimeMillis();

        // Create 4 demo students
        createDemoStudents();

        isLocked = true;
        updateUI();
        startDurationTimer();
        Toast.makeText(this, "✅ Class Locked!", Toast.LENGTH_SHORT).show();
    }

    private void createDemoStudents() {
        studentList.clear();

        // Student 1 - RED
        studentList.add(new ClassLockStudent("uid_001", "Student_001", "19BCS001", Constants.STATUS_NOT_JOINED));

        // Student 2 - RED
        studentList.add(new ClassLockStudent("uid_002", "Student_002", "19BCS002", Constants.STATUS_NOT_JOINED));

        // Student 3 - RED
        studentList.add(new ClassLockStudent("uid_003", "Student_003", "19BCS003", Constants.STATUS_NOT_JOINED));

        // Student 4 - GREEN
        studentList.add(new ClassLockStudent("uid_004", "Student_004", "19BCS004", Constants.STATUS_ACTIVE));

        adapter.notifyDataSetChanged();
        updateLiveCount();
    }

    private void updateLiveCount() {
        int green = 0, orange = 0, red = 0;

        for (ClassLockStudent student : studentList) {
            if (Constants.STATUS_ACTIVE.equals(student.status)) {
                green++;
            } else if (Constants.STATUS_EXIT.equals(student.status)) {
                orange++;
            } else {
                red++;
            }
        }

        tvLiveCount.setText("🟢 " + green + " | 🟠 " + orange + " | 🔴 " + red);
    }

    private void startDurationTimer() {
        if (durationTimer != null) durationTimer.cancel();

        durationTimer = new CountDownTimer(Long.MAX_VALUE, 1000) {
            @Override
            public void onTick(long ms) {
                long elapsed = System.currentTimeMillis() - sessionStartTime;
                long totalSec = elapsed / 1000;
                long min = totalSec / 60;
                long sec = totalSec % 60;
                tvDuration.setText(String.format("Duration: %02d:%02d", min, sec));
            }

            @Override
            public void onFinish() {}
        }.start();
    }

    private void endClassLock() {
        new AlertDialog.Builder(this)
                .setTitle("End Class Lock?")
                .setPositiveButton("Yes", (d, w) -> {
                    isLocked = false;
                    if (durationTimer != null) durationTimer.cancel();
                    studentList.clear();
                    adapter.notifyDataSetChanged();
                    updateUI();
                    Toast.makeText(this, "✅ Class Ended", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void markStudentPresent(String uid) {
        for (ClassLockStudent student : studentList) {
            if (student.uid.equals(uid)) {
                student.status = Constants.STATUS_ACTIVE;
                break;
            }
        }
        adapter.notifyDataSetChanged();
        updateLiveCount();
        Toast.makeText(this, "✅ Marked Present", Toast.LENGTH_SHORT).show();
    }

    private void updateUI() {
        if (isLocked) {
            btnStartLock.setVisibility(View.GONE);
            btnEndLock.setVisibility(View.VISIBLE);

            // SET RED BACKGROUND
            tvStatus.setText("🔒 CLASS LOCKED");
            tvStatus.setBackgroundColor(0xFFCC0000);
            tvStatus.setTextColor(0xFFFFFFFF);

            recyclerView.setVisibility(View.VISIBLE);
        } else {
            btnStartLock.setVisibility(View.VISIBLE);
            btnEndLock.setVisibility(View.GONE);

            tvStatus.setText("⏸ CLASS NOT STARTED");
            tvStatus.setBackgroundColor(0xFF1a1a2e);
            tvStatus.setTextColor(0xFFFFFFFF);

            tvDuration.setText("Duration: 00:00");
            tvLiveCount.setText("🟢 0 | 🟠 0 | 🔴 0");
            recyclerView.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (durationTimer != null) durationTimer.cancel();
    }
}