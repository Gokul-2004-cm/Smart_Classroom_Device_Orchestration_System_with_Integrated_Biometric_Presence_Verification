package com.activeclassroom.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();

        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);
        tvRegister  = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setOnClickListener(v -> loginUser());

        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(
                    this, RegisterActivity.class));
        });
    }

    private void loginUser() {
        String email    = etEmail.getText()
                .toString().trim();
        String password = etPassword.getText()
                .toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        mAuth.signInWithEmailAndPassword(
                        email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser()
                            .getUid();
                    // Check role in Firestore
                    db.collection("users")
                            .document(uid)
                            .get()
                            .addOnSuccessListener(doc -> {
                                progressBar.setVisibility(
                                        View.GONE);
                                if (doc.exists()) {
                                    String role = doc
                                            .getString("role");
                                    if ("professor"
                                            .equals(role)) {
                                        startActivity(
                                                new Intent(this,
                                                        com.activeclassroom
                                                                .app.activities
                                                                .professor
                                                                .ProfessorHomeActivity
                                                                .class));
                                    } else {
                                        startActivity(
                                                new Intent(this,
                                                        com.activeclassroom
                                                                .app.activities
                                                                .student
                                                                .StudentHomeActivity
                                                                .class));
                                    }
                                    finish();
                                }
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(
                                        View.GONE);
                                btnLogin.setEnabled(true);
                                Toast.makeText(this,
                                        "Error: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnLogin.setEnabled(true);
                    Toast.makeText(this,
                            "Login failed: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}