package com.activeclassroom.app.activities.student;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;

public class CourseListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private Button btnBack;
    private FirebaseFirestore db;
    private CourseAdapter courseAdapter;
    private List<Course> courseList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        db = FirebaseFirestore.getInstance();
        bindViews();
        loadCourses();
    }

    private void bindViews() {
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        courseList = new ArrayList<>();
        courseAdapter = new CourseAdapter(courseList);
        recyclerView.setAdapter(courseAdapter);

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadCourses() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);

        // Hardcoded courses for Batch 1 - III CSE-E
        List<Course> courses = new ArrayList<>();
        courses.add(new Course("A", "21CSS303T", "Data Science", "Dr. L.Josephine Usha", "Room 321"));
        courses.add(new Course("B", "21CSC303J", "Software Engineering & PM", "Dr.J Paul Rajasingh", "Room 321"));
        courses.add(new Course("C", "21CSC304J", "Compiler Design", "Dr.S.Sivakumar", "Room 321"));
        courses.add(new Course("D1", "21CSE362T", "Cloud Computing", "Dr.P Senthilkumar", "Room 321"));
        courses.add(new Course("E1", "21CSE356T", "NLP", "Dr.P.Mani", "Room 321"));
        courses.add(new Course("E2", "21CSE353T", "AR-VR", "Dr.Muthukumar", "Room 321"));
        courses.add(new Course("F", "21MEO104T", "TQM & Reliability", "Dr. Harish S", "Room 321"));
        courses.add(new Course("CDC", "21PDM302L", "Employability Skills", "Dr. Rajesh Bojan", "Room 321"));
        courses.add(new Course("ITK", "21LEM302T", "Indian Traditional Knowledge", "Mrs.Logini", "Room 321"));

        // Update UI
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        courseList.addAll(courses);
        courseAdapter.notifyDataSetChanged();
    }

    // Course Model Class
    public static class Course {
        public String slot;
        public String courseCode;
        public String courseName;
        public String professor;
        public String room;

        public Course(String slot, String courseCode, String courseName, String professor, String room) {
            this.slot = slot;
            this.courseCode = courseCode;
            this.courseName = courseName;
            this.professor = professor;
            this.room = room;
        }
    }
}