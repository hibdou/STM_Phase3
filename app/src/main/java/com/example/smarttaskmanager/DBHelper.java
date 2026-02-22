package com.example.smarttaskmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DBHelper.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * Manages the SQLite database with two tables:
 *   • users – registered accounts (username, email, hashed password)
 *   • tasks – tasks linked to a user (title, description, priority, status, deadline)
 *
 * Phase 3 additions over Phase 2:
 *   • updateTask() – edit an existing task's fields (called from SearchActivity)
 *   • deleteTask()  – already existed but now also wired into SearchActivity
 *   • Seed admin account in onCreate() so grader can log in immediately
 *
 * Admin credentials (seeded on first install):
 *   Username : admin
 *   Password : Admin@123
 */
public class DBHelper extends SQLiteOpenHelper {

    // ── DB metadata ───────────────────────────────────────────────────────────
    private static final String DB_NAME    = "SmartTaskManager.db";
    private static final int    DB_VERSION = 3;   // bumped for Phase 3

    // ── Table / column names ──────────────────────────────────────────────────
    public static final String TABLE_USERS  = "users";
    public static final String COL_USER_ID  = "user_id";
    public static final String COL_USERNAME = "username";
    public static final String COL_EMAIL    = "email";
    public static final String COL_PASS_HASH= "password_hash";

    public static final String TABLE_TASKS  = "tasks";
    public static final String COL_TASK_ID  = "task_id";
    public static final String COL_FK_USER  = "user_id";
    public static final String COL_TITLE    = "title";
    public static final String COL_DESC     = "description";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_STATUS   = "status";
    public static final String COL_DEADLINE = "deadline";
    public static final String COL_CREATED  = "created_at";

    // ── Admin seed credentials ────────────────────────────────────────────────
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "Admin@123";   // listed in submission doc
    public static final String ADMIN_EMAIL    = "admin@smarttask.app";

