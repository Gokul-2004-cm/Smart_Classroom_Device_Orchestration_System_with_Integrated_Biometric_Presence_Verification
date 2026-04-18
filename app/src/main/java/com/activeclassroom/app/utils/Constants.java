package com.activeclassroom.app.utils;

public class Constants {

    // Firebase Realtime DB paths
    public static final String PATH_ACTIVE_CLASS = "active_class/current";
    public static final String PATH_ATTENDANCE = "attendance_session/current";
    public static final String PATH_STUDENTS = "students";

    // Firestore collections
    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_EMBEDDINGS = "face_embeddings";

    // Field names — Realtime DB
    public static final String FIELD_STATUS = "status";
    public static final String FIELD_ATTENDANCE = "attendance";
    public static final String FIELD_NAME = "name";
    public static final String FIELD_EMAIL = "email";
    public static final String FIELD_ROLE = "role";
    public static final String FIELD_ROLL_NO = "roll_no";
    public static final String FIELD_MARKED_AT = "marked_at";
    public static final String FIELD_JOINED_AT = "joined_at";
    public static final String FIELD_LEFT_AT = "left_at";
    public static final String FIELD_MANUALLY_MARKED = "manually_marked";
    public static final String FIELD_METHOD = "method";
    public static final String FIELD_MARKED_BY = "marked_by";
    public static final String FIELD_SESSION_ID = "sessionId";
    public static final String FIELD_IS_LOCKED = "is_locked";
    public static final String FIELD_IS_ACTIVE = "is_active";
    public static final String FIELD_PROFESSOR_ID = "professor_id";
    public static final String FIELD_PROFESSOR_SSID = "professor_ssid";
    public static final String FIELD_PROFESSOR_BSSID = "professor_bssid";
    public static final String FIELD_CREATED_AT = "created_at";
    public static final String FIELD_ENDED_AT = "ended_at";
    public static final String FIELD_WIFI_MATCH = "wifi_match";
    public static final String FIELD_SIMILARITY = "similarity_score";
    public static final String FIELD_FIREBASE_UID = "firebaseUid";
    public static final String FIELD_EMBEDDING = "embedding";
    public static final String FIELD_STUDENTS = "students";
    // Class Lock status values
    public static final String STATUS_ACTIVE = "active";
    public static final String STATUS_EXIT = "exit";
    public static final String STATUS_LEFT = "left";
    public static final String STATUS_NOT_JOINED = "not_joined";

    // Attendance values
    public static final String ATTENDANCE_PRESENT = "present";
    public static final String ATTENDANCE_ABSENT = "absent";
    public static final String ATTENDANCE_PENDING = "pending";

    // Method values
    public static final String METHOD_MANUAL = "manual";
    public static final String METHOD_FACE = "face_recognition";

    // Roles
    public static final String ROLE_PROFESSOR = "professor";
    public static final String ROLE_STUDENT = "student";

    // Timeouts
    public static final long TIMEOUT_EXIT_MS = 40000L;
    public static final float FACE_SIMILARITY_THRESHOLD = 0.50f;

    // DEMO MODE — true = emulator, false = physical device
    public static final boolean DEMO_MODE = true;
}