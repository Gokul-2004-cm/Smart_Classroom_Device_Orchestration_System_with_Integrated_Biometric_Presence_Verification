package com.activeclassroom.app.activities.student;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.activeclassroom.app.R;
import com.activeclassroom.app.utils.FaceRecognitionHelper;
import com.activeclassroom.app.utils.WiFiHelper;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LiveAttendanceActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 100;
    private EditText etCode;
    private Button btnStartScan, btnBack;
    private PreviewView previewView;
    private ProgressBar progressBar;
    private TextView tvStatus;
    private ImageAnalysis imageAnalysis;
    private FaceRecognitionHelper faceHelper;
    private WiFiHelper wifiHelper;
    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;
    private FirebaseFirestore db;
    private String currentStudentId;
    private String sessionId;
    private boolean isScanning = false;

    private Bitmap lastCapturedBitmap = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_attendance);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference();
        db = FirebaseFirestore.getInstance();
        currentStudentId = mAuth.getCurrentUser() != null
                ? mAuth.getCurrentUser().getUid() : null;

        // Get sessionId from intent
        sessionId = getIntent().getStringExtra("sessionId");

        bindViews();
        initializeHelpers();

        // IMPORTANT: Run all 6 checks BEFORE showing camera
        runPreAttendanceChecks();
        checkCameraPermission();
    }

    private void bindViews() {
        etCode = findViewById(R.id.etCode);
        btnStartScan = findViewById(R.id.btnStartScan);
        btnBack = findViewById(R.id.btnBack);
        previewView = findViewById(R.id.previewView);
        progressBar = findViewById(R.id.progressBar);
        tvStatus = findViewById(R.id.tvStatus);

        btnStartScan.setOnClickListener(v -> startAttendanceScan());
        btnBack.setOnClickListener(v -> finish());
        progressBar.setVisibility(View.GONE);
    }

    private void initializeHelpers() {
        faceHelper = new FaceRecognitionHelper(this);
        wifiHelper = new WiFiHelper(this);
    }

    // ═══════════════════════════════════════════════════════════
    // ──── 6 CRITICAL VALIDATION CHECKS (IN ORDER) ─────────────
    // ═══════════════════════════════════════════════════════════

    private void runPreAttendanceChecks() {
        if (sessionId == null) {
            showStatus("❌ No active session found", false);
            btnStartScan.setEnabled(false);
            return;
        }

        // CHECK 1: Is student allowed to attend?
        check1_AllowedToAttend();
    }

    // ────────────────────────────────────────────────────────────
    // CHECK 1: allowedToAttend = true?
    // ────────────────────────────────────────────────────────────
    private void check1_AllowedToAttend() {
        if (sessionId == null || currentStudentId == null) return;

        dbRef.child("class_lock").child(sessionId)
                .child("students").child(currentStudentId)
                .child("allowedToAttend")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        Boolean allowed = snapshot.getValue(Boolean.class);

                        if (allowed == null || !allowed) {
                            showStatus(
                                    "❌ Professor didn't allow your attendance",
                                    false);
                            btnStartScan.setEnabled(false);
                            showResultDialog("Not Allowed",
                                    "Professor didn't allow your attendance for this class.");
                            return;
                        }

                        // ✅ CHECK 1 PASSED → Go to CHECK 2
                        check2_WindowNotExpired();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        showStatus("❌ Database error: " + error.getMessage(), false);
                    }
                });
    }

    // ────────────────────────────────────────────────────────────
    // CHECK 2: Attendance window not expired?
    // ────────────────────────────────────────────────────────────
    private void check2_WindowNotExpired() {
        dbRef.child("active_session").child("current")
                .child("attendanceWindowEnd")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        Long windowEnd = snapshot.getValue(Long.class);

                        if (windowEnd == null) {
                            showStatus("❌ No attendance window found", false);
                            btnStartScan.setEnabled(false);
                            return;
                        }

                        long now = System.currentTimeMillis();
                        if (now > windowEnd) {
                            showStatus("❌ Attendance window has closed", false);
                            btnStartScan.setEnabled(false);
                            showResultDialog("Window Closed",
                                    "The 5-minute attendance window has expired.");
                            return;
                        }

                        // ✅ CHECK 2 PASSED → Show ready message
                        showStatus("✅ Ready to mark attendance. Enter code and scan face.",
                                true);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        showStatus("❌ Error checking window: " + error.getMessage(), false);
                    }
                });
    }

    // ═══════════════════════════════════════════════════════════
    // ────── SCAN BUTTON CLICKED ───────────────────────────────
    // ═══════════════════════════════════════════════════════════

    private void startAttendanceScan() {
        String code = etCode.getText().toString().trim();

        // Validate code format
        if (code.isEmpty()) {
            showStatus("❌ Please enter the code!", false);
            return;
        }

        if (!isValidCode(code)) {
            showStatus("❌ Invalid code! Must be 6 digits.", false);
            return;
        }

        // CHECK 3: WiFi SSID+BSSID matches professor?
        check3_WiFiFencing(code);
    }

    // ────────────────────────────────────────────────────────────
    // CHECK 3: WiFi SSID+BSSID matches professor's?
    // ────────────────────────────────────────────────────────────
    private void check3_WiFiFencing(String code) {
        dbRef.child("active_session").child("current")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String profSSID = snapshot.child("professorSSID")
                                .getValue(String.class);
                        String profBSSID = snapshot.child("professorBSSID")
                                .getValue(String.class);

                        // For EMULATOR: Use DEMO mode (always passes)
                        // For PHYSICAL DEVICE: Use real WiFi check
                        boolean wifiValid = wifiHelper
                                .isConnectedToProfessorHotspotDEMO();
                        // UNCOMMENT for real device:
                        // boolean wifiValid = wifiHelper
                        //     .validateWithProfessor(profSSID, profBSSID);

                        if (!wifiValid) {
                            showStatus(
                                    "❌ Not on professor's WiFi! Proxy attempt recorded.",
                                    false);
                            logProxyAttempt();
                            return;
                        }

                        // ✅ CHECK 3 PASSED → Go to CHECK 4
                        check4_CodeValidation(code);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        showStatus("❌ WiFi check failed: " + error.getMessage(), false);
                    }
                });
    }

    // ───────────────────────────��────────────────────────────────
    // CHECK 4: Entered code matches Firebase code?
    // ────────────────────────────────────────────────────────────
    private void check4_CodeValidation(String enteredCode) {
        dbRef.child("active_session").child("current")
                .child("liveCode")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        String firebaseCode = snapshot.getValue(String.class);

                        if (firebaseCode == null
                                || firebaseCode.isEmpty()) {
                            showStatus("❌ No code generated yet", false);
                            return;
                        }

                        if (!enteredCode.equals(firebaseCode)) {
                            showStatus("❌ Wrong code! Try again.", false);
                            return;
                        }

                        // ✅ CHECK 4 PASSED → Start face scan
                        showStatus(
                                "📷 Code correct! Scanning face... Hold steady for 3 seconds",
                                true);
                        startFaceScan();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        showStatus("❌ Code validation error: " + error.getMessage(), false);
                    }
                });
    }

    // ────────────────────────────────────────────────────────────
    // START FACE SCAN (3 seconds capture)
    // ────────────────────────────────────────────────────────────
    private void startFaceScan() {
        progressBar.setVisibility(View.VISIBLE);
        lastCapturedBitmap = null;
        isScanning = true;

        new android.os.Handler(
                android.os.Looper.getMainLooper())
                .postDelayed(() -> {
                    isScanning = false;
                    performFaceMatching();
                }, 3000);
    }

    // ────────────────────────────────────────────────────────────
    // CHECK 5: Is face REAL (liveness detection)?
    // CHECK 6: Face embedding matches student?
    // ────────────────────────────────────────────────────────────
    private void performFaceMatching() {
        progressBar.setVisibility(View.GONE);

        if (currentStudentId == null) {
            showStatus("❌ User not authenticated", false);
            return;
        }

        if (lastCapturedBitmap == null) {
            showStatus("❌ Could not capture face. Try again.", false);
            return;
        }

        // CHECK 5: Liveness detection
        boolean isReal = faceHelper.isRealFace(lastCapturedBitmap);
        if (!isReal) {
            showStatus("❌ Fake face detected! Use real face.", false);
            return;
        }

        // Extract embedding
        float[] liveEmbedding =
                faceHelper.extractEmbedding(lastCapturedBitmap);
        if (liveEmbedding == null) {
            showStatus("❌ Could not process face. Try again.", false);
            return;
        }

        // CHECK 6: Face embedding match
        showStatus("🔍 Checking identity...", true);
        progressBar.setVisibility(View.VISIBLE);

        db.collection("face_embeddings")
                .whereEqualTo("firebaseUid", currentStudentId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    progressBar.setVisibility(View.GONE);

                    if (querySnapshot.isEmpty()) {
                        showStatus(
                                "❌ No face data found for this student.",
                                false);
                        return;
                    }

                    DocumentSnapshot doc =
                            querySnapshot.getDocuments().get(0);

                    List<Double> storedList =
                            (List<Double>) doc.get("embedding");
                    if (storedList == null || storedList.size() != 512) {
                        showStatus(
                                "❌ Invalid face data in database.", false);
                        return;
                    }

                    float[] storedEmbedding = new float[512];
                    for (int i = 0; i < 512; i++) {
                        storedEmbedding[i] =
                                storedList.get(i).floatValue();
                    }

                    float similarity = faceHelper.cosineSimilarity(
                            liveEmbedding, storedEmbedding);

                    if (similarity > 0.50f) {
                        showStatus("✅ PRESENT - Face matched! ("
                                + String.format("%.0f", similarity * 100)
                                + "% match)", true);
                        markAttendancePresent();
                    } else {
                        showStatus("❌ FAILED - Face not recognized ("
                                + String.format("%.0f", similarity * 100)
                                + "% match)", false);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    showStatus("❌ Error: " + e.getMessage(), false);
                });
    }

    // ═══════��═══════════════════════════════════════════════════
    // ──── IF ALL 6 CHECKS PASS → MARK ATTENDANCE ───────────────
    // ═══════════════════════════════════════════════════════════

    private void markAttendancePresent() {
        if (sessionId == null || currentStudentId == null) return;

        String date = new java.text.SimpleDateFormat(
                "yyyy-MM-dd", java.util.Locale.getDefault())
                .format(new java.util.Date());

        // Save to Firebase Realtime DB (class_lock path)
        Map<String, Object> data = new HashMap<>();
        data.put("attendance", "present");
        data.put("timestamp", System.currentTimeMillis());

        dbRef.child("class_lock").child(sessionId)
                .child("students").child(currentStudentId)
                .updateChildren(data);

        // Save to Firestore attendance collection
        String courseId = getIntent().getStringExtra("courseId");
        if (courseId == null) courseId = "COURSE_001";

        Map<String, Object> attendanceData = new HashMap<>();
        attendanceData.put("attendance", "present");
        attendanceData.put("timestamp", System.currentTimeMillis());
        attendanceData.put("method", "face_recognition");
        attendanceData.put("studentId", currentStudentId);

        db.collection("attendance")
                .document(courseId)
                .collection(date)
                .document(currentStudentId)
                .set(attendanceData)
                .addOnSuccessListener(v -> {
                    showResultDialog("✅ PRESENT",
                            "Attendance marked successfully!");
                    new android.os.Handler(
                            android.os.Looper.getMainLooper())
                            .postDelayed(this::finish, 2000);
                })
                .addOnFailureListener(e -> {
                    showResultDialog("✅ PRESENT",
                            "Firestore save failed: " + e.getMessage());
                });
    }

    // ═══════════════════════════════════════════════════════════
    // ──── HELPER METHODS ───────────────────────────────────────
    // ═══════════════════════════════════════════════════════════

    private void logProxyAttempt() {
        if (currentStudentId == null) return;
        Map<String, Object> log = new HashMap<>();
        log.put("studentId", currentStudentId);
        log.put("timestamp", System.currentTimeMillis());
        log.put("type", "proxy_attempt");
        db.collection("proxy_logs").add(log);
    }

    private boolean isValidCode(String code) {
        return code.length() == 6 && code.matches("\\d+");
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_CODE);
        } else {
            startCamera();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0]
                    == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this,
                        "Camera permission denied",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);

        future.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = future.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(
                        previewView.getSurfaceProvider());

                CameraSelector cameraSelector =
                        new CameraSelector.Builder()
                                .requireLensFacing(
                                        CameraSelector.LENS_FACING_FRONT)
                                .build();

                imageAnalysis = new ImageAnalysis.Builder()
                        .setTargetResolution(
                                new android.util.Size(640, 480))
                        .setBackpressureStrategy(
                                ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                imageAnalysis.setAnalyzer(
                        Executors.newSingleThreadExecutor(),
                        image -> {
                            if (isScanning) {
                                Bitmap bmp = imageProxyToBitmap(image);
                                if (bmp != null) {
                                    lastCapturedBitmap = bmp;
                                }
                            }
                            image.close();
                        });

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(
                        this, cameraSelector, preview, imageAnalysis);

            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this,
                        "Failed to start camera: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private Bitmap imageProxyToBitmap(ImageProxy image) {
        try {
            ImageProxy.PlaneProxy[] planes = image.getPlanes();
            java.nio.ByteBuffer yBuffer = planes[0].getBuffer();
            java.nio.ByteBuffer uBuffer = planes[1].getBuffer();
            java.nio.ByteBuffer vBuffer = planes[2].getBuffer();

            int ySize = yBuffer.remaining();
            int uSize = uBuffer.remaining();
            int vSize = vBuffer.remaining();

            byte[] nv21 = new byte[ySize + uSize + vSize];
            yBuffer.get(nv21, 0, ySize);
            vBuffer.get(nv21, ySize, vSize);
            uBuffer.get(nv21, ySize + vSize, uSize);

            android.graphics.YuvImage yuvImage =
                    new android.graphics.YuvImage(
                            nv21,
                            android.graphics.ImageFormat.NV21,
                            image.getWidth(),
                            image.getHeight(),
                            null);

            java.io.ByteArrayOutputStream out =
                    new java.io.ByteArrayOutputStream();
            yuvImage.compressToJpeg(
                    new android.graphics.Rect(
                            0, 0,
                            image.getWidth(),
                            image.getHeight()),
                    90, out);

            byte[] jpegBytes = out.toByteArray();
            return android.graphics.BitmapFactory
                    .decodeByteArray(jpegBytes, 0, jpegBytes.length);

        } catch (Exception e) {
            return null;
        }
    }

    private void showStatus(String message, boolean isGood) {
        runOnUiThread(() -> {
            tvStatus.setText(message);
            tvStatus.setTextColor(getResources().getColor(
                    isGood
                            ? android.R.color.holo_green_light
                            : android.R.color.holo_red_light));
        });
    }

    private void showResultDialog(String title, String message) {
        runOnUiThread(() ->
                new android.app.AlertDialog.Builder(this)
                        .setTitle(title)
                        .setMessage(message)
                        .setPositiveButton("OK", (d, w) -> {
                            d.dismiss();
                            finish();
                        })
                        .setCancelable(false)
                        .show()
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (faceHelper != null) faceHelper.close();
    }
}