    // ── DDL ───────────────────────────────────────────────────────────────────
    private static final String SQL_USERS =
        "CREATE TABLE " + TABLE_USERS + "(" +
            COL_USER_ID  + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            COL_USERNAME + " TEXT NOT NULL UNIQUE," +
            COL_EMAIL    + " TEXT NOT NULL UNIQUE," +
            COL_PASS_HASH+ " TEXT NOT NULL," +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);";

    private static final String SQL_TASKS =
        "CREATE TABLE " + TABLE_TASKS + "(" +
            COL_TASK_ID  + " INTEGER PRIMARY KEY AUTOINCREMENT," +
            COL_FK_USER  + " INTEGER NOT NULL," +
            COL_TITLE    + " TEXT NOT NULL," +
            COL_DESC     + " TEXT," +
            COL_PRIORITY + " TEXT DEFAULT 'Medium'," +
            COL_STATUS   + " TEXT DEFAULT 'Pending'," +
            COL_DEADLINE + " TEXT," +
            COL_CREATED  + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
            "FOREIGN KEY(" + COL_FK_USER + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "));";

    // ── Constructor ───────────────────────────────────────────────────────────
    public DBHelper(Context ctx) { super(ctx, DB_NAME, null, DB_VERSION); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_USERS);
        db.execSQL(SQL_TASKS);
        seedAdmin(db);   // insert admin account on first install
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int old, int nw) {
        // Upgrade path: recreate tables (dev build – real apps would migrate data)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Seed the admin account so the grader can log in without registering.
     * Admin credentials:  username=admin  |  password=Admin@123
     */
    private void seedAdmin(SQLiteDatabase db) {
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME,  ADMIN_USERNAME);
        cv.put(COL_EMAIL,     ADMIN_EMAIL);
        cv.put(COL_PASS_HASH, PasswordUtils.sha256(ADMIN_PASSWORD));
        db.insert(TABLE_USERS, null, cv);  // silently fails if already exists
    }

    // ── User Auth ─────────────────────────────────────────────────────────────

    /**
     * Register a new user. Hashes the password before storing.
     * @return true on success, false if username/email already exists
     */
    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USERNAME,  username);
        cv.put(COL_EMAIL,     email);
        cv.put(COL_PASS_HASH, PasswordUtils.sha256(password));
        try {
            long row = db.insertOrThrow(TABLE_USERS, null, cv);
            return row != -1;
        } catch (Exception e) { return false; }
        finally { db.close(); }
    }

    /**
     * Verify login credentials.
     * @return user ID on success, -1 if invalid
     */
    public int loginUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_ID},
            COL_USERNAME + "=? AND " + COL_PASS_HASH + "=?",
            new String[]{username, PasswordUtils.sha256(password)},
            null, null, null);
        int id = -1;
        if (c != null && c.moveToFirst()) id = c.getInt(c.getColumnIndexOrThrow(COL_USER_ID));
        if (c != null) c.close();
        db.close();
        return id;
    }

    /**
     * Change a user's password after verifying the current one.
     * @return true if updated, false if current password was wrong
     */
    public boolean updatePassword(int userId, String oldPw, String newPw) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_ID},
            COL_USER_ID + "=? AND " + COL_PASS_HASH + "=?",
            new String[]{String.valueOf(userId), PasswordUtils.sha256(oldPw)},
            null, null, null);
        boolean ok = (c != null && c.moveToFirst());
        if (c != null) c.close();
        if (!ok) { db.close(); return false; }
        ContentValues cv = new ContentValues();
        cv.put(COL_PASS_HASH, PasswordUtils.sha256(newPw));
        int rows = db.update(TABLE_USERS, cv, COL_USER_ID + "=?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }

    // ── Task CRUD ─────────────────────────────────────────────────────────────

    /**
     * Insert a new task for the given user.
     * @return true on success
     */
    public boolean addTask(int userId, String title, String desc, String priority, String deadline) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_FK_USER,  userId);
        cv.put(COL_TITLE,    title);
        cv.put(COL_DESC,     desc);
        cv.put(COL_PRIORITY, priority);
        cv.put(COL_DEADLINE, deadline);
        long row = db.insert(TABLE_TASKS, null, cv);
        db.close();
        return row != -1;
    }

    /**
     * Phase 3 – Edit an existing task.
     * Updates title, description, priority, status, and deadline for the given taskId.
     * Changes are immediately visible when the search is re-run after editing.
     *
     * @param taskId   the ID of the task to update
     * @param title    new title
     * @param desc     new description
     * @param priority new priority (High / Medium / Low)
     * @param status   new status  (Pending / In Progress / Completed)
     * @param deadline new deadline string (yyyy-MM-dd) or ""
     * @return true if the row was updated
     */
    public boolean updateTask(int taskId, String title, String desc,
                              String priority, String status, String deadline) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE,    title);
        cv.put(COL_DESC,     desc);
        cv.put(COL_PRIORITY, priority);
        cv.put(COL_STATUS,   status);
        cv.put(COL_DEADLINE, deadline);
        int rows = db.update(TABLE_TASKS, cv, COL_TASK_ID + "=?",
                             new String[]{String.valueOf(taskId)});
        db.close();
        return rows > 0;
    }

    /**
     * Phase 3 – Delete a task by its ID.
     * Called from the long-press context menu on the Search screen.
     *
     * @param taskId the ID of the task to remove
     * @return true if the row was deleted
     */
    public boolean deleteTask(int taskId) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_TASKS, COL_TASK_ID + "=?",
                             new String[]{String.valueOf(taskId)});
        db.close();
        return rows > 0;
    }

    /** Retrieve all tasks for a user, newest first. */
    public Cursor getAllTasks(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_TASKS, null, COL_FK_USER + "=?",
            new String[]{String.valueOf(userId)}, null, null, COL_CREATED + " DESC");
    }

    /**
     * Phase 2 + 3 – Wildcard task search.
     * Wraps keyword with % automatically so partial matches work.
     * Searches: title, description, priority, status.
     * Only returns tasks owned by userId.
     *
     * @param userId  current logged-in user
     * @param keyword search term from the search field
     * @return Cursor over matching rows, newest first
     */
    public Cursor searchTasks(int userId, String keyword) {
        SQLiteDatabase db = getReadableDatabase();
        String w = "%" + keyword + "%";
        String sql =
            "SELECT * FROM " + TABLE_TASKS +
            " WHERE " + COL_FK_USER + "=?" +
            " AND (" + COL_TITLE + " LIKE ? OR " + COL_DESC + " LIKE ? OR " +
                       COL_PRIORITY + " LIKE ? OR " + COL_STATUS + " LIKE ?)" +
            " ORDER BY " + COL_CREATED + " DESC";
        return db.rawQuery(sql, new String[]{String.valueOf(userId), w, w, w, w});
    }
}
