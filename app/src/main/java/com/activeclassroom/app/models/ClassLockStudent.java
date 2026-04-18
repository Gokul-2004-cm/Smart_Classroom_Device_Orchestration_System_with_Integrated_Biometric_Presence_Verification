package com.activeclassroom.app.models;

public class ClassLockStudent {

    public String uid;
    public String name;
    public String roll;
    public String status;    // active / exit / left / not_joined

    // Empty constructor (Firebase)
    public ClassLockStudent() {}

    // Full constructor
    public ClassLockStudent(String uid, String name, String roll, String status) {
        this.uid    = uid;
        this.name   = name;
        this.roll   = roll;
        this.status = status;
    }
}