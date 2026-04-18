package com.activeclassroom.app.activities.professor;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.activeclassroom.app.R;

public class TimetableActivity extends AppCompatActivity {

    private Button btnBack;
    private TableLayout tableLayout;

    // Timetable data
    private String[] slots = {"A", "B", "C", "D1", "E1", "E2", "F", "CDC", "ITK"};
    private String[] courses = {
            "Data Science", "Software Engineering", "Compiler Design",
            "Cloud Computing", "NLP", "AR-VR", "TQM", "Employability", "ITK"
    };
    private String[] professors = {
            "Dr. L.Josephine", "Dr.J Paul", "Dr.S.Sivakumar",
            "Dr.P Senthilkumar", "Dr.P.Mani", "Dr.Muthukumar", "Dr. Harish", "Dr.Rajesh", "Mrs.Logini"
    };
    private String[] times = {
            "9:00-10:00", "10:00-11:00", "11:00-12:00",
            "12:00-1:00", "1:00-2:00", "2:00-3:00", "3:00-4:00", "4:00-5:00", "5:00-6:00"
    };
    private String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timetable);

        btnBack = findViewById(R.id.btnBack);
        tableLayout = findViewById(R.id.tableLayout);

        btnBack.setOnClickListener(v -> finish());

        buildTimetable();
    }

    private void buildTimetable() {
        // Header row with days
        TableRow headerRow = new TableRow(this);
        headerRow.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));

        TextView tvSlot = new TextView(this);
        tvSlot.setText("Slot");
        tvSlot.setTextColor(getResources().getColor(android.R.color.white));
        tvSlot.setPadding(10, 10, 10, 10);
        headerRow.addView(tvSlot);

        for (String day : days) {
            TextView tvDay = new TextView(this);
            tvDay.setText(day);
            tvDay.setTextColor(getResources().getColor(android.R.color.white));
            tvDay.setPadding(10, 10, 10, 10);
            headerRow.addView(tvDay);
        }

        tableLayout.addView(headerRow);

        // Data rows
        for (int i = 0; i < slots.length; i++) {
            TableRow row = new TableRow(this);
            row.setBackgroundColor(i % 2 == 0 ?
                    getResources().getColor(android.R.color.darker_gray) :
                    getResources().getColor(android.R.color.black));

            TextView tvSlotName = new TextView(this);
            tvSlotName.setText(slots[i]);
            tvSlotName.setTextColor(getResources().getColor(android.R.color.white));
            tvSlotName.setPadding(10, 10, 10, 10);
            row.addView(tvSlotName);

            // Same course every day
            for (int j = 0; j < days.length; j++) {
                TextView tvCourse = new TextView(this);
                tvCourse.setText(courses[i] + "\n(" + professors[i] + ")");
                tvCourse.setTextColor(getResources().getColor(android.R.color.holo_blue_light));
                tvCourse.setTextSize(10);
                tvCourse.setPadding(8, 8, 8, 8);
                row.addView(tvCourse);
            }

            tableLayout.addView(row);
        }
    }
}