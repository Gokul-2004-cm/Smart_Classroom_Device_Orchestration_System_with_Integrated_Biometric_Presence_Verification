package com.activeclassroom.app.activities.professor;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.activeclassroom.app.R;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExamMarksActivity extends AppCompatActivity {

    private Spinner spinnerCourse;
    private EditText etExamName, etMaxMarks;
    private Button btnAddExam, btnBack;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvNoData;
    private FirebaseFirestore db;
    private ExamMarksAdapter adapter;
    private List<ExamMarkRecord> marksList;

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
        setContentView(R.layout.activity_exam_marks);

        db = FirebaseFirestore.getInstance();
        bindViews();
        setupSpinner();
    }

    private void bindViews() {
        spinnerCourse = findViewById(R.id.spinnerCourse);
        etExamName = findViewById(R.id.etExamName);
        etMaxMarks = findViewById(R.id.etMaxMarks);
        btnAddExam = findViewById(R.id.btnAddExam);
        btnBack = findViewById(R.id.btnBack);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvNoData = findViewById(R.id.tvNoData);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        marksList = new ArrayList<>();
        adapter = new ExamMarksAdapter(marksList, this);
        recyclerView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnAddExam.setOnClickListener(v -> addNewExam());
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, courseNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCourse.setAdapter(adapter);

        spinnerCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadMarksForCourse(courseIds[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadMarksForCourse(String courseId) {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvNoData.setVisibility(View.GONE);

        // Simulated data
        marksList.clear();
        marksList.add(new ExamMarkRecord("Student_001", "Unit Test 1", 45, 50));
        marksList.add(new ExamMarkRecord("Student_002", "Unit Test 1", 38, 50));
        marksList.add(new ExamMarkRecord("Student_003", "Unit Test 1", 48, 50));
        marksList.add(new ExamMarkRecord("Student_004", "Unit Test 1", 32, 50));
        marksList.add(new ExamMarkRecord("Student_005", "Unit Test 1", 44, 50));
        marksList.add(new ExamMarkRecord("Student_006", "Unit Test 1", 50, 50));
        marksList.add(new ExamMarkRecord("Student_007", "Unit Test 1", 41, 50));
        marksList.add(new ExamMarkRecord("Student_008", "Unit Test 1", 37, 50));
        marksList.add(new ExamMarkRecord("Student_009", "Unit Test 1", 47, 50));
        marksList.add(new ExamMarkRecord("Student_010", "Unit Test 1", 30, 50));

        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        adapter.notifyDataSetChanged();
    }

    private void addNewExam() {
        String examName = etExamName.getText().toString().trim();
        String maxMarksStr = etMaxMarks.getText().toString().trim();

        if (examName.isEmpty() || maxMarksStr.isEmpty()) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Exam '" + examName + "' created!", Toast.LENGTH_SHORT).show();
        etExamName.setText("");
        etMaxMarks.setText("");
    }

    public static class ExamMarkRecord {
        public String studentName;
        public String examName;
        public int marks;
        public int maxMarks;

        public ExamMarkRecord(String studentName, String examName, int marks, int maxMarks) {
            this.studentName = studentName;
            this.examName = examName;
            this.marks = marks;
            this.maxMarks = maxMarks;
        }
    }
}