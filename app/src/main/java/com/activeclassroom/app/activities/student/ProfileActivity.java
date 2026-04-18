package com.activeclassroom.app.activities.student;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    // UI References
    private TextView tvName, tvEmail, tvRollNo, tvDept, tvBatch, tvSemester, tvSection, tvRole;
    private ImageView ivAvatar;
    private Button btnEdit, btnBack;
    private ProgressBar progressBar;
    private LinearLayout layoutContent;

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String uid;

    // Current user data (to prefill edit dialog)
    private String currentName, currentDept, currentBatch, currentSemester, currentSection, currentRollNo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        uid = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        bindViews();
        loadProfile();
    }

    private void bindViews() {
        tvName      = findViewById(R.id.tvName);
        tvEmail     = findViewById(R.id.tvEmail);
        tvRollNo    = findViewById(R.id.tvRollNo);
        tvDept      = findViewById(R.id.tvDept);
        tvBatch     = findViewById(R.id.tvBatch);
        tvSemester  = findViewById(R.id.tvSemester);
        tvSection   = findViewById(R.id.tvSection);
        tvRole      = findViewById(R.id.tvRole);
        ivAvatar    = findViewById(R.id.ivAvatar);
        btnEdit     = findViewById(R.id.btnEdit);
        btnBack     = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
        layoutContent = findViewById(R.id.layoutContent);

        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> showEditDialog());
    }

    private void loadProfile() {
        if (uid == null) {
            Toast.makeText(this, "Not logged in!", Toast.LENGTH_SHORT).show();
            finish();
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
                        currentName     = doc.getString("name");
                        String email    = doc.getString("email");
                        currentRollNo   = doc.getString("rollNo");
                        currentDept     = doc.getString("dept");
                        currentBatch    = doc.getString("batch");
                        currentSemester = doc.getString("semester");
                        currentSection  = doc.getString("section");
                        String role     = doc.getString("role");

                        tvName.setText(currentName != null ? currentName : "—");
                        tvEmail.setText(email != null ? email : "—");
                        tvRollNo.setText(currentRollNo != null ? currentRollNo : "—");
                        tvDept.setText(currentDept != null ? currentDept : "—");
                        tvBatch.setText(currentBatch != null ? currentBatch : "—");
                        tvSemester.setText(currentSemester != null ? currentSemester : "—");
                        tvSection.setText(currentSection != null ? currentSection : "—");
                        tvRole.setText(role != null ? role.toUpperCase() : "STUDENT");

                        // Set avatar letter
                        if (currentName != null && !currentName.isEmpty()) {
                            // We'll just use the first letter logic in the XML drawable
                            // For now, hide imageView and show a text-based avatar
                            ivAvatar.setVisibility(View.GONE);
                            TextView tvAvatarLetter = findViewById(R.id.tvAvatarLetter);
                            if (tvAvatarLetter != null) {
                                tvAvatarLetter.setVisibility(View.VISIBLE);
                                tvAvatarLetter.setText(String.valueOf(currentName.charAt(0)).toUpperCase());
                            }
                        }
                    } else {
                        Toast.makeText(this, "Profile not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Failed to load: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profile");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);

        EditText etName     = dialogView.findViewById(R.id.etEditName);
        EditText etDept     = dialogView.findViewById(R.id.etEditDept);
        EditText etBatch    = dialogView.findViewById(R.id.etEditBatch);
        EditText etSemester = dialogView.findViewById(R.id.etEditSemester);
        EditText etSection  = dialogView.findViewById(R.id.etEditSection);
        EditText etRollNo   = dialogView.findViewById(R.id.etEditRollNo);

        // Prefill current values
        etName.setText(currentName);
        etDept.setText(currentDept);
        etBatch.setText(currentBatch);
        etSemester.setText(currentSemester);
        etSection.setText(currentSection);
        etRollNo.setText(currentRollNo);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName     = etName.getText().toString().trim();
            String newDept     = etDept.getText().toString().trim();
            String newBatch    = etBatch.getText().toString().trim();
            String newSemester = etSemester.getText().toString().trim();
            String newSection  = etSection.getText().toString().trim();
            String newRollNo   = etRollNo.getText().toString().trim();

            if (TextUtils.isEmpty(newName)) {
                Toast.makeText(this, "Name cannot be empty!", Toast.LENGTH_SHORT).show();
                return;
            }

            saveProfile(newName, newDept, newBatch, newSemester, newSection, newRollNo);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void saveProfile(String name, String dept, String batch,
                             String semester, String section, String rollNo) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("dept", dept);
        updates.put("batch", batch);
        updates.put("semester", semester);
        updates.put("section", section);
        updates.put("rollNo", rollNo);

        progressBar.setVisibility(View.VISIBLE);

        db.collection("users").document(uid)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
                    loadProfile(); // Reload to reflect changes
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}