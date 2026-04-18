package com.activeclassroom.app.activities.professor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;
import com.activeclassroom.app.activities.professor.ClassLockControlActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.activeclassroom.app.activities.professor.AttendanceActivity;
public class ProfessorHomeActivity extends AppCompatActivity {

    private TextView tvName, tvDept, tvWelcome;
    private Button btnLogout;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Dashboard Buttons
    private androidx.cardview.widget.CardView
            cardAttendance, cardTimetable, cardExamMarks,
            cardProfile, cardClassLock, cardManualLive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_professor_home);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        bindViews();
        loadProfessorData();
    }

    private void bindViews() {
        tvName = findViewById(R.id.tvName);
        tvDept = findViewById(R.id.tvDept);
        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);

        cardAttendance = findViewById(R.id.cardAttendance);
        cardTimetable = findViewById(R.id.cardTimetable);
        cardExamMarks = findViewById(R.id.cardExamMarks);
        cardProfile = findViewById(R.id.cardProfile);
        cardClassLock = findViewById(R.id.cardClassLock);
        cardManualLive = findViewById(R.id.cardManualLive);

        btnLogout.setOnClickListener(v -> logout());

        cardAttendance.setOnClickListener(v -> startActivity(new Intent(this, AttendanceDetailsActivity.class)));
        cardTimetable.setOnClickListener(v -> startActivity(new Intent(this, TimetableActivity.class)));
        cardExamMarks.setOnClickListener(v -> startActivity(new Intent(this, ExamMarksActivity.class)));
        cardProfile.setOnClickListener(v -> startActivity(new Intent(this, ProfessorProfileActivity.class)));
        cardClassLock.setOnClickListener(v -> startActivity(new Intent(this, ClassLockControlActivity.class)));
        cardManualLive.setOnClickListener(v -> startActivity(new Intent(this, AttendanceActivity.class)));
    }

    private void loadProfessorData() {
        String uid = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        if (uid != null) {
            db.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String name = doc.getString("name");
                            String dept = doc.getString("dept");

                            tvWelcome.setText("Welcome back,");
                            tvName.setText(name != null ? name : "Professor");
                            tvDept.setText(dept != null ? dept : "Department");
                        }
                    });
        }
    }

    private void logout() {
        mAuth.signOut();
        startActivity(new Intent(this, com.activeclassroom.app.activities.LoginActivity.class));
        finish();
    }
}