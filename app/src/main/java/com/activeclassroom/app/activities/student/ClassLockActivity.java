package com.activeclassroom.app.activities.student;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;

public class ClassLockActivity extends AppCompatActivity {

    private LinearLayout layoutWaiting, layoutLocked;
    private Button btnAttendClass, btnStopClass;
    private TextView tvCountdownStatus;
    private int state = 0; // 0=waiting, 1=attending, 2=live

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_lock);

        // Find all views
        layoutWaiting = findViewById(R.id.layoutWaiting);
        layoutLocked = findViewById(R.id.layoutLocked);
        btnAttendClass = findViewById(R.id.btnAttendClass);
        btnStopClass = findViewById(R.id.btnStopClass);
        tvCountdownStatus = findViewById(R.id.tvCountdownStatus);

        // Debug: Check if views are found
        if (btnAttendClass == null) {
            Toast.makeText(this, "ERROR: btnAttendClass not found!", Toast.LENGTH_LONG).show();
        }
        if (btnStopClass == null) {
            Toast.makeText(this, "ERROR: btnStopClass not found!", Toast.LENGTH_LONG).show();
        }

        // Set click listeners
        if (btnAttendClass != null) {
            btnAttendClass.setOnClickListener(v -> attendClass());
        }
        if (btnStopClass != null) {
            btnStopClass.setOnClickListener(v -> stopClass());
        }

        setState(0);
    }

    private void attendClass() {
        setState(1);
        Toast.makeText(this, "Starting 10 second countdown...", Toast.LENGTH_SHORT).show();

        // 10 second countdown
        new CountDownTimer(10000, 1000) {
            @Override
            public void onTick(long ms) {
                long seconds = ms / 1000;
                if (tvCountdownStatus != null) {
                    tvCountdownStatus.setText("⏳ " + seconds + "s...");
                }
            }

            @Override
            public void onFinish() {
                setState(2);
                Toast.makeText(ClassLockActivity.this, "✅ Class is LIVE!", Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void stopClass() {
        setState(0);
        Toast.makeText(this, "🔴 Stopped attending", Toast.LENGTH_SHORT).show();
    }

    private void setState(int newState) {
        state = newState;

        if (state == 0) {
            // WAITING - Show "ATTEND THE CLASS" button
            if (layoutWaiting != null) layoutWaiting.setVisibility(View.VISIBLE);
            if (layoutLocked != null) layoutLocked.setVisibility(View.GONE);
            if (btnAttendClass != null) btnAttendClass.setVisibility(View.VISIBLE);
            if (tvCountdownStatus != null) tvCountdownStatus.setVisibility(View.GONE);

        } else if (state == 1) {
            // ATTENDING (10s countdown) - Show countdown text
            if (layoutWaiting != null) layoutWaiting.setVisibility(View.VISIBLE);
            if (layoutLocked != null) layoutLocked.setVisibility(View.GONE);
            if (btnAttendClass != null) btnAttendClass.setVisibility(View.GONE);
            if (tvCountdownStatus != null) tvCountdownStatus.setVisibility(View.VISIBLE);

        } else if (state == 2) {
            // LIVE (black screen with stop button)
            if (layoutWaiting != null) layoutWaiting.setVisibility(View.GONE);
            if (layoutLocked != null) layoutLocked.setVisibility(View.VISIBLE);
            if (btnStopClass != null) btnStopClass.setVisibility(View.VISIBLE);
        }
    }
}