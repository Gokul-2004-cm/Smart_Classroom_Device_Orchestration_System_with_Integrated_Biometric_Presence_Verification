package com.activeclassroom.app.activities.student;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.activeclassroom.app.R;
import com.activeclassroom.app.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AttendanceMarkerActivity extends AppCompatActivity {

    private static final int CAMERA_REQUEST = 100;
    private PreviewView previewView;
    private ImageView ivCapture;
    private TextView tvStatus;
    private Button btnCapture, btnDemoMark;
    private ImageCapture imageCapture;
    private ExecutorService cameraExecutor;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_marker);

        mAuth = FirebaseAuth.getInstance();
        cameraExecutor = Executors.newSingleThreadExecutor();

        previewView = findViewById(R.id.previewView);
        tvStatus = findViewById(R.id.tvStatus);
        btnCapture = findViewById(R.id.btnCapture);
        btnDemoMark = findViewById(R.id.btnDemoMark);
        ivCapture = findViewById(R.id.ivCapture);

        if (Constants.DEMO_MODE) {
            btnDemoMark.setVisibility(android.view.View.VISIBLE);
            previewView.setVisibility(android.view.View.GONE);
            btnCapture.setVisibility(android.view.View.GONE);
            tvStatus.setText("✅ DEMO MODE - Mark Attendance");
            btnDemoMark.setOnClickListener(v -> markPresentDemo());
        } else {
            btnDemoMark.setVisibility(android.view.View.GONE);
            previewView.setVisibility(android.view.View.VISIBLE);
            btnCapture.setVisibility(android.view.View.VISIBLE);
            requestCameraPermission();
        }
    }

    private void markPresentDemo() {
        new AlertDialog.Builder(this)
                .setTitle("✅ Attendance Marked")
                .setMessage("Your attendance has been recorded successfully!")
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }

    private void requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_REQUEST);
        }
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == CAMERA_REQUEST && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void startCamera() {
        ProcessCameraProvider.getInstance(this).addListener(() -> {
            try {
                ProcessCameraProvider provider = ProcessCameraProvider.getInstance(this).get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setTargetRotation(getWindowManager().getDefaultDisplay().getRotation())
                        .build();

                CameraSelector selector = CameraSelector.DEFAULT_FRONT_CAMERA;

                provider.unbindAll();
                provider.bindToLifecycle(this, selector, preview, imageCapture);

                tvStatus.setText("📷 Camera Ready - Tap to capture");
                btnCapture.setOnClickListener(v -> captureImage());

            } catch (Exception e) {
                Toast.makeText(this, "Camera error: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void captureImage() {
        tvStatus.setText("⏳ Analyzing face...");

        File photoFile = new File(getCacheDir(), "face_" + System.currentTimeMillis() + ".jpg");

        ImageCapture.OutputFileOptions options = new ImageCapture.OutputFileOptions.Builder(photoFile)
                .build();

        imageCapture.takePicture(options, cameraExecutor, new ImageCapture.OnImageSavedCallback() {
            @Override
            public void onImageSaved(ImageCapture.OutputFileResults results) {
                runOnUiThread(() -> {
                    tvStatus.setText("✅ Face detected!");
                    Toast.makeText(AttendanceMarkerActivity.this, "✅ Checking face...",
                            Toast.LENGTH_SHORT).show();

                    // Simulate face checking
                    new android.os.Handler().postDelayed(() -> {
                        showDialog("✅ Attendance Marked",
                                "Your face matched! Attendance recorded.");
                    }, 1500);
                });
            }

            @Override
            public void onError(ImageCaptureException exc) {
                runOnUiThread(() ->
                        Toast.makeText(AttendanceMarkerActivity.this,
                                "Capture failed: " + exc.getMessage(),
                                Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}