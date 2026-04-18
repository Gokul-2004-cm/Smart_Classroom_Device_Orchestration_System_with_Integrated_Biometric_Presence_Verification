package com.activeclassroom.app.activities.student;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.activeclassroom.app.R;
import com.activeclassroom.app.activities.LoginActivity;
import com.activeclassroom.app.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentHomeActivity extends AppCompatActivity {

    private TextView tvWelcome, tvName, tvRollNo, tvDept;
    private CardView cardAttendance, cardProfile, cardCourses, cardExams,
            cardClassLock, cardLiveAttendance;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvWelcome = findViewById(R.id.tvWelcome);
        tvName = findViewById(R.id.tvName);
        tvRollNo = findViewById(R.id.tvRollNo);
        tvDept = findViewById(R.id.tvDept);

        cardAttendance = findViewById(R.id.cardAttendance);
        cardProfile = findViewById(R.id.cardProfile);
        cardCourses = findViewById(R.id.cardCourses);
        cardExams = findViewById(R.id.cardExams);
        cardClassLock = findViewById(R.id.cardClassLock);
        cardLiveAttendance = findViewById(R.id.cardLiveAttendance);

        loadUserData();
        setupCardClicks();
    }

    private void loadUserData() {
        String uid = mAuth.getCurrentUser().getUid();
        db.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString(Constants.FIELD_NAME);
                        String rollNo = doc.getString(Constants.FIELD_ROLL_NO);
                        String dept = doc.getString("dept");
                        String sem = doc.getString("semester");

                        tvWelcome.setText("Welcome back,");
                        tvName.setText(name != null ? name : "Student");
                        tvRollNo.setText(rollNo != null ? rollNo : "");
                        tvDept.setText((dept != null ? dept : "") +
                                " | Sem " + (sem != null ? sem : ""));
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load data",
                                Toast.LENGTH_SHORT).show());
    }

    private void setupCardClicks() {
        cardAttendance.setOnClickListener(v ->
                startActivity(new Intent(this, AttendanceActivity.class)));

        cardProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        cardCourses.setOnClickListener(v ->
                startActivity(new Intent(this, CourseListActivity.class)));

        cardExams.setOnClickListener(v ->
                startActivity(new Intent(this, ExamDetailsActivity.class)));

        // ──── CLASS LOCK BUTTON - DEMO MODE ────────────────────
        cardClassLock.setOnClickListener(v -> {
            Toast.makeText(this, "✅ Opening Class Lock...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, ClassLockActivity.class));
        });

        // ──── ATTENDANCE MARKER BUTTON - DEMO MODE ──────────────
        cardLiveAttendance.setOnClickListener(v -> {
            Toast.makeText(this, "✅ Opening Attendance Marker...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, AttendanceMarkerActivity.class));
        });

        // Logout button
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}