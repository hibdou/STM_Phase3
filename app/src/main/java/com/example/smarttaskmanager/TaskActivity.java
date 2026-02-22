package com.example.smarttaskmanager;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * TaskActivity.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * Stand-alone "Add Task" form accessible from the Dashboard.
 * Phase 3 note: Tasks can also be added directly from the Search screen
 * via the floating Add button and the Add Task dialog in SearchActivity.
 */
public class TaskActivity extends AppCompatActivity {

    private EditText etTitle, etDesc, etDeadline;
    private Spinner  spPriority;
    private Button   btnSave, btnCancel;
    private DBHelper db;
    private int      userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task);
        setTitle("Add New Task");

        db         = new DBHelper(this);
        userId     = getIntent().getIntExtra("USER_ID", -1);
        etTitle    = findViewById(R.id.etTaskTitle);
        etDesc     = findViewById(R.id.etTaskDescription);
        etDeadline = findViewById(R.id.etTaskDeadline);
        spPriority = findViewById(R.id.spPriority);
        btnSave    = findViewById(R.id.btnSaveTask);
        btnCancel  = findViewById(R.id.btnCancelTask);

        ArrayAdapter<String> pa = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, new String[]{"High","Medium","Low"});
        pa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPriority.setAdapter(pa);
        spPriority.setSelection(1);

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "Task title is required.", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean ok = db.addTask(userId, title,
                etDesc.getText().toString().trim(),
                spPriority.getSelectedItem().toString(),
                etDeadline.getText().toString().trim());
            if (ok) { Toast.makeText(this, "Task saved!", Toast.LENGTH_SHORT).show(); finish(); }
            else      Toast.makeText(this, "Error saving task.", Toast.LENGTH_SHORT).show();
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
