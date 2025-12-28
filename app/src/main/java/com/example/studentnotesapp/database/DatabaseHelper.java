package com.example.studentnotesapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studentnotesapp.models.Note;
import com.example.studentnotesapp.models.User;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite Database Helper for Student Notes App
 * Manages local database for users and notes
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StudentNotes.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "user_id";
    private static final String COL_FULL_NAME = "full_name";
    private static final String COL_EMAIL = "email";
    private static final String COL_PASSWORD = "password";
    private static final String COL_STUDENT_ID = "student_id";
    private static final String COL_UNIVERSITY = "university";
    private static final String COL_PHONE = "phone_number";
    private static final String COL_ROLE = "role";
    private static final String COL_USER_CREATED_AT = "created_at";

    // Notes Table
    private static final String TABLE_NOTES = "notes";
    private static final String COL_NOTE_ID = "note_id";
    private static final String COL_NOTE_USER_ID = "user_id";
    private static final String COL_TITLE = "title";
    private static final String COL_CONTENT = "content";
    private static final String COL_SUBJECT = "subject";
    private static final String COL_CATEGORY = "category";
    private static final String COL_NOTE_CREATED_AT = "created_at";
    private static final String COL_NOTE_UPDATED_AT = "updated_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FULL_NAME + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_STUDENT_ID + " TEXT NOT NULL, " +
                COL_UNIVERSITY + " TEXT NOT NULL, " +
                COL_PHONE + " TEXT NOT NULL, " +
                COL_ROLE + " TEXT NOT NULL, " +
                COL_USER_CREATED_AT + " INTEGER NOT NULL)";
        db.execSQL(createUsersTable);

        // Create Notes Table
        String createNotesTable = "CREATE TABLE " + TABLE_NOTES + " (" +
                COL_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOTE_USER_ID + " INTEGER NOT NULL, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_CONTENT + " TEXT NOT NULL, " +
                COL_SUBJECT + " TEXT NOT NULL, " +
                COL_CATEGORY + " TEXT NOT NULL, " +
                COL_NOTE_CREATED_AT + " INTEGER NOT NULL, " +
                COL_NOTE_UPDATED_AT + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_NOTE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "))";
        db.execSQL(createNotesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ==================== USER OPERATIONS ====================

    /**
     * Register a new user
     */
    public long registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FULL_NAME, user.getFullName());
        values.put(COL_EMAIL, user.getEmail());
        values.put(COL_PASSWORD, user.getPassword());
        values.put(COL_STUDENT_ID, user.getStudentId());
        values.put(COL_UNIVERSITY, user.getUniversity());
        values.put(COL_PHONE, user.getPhoneNumber());
        values.put(COL_ROLE, user.getRole());
        values.put(COL_USER_CREATED_AT, System.currentTimeMillis());

        long userId = db.insert(TABLE_USERS, null, values);
        db.close();
        return userId;
    }

    /**
     * Check if email already exists
     */
    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_EMAIL + "=?", new String[]{email},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    /**
     * Login user
     */
    public User loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_EMAIL + "=? AND " + COL_PASSWORD + "=?",
                new String[]{email, password},
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = new User();
            user.setUserId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FULL_NAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)));
            user.setStudentId(cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_ID)));
            user.setUniversity(cursor.getString(cursor.getColumnIndexOrThrow(COL_UNIVERSITY)));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLE)));
            user.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_CREATED_AT)));
        }
        cursor.close();
        db.close();
        return user;
    }

    /**
     * Get all users (for admin)
     */
    public List<User> getAllUsers() {
        List<User> usersList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, null, null, null, null,
                COL_USER_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setUserId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID))));
                user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FULL_NAME)));
                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)));
                user.setStudentId(cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_ID)));
                user.setUniversity(cursor.getString(cursor.getColumnIndexOrThrow(COL_UNIVERSITY)));
                user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)));
                user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLE)));
                user.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_CREATED_AT)));
                usersList.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return usersList;
    }

    /**
     * Delete user
     */
    public void deleteUser(String userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Delete user's notes first
        db.delete(TABLE_NOTES, COL_NOTE_USER_ID + "=?", new String[]{userId});
        // Delete user
        db.delete(TABLE_USERS, COL_USER_ID + "=?", new String[]{userId});
        db.close();
    }

    // ==================== NOTE OPERATIONS ====================

    /**
     * Add a new note
     */
    public long addNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTE_USER_ID, note.getUserId());
        values.put(COL_TITLE, note.getTitle());
        values.put(COL_CONTENT, note.getContent());
        values.put(COL_SUBJECT, note.getSubject());
        values.put(COL_CATEGORY, note.getCategory());
        values.put(COL_NOTE_CREATED_AT, System.currentTimeMillis());
        values.put(COL_NOTE_UPDATED_AT, System.currentTimeMillis());

        long noteId = db.insert(TABLE_NOTES, null, values);
        db.close();
        return noteId;
    }

    /**
     * Get all notes for a user
     */
    public List<Note> getUserNotes(String userId) {
        List<Note> notesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null,
                COL_NOTE_USER_ID + "=?", new String[]{userId},
                null, null, COL_NOTE_UPDATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                note.setNoteId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_ID))));
                note.setUserId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_USER_ID))));
                note.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT)));
                note.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
                note.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                note.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_CREATED_AT)));
                note.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_UPDATED_AT)));
                notesList.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notesList;
    }

    /**
     * Get all notes (for admin)
     */
    public List<Note> getAllNotes() {
        List<Note> notesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null, null, null, null, null,
                COL_NOTE_UPDATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                note.setNoteId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_ID))));
                note.setUserId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_USER_ID))));
                note.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT)));
                note.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
                note.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                note.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_CREATED_AT)));
                note.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_UPDATED_AT)));
                notesList.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notesList;
    }

    /**
     * Get note by ID
     */
    public Note getNoteById(String noteId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null,
                COL_NOTE_ID + "=?", new String[]{noteId},
                null, null, null);

        Note note = null;
        if (cursor.moveToFirst()) {
            note = new Note();
            note.setNoteId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_ID))));
            note.setUserId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_USER_ID))));
            note.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
            note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT)));
            note.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
            note.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
            note.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_CREATED_AT)));
            note.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_UPDATED_AT)));
        }
        cursor.close();
        db.close();
        return note;
    }

    /**
     * Update note
     */
    public int updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, note.getTitle());
        values.put(COL_CONTENT, note.getContent());
        values.put(COL_SUBJECT, note.getSubject());
        values.put(COL_CATEGORY, note.getCategory());
        values.put(COL_NOTE_UPDATED_AT, System.currentTimeMillis());

        int rowsAffected = db.update(TABLE_NOTES, values,
                COL_NOTE_ID + "=?", new String[]{note.getNoteId()});
        db.close();
        return rowsAffected;
    }

    /**
     * Delete note
     */
    public void deleteNote(String noteId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_NOTES, COL_NOTE_ID + "=?", new String[]{noteId});
        db.close();
    }

    /**
     * Get notes by category for a user
     */
    public List<Note> getNotesByCategory(String userId, String category) {
        List<Note> notesList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null,
                COL_NOTE_USER_ID + "=? AND " + COL_CATEGORY + "=?",
                new String[]{userId, category},
                null, null, COL_NOTE_UPDATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Note note = new Note();
                note.setNoteId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_ID))));
                note.setUserId(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(COL_NOTE_USER_ID))));
                note.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
                note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTENT)));
                note.setSubject(cursor.getString(cursor.getColumnIndexOrThrow(COL_SUBJECT)));
                note.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
                note.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_CREATED_AT)));
                note.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow(COL_NOTE_UPDATED_AT)));
                notesList.add(note);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return notesList;
    }

    /**
     * Get count of users
     */
    public int getUserCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    /**
     * Get count of notes
     */
    public int getNoteCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_NOTES, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }
}
