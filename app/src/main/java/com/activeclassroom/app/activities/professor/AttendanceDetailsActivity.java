package com.activeclassroom.app.activities.professor;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceDetailsActivity extends AppCompatActivity {

    private Spinner spinnerCourse;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private Button btnBack;
    private TextView tvNoData;
    private FirebaseFirestore db;
    private AttendanceAdapter attendanceAdapter;
    private List<AttendanceRecord> attendanceList;

    // Hardcoded courses for III CSE-E
    private String[] courseNames = {
            "Data Science", "Software Engineering", "Compiler Design",
            "Cloud Computing", "NLP", "AR-VR", "TQM", "Employability", "ITK"
    };
    private String[] courseIds = {
            "21CSS303T", "21CSC303J", "21CSC304J",
            "21CSE362T", "21CSE356T", "21CSE353T", "21MEO104T", "21PDM302L", "21LEM302T"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_details);

        db = FirebaseFirestore.getInstance();
        bindViews();
        setupSpinner();
    }

    private void bindViews() {
        spinnerCourse = findViewById(R.id.spinnerCourse);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
        tvNoData = findViewById(R.id.tvNoData);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        attendanceList = new ArrayList<>();
        attendanceAdapter = new AttendanceAdapter(attendanceList);
        recyclerView.setAdapter(attendanceAdapter);

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, courseNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(adapter);

        spinnerCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadAttendanceForCourse(courseIds[position], courseNames[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadAttendanceForCourse(String courseId, String courseName) {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvNoData.setVisibility(View.GONE);

        // Simulated data - in production, fetch from Firestore
        attendanceList.clear();
        attendanceList.add(new AttendanceRecord("Student_001", "85%", "RA2311003050001", 17, 20));
        attendanceList.add(new AttendanceRecord("Student_002", "78%", "RA2311003050002", 15, 20));
        attendanceList.add(new AttendanceRecord("Student_003", "92%", "RA2311003050003", 18, 20));
        attendanceList.add(new AttendanceRecord("Student_004", "70%", "RA2311003050004", 14, 20));
        attendanceList.add(new AttendanceRecord("Student_005", "88%", "RA2311003050005", 17, 20));
        attendanceList.add(new AttendanceRecord("Student_006", "95%", "RA2311003050006", 19, 20));
        attendanceList.add(new AttendanceRecord("Student_007", "82%", "RA2311003050007", 16, 20));
        attendanceList.add(new AttendanceRecord("Student_008", "75%", "RA2311003050008", 15, 20));
        attendanceList.add(new AttendanceRecord("Student_009", "90%", "RA2311003050009", 18, 20));
        attendanceList.add(new AttendanceRecord("Student_010", "68%", "RA2311003050010", 13, 20));

        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        attendanceAdapter.notifyDataSetChanged();
    }

    // Attendance Record Model
    public static class AttendanceRecord {
        public String studentName;
        public String percentage;
        public String rollNo;
        public int attended;
        public int total;

        public AttendanceRecord(String studentName, String percentage, String rollNo, int attended, int total) {
            this.studentName = studentName;
            this.percentage = percentage;
            this.rollNo = rollNo;
            this.attended = attended;
            this.total = total;
        }
    }
}