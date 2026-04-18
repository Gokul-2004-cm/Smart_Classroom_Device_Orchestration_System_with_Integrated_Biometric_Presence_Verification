package com.activeclassroom.app.activities.professor;

import android.widget.LinearLayout;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ProfessorProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvDept, tvPhone;
    private Button btnEdit, btnBack;
    private ProgressBar progressBar;
    private LinearLayout layoutContent;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String uid;
    private String currentName, currentDept, currentPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_professor_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uid = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        bindViews();
        loadProfile();
    }

    private void bindViews() {
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvDept = findViewById(R.id.tvDept);
        tvPhone = findViewById(R.id.tvPhone);
        btnEdit = findViewById(R.id.btnEdit);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        layoutContent = findViewById(R.id.layoutContent);

        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> showEditDialog());
    }

    private void loadProfile() {
        if (uid == null) {
            tvName.setText("Not logged in");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        layoutContent.setVisibility(View.GONE);

        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    progressBar.setVisibility(View.GONE);
                    layoutContent.setVisibility(View.VISIBLE);

                    if (doc.exists()) {
                        currentName = doc.getString("name");
                        String email = doc.getString("email");
                        currentDept = doc.getString("dept");
                        currentPhone = doc.getString("phone");

                        tvName.setText(currentName != null ? currentName : "—");
                        tvEmail.setText(email != null ? email : "—");
                        tvDept.setText(currentDept != null ? currentDept : "—");
                        tvPhone.setText(currentPhone != null ? currentPhone : "—");
                    }
                });
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profile");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_professor_profile, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etEditName);
        EditText etDept = dialogView.findViewById(R.id.etEditDept);
        EditText etPhone = dialogView.findViewById(R.id.etEditPhone);

        etName.setText(currentName);
        etDept.setText(currentDept);
        etPhone.setText(currentPhone);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = etName.getText().toString().trim();
            String newDept = etDept.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();

            if (TextUtils.isEmpty(newName)) {
                tvName.setText("Name cannot be empty");
                return;
            }

            saveProfile(newName, newDept, newPhone);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void saveProfile(String name, String dept, String phone) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("dept", dept);
        updates.put("phone", phone);

        progressBar.setVisibility(View.VISIBLE);

        db.collection("users").document(uid)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    loadProfile();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    tvName.setText("Error: " + e.getMessage());
                });
    }
}