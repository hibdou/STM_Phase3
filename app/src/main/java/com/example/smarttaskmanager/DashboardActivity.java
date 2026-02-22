package com.example.smarttaskmanager;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * DashboardActivity.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * Main screen after login. Displays the user's tasks and provides navigation
 * to Search (which now supports full Add/Edit/Delete in Phase 3), Add Task,
 * Change Password, and Logout.
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView            tvWelcome;
    private ListView            lvTasks;
    private Button              btnAddTask, btnSearch, btnChangePass, btnLogout;
    private DBHelper            db;
    private int                 userId;
    private String              username;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        db       = new DBHelper(this);
        userId   = getIntent().getIntExtra("USER_ID",  -1);
        username = getIntent().getStringExtra("USERNAME");

        tvWelcome    = findViewById(R.id.tvWelcome);
        lvTasks      = findViewById(R.id.lvTasks);
        btnAddTask   = findViewById(R.id.btnAddTask);
        btnSearch    = findViewById(R.id.btnSearch);
        btnChangePass= findViewById(R.id.btnChangePassword);
        btnLogout    = findViewById(R.id.btnLogout);

        tvWelcome.setText("Welcome, " + username + "!");

        // Adapter for task list (reuses item_task.xml row layout)
        adapter = new SimpleCursorAdapter(this, R.layout.item_task, null,
            new String[]{DBHelper.COL_TITLE, DBHelper.COL_PRIORITY, DBHelper.COL_STATUS},
            new int[]{R.id.tvTaskTitle, R.id.tvTaskPriority, R.id.tvTaskStatus}, 0);
        lvTasks.setAdapter(adapter);

        // Navigate to TaskActivity to add a task via the classic form
        btnAddTask.setOnClickListener(v -> {
            Intent i = new Intent(this, TaskActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        // Navigate to SearchActivity (now with Add/Edit/Delete in Phase 3)
        btnSearch.setOnClickListener(v -> {
            Intent i = new Intent(this, SearchActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        btnChangePass.setOnClickListener(v -> {
            Intent i = new Intent(this, ChangePasswordActivity.class);
            i.putExtra("USER_ID", userId);
            startActivity(i);
        });

        // Logout: clear back-stack so user cannot press Back to return
        btnLogout.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    /** Reload tasks every time the dashboard becomes visible (after returning from other screens). */
    @Override
    protected void onResume() {
        super.onResume();
        Cursor c = db.getAllTasks(userId);
        adapter.changeCursor(c);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adapter.getCursor() != null) adapter.getCursor().close();
    }
}
