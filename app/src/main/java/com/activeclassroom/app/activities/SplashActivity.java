package com.activeclassroom.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            FirebaseUser user = FirebaseAuth
                    .getInstance().getCurrentUser();

            if (user != null) {
                // User logged in — check role
                FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(user.getUid())
                        .get()
                        .addOnSuccessListener(doc -> {
                            if (doc.exists()) {
                                String role = doc
                                        .getString("role");
                                if ("professor"
                                        .equals(role)) {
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
                            } else {
                                goToLogin();
                            }
                            finish();
                        })
                        .addOnFailureListener(e ->
                                goToLogin());
            } else {
                goToLogin();
            }
        }, SPLASH_DELAY);
    }

    private void goToLogin() {
        startActivity(new Intent(
                this, LoginActivity.class));
        finish();
    }
}