package com.activeclassroom.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail,
            etPassword, etRollNo;
    private RadioGroup rgRole;
    private RadioButton rbStudent, rbProfessor;
    private Button btnRegister;
    private TextView tvLogin;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();

        etName      = findViewById(R.id.etName);
        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        etRollNo    = findViewById(R.id.etRollNo);
        rgRole      = findViewById(R.id.rgRole);
        rbStudent   = findViewById(R.id.rbStudent);
        rbProfessor = findViewById(R.id.rbProfessor);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin     = findViewById(R.id.tvLogin);
        progressBar = findViewById(R.id.progressBar);

        // Show/hide roll no based on role
        rgRole.setOnCheckedChangeListener(
                (group, checkedId) -> {
                    if (checkedId == R.id.rbStudent) {
                        etRollNo.setVisibility(View.VISIBLE);
                    } else {
                        etRollNo.setVisibility(View.GONE);
                    }
                });

        btnRegister.setOnClickListener(
                v -> registerUser());

        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(
                    this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name     = etName.getText()
                .toString().trim();
        String email    = etEmail.getText()
                .toString().trim();
        String password = etPassword.getText()
                .toString().trim();
        String rollNo   = etRollNo.getText()
                .toString().trim();

        // Determine role
        String role = rbProfessor.isChecked()
                ? "professor" : "student";

        // Validation
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email required");
            return;
        }
        if (TextUtils.isEmpty(password)
                || password.length() < 6) {
            etPassword.setError(
                    "Password min 6 characters");
            return;
        }
        if ("student".equals(role)
                && TextUtils.isEmpty(rollNo)) {
            etRollNo.setError("Roll No required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        // Create Firebase Auth user
        mAuth.createUserWithEmailAndPassword(
                        email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser()
                            .getUid();

                    // Save user data to Firestore
                    Map<String, Object> userData =
                            new HashMap<>();
                    userData.put("uid",   uid);
                    userData.put("name",  name);
                    userData.put("email", email);
                    userData.put("role",  role);
                    userData.put("dept",  "CSE");
                    userData.put("batch", "Batch 1");
                    userData.put("semester", "III");

                    if ("student".equals(role)) {
                        userData.put("rollNo", rollNo);
                        userData.put("section", "E");
                    }

                    db.collection("users")
                            .document(uid)
                            .set(userData)
                            .addOnSuccessListener(v -> {
                                progressBar.setVisibility(
                                        View.GONE);
                                Toast.makeText(this,
                                        "Registration successful!",
                                        Toast.LENGTH_SHORT).show();

                                // Go to correct home
                                if ("professor".equals(role)) {
                                    startActivity(new Intent(
                                            this,
                                            com.activeclassroom.app
                                                    .activities.professor
                                                    .ProfessorHomeActivity
                                                    .class));
                                } else {
                                    startActivity(new Intent(
                                            this,
                                            com.activeclassroom.app
                                                    .activities.student
                                                    .StudentHomeActivity
                                                    .class));
                                }
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(
                                        View.GONE);
                                btnRegister.setEnabled(true);
                                Toast.makeText(this,
                                        "Error: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnRegister.setEnabled(true);
                    Toast.makeText(this,
                            "Registration failed: "
                                    + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}