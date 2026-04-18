package com.activeclassroom.app.models;

public class StudentAttendanceRecord {

    public String uid;
    public String name;
    public String roll;
    public String attendance;   // present / absent / pending
    public String method;       // face_recognition / manual
    public String markedBy;     // professor uid (if manual)

    public StudentAttendanceRecord() {}

    public StudentAttendanceRecord(String uid, String name, String roll,
                                   String attendance, String method,
                                   String markedBy) {
        this.uid        = uid;
        this.name       = name;
        this.roll       = roll;
        this.attendance = attendance;
        this.method     = method;
        this.markedBy   = markedBy;
    }
}