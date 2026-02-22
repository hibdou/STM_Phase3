package com.example.smarttaskmanager;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * SearchActivity.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * ═══════════════════════════════════════════════════════
 * PHASE 3 ADDITIONS — Add, Edit, Delete on Search Screen
 * ═══════════════════════════════════════════════════════
 *
 * This screen now supports full CRUD directly from the search results list,
 * so users see the effect of every change without leaving the search screen.
 *
 * ► ADD   – Tap the "+ Add Task" button (always visible at the top of the screen).
 *           An AlertDialog form appears with fields for title, description,
 *           priority, and deadline. On save the search re-runs automatically
 *           so the new task appears in results if it matches the current query.
 *
 * ► EDIT  – Tap any task row in the results list.
 *           An AlertDialog pre-filled with that task's current values appears.
 *           The user can change title, description, priority, status, and deadline.
 *           On save the list refreshes in place to show the updated values.
 *
 * ► DELETE – Long-press any task row.
 *            A confirmation AlertDialog asks "Delete this task?".
 *            On confirm the task is removed and the list refreshes immediately.
 *
 * All three operations re-run the current search query after the database write
 * so the displayed results always reflect the latest data.
 *
 * ─────────────────────────────────────────────────────
 * Phase 2 features retained:
 *   • Instruction text explaining wildcard / partial matching
 *   • EditText search field + Search button
 *   • Automatic % wildcard wrapping via DBHelper.searchTasks()
 *   • Result-count label and no-results tips panel
 * ─────────────────────────────────────────────────────
 */
public class SearchActivity extends AppCompatActivity {

    // ── Views ─────────────────────────────────────────────────────────────────
    private EditText  etQuery;
    private Button    btnSearch, btnClear, btnAddTask;
    private ListView  lvResults;
    private TextView  tvResultCount, tvNoResults;

    // ── State ─────────────────────────────────────────────────────────────────
    private DBHelper            db;
    private int                 userId;
    private SimpleCursorAdapter adapter;
    private String              lastQuery = "";   // remember current query for refresh

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);
        setTitle("Search Tasks");

        db     = new DBHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);
        if (userId == -1) { Toast.makeText(this,"Session error.",Toast.LENGTH_SHORT).show(); finish(); return; }

        etQuery       = findViewById(R.id.etSearchQuery);
        btnSearch     = findViewById(R.id.btnSearch);
        btnClear      = findViewById(R.id.btnClearSearch);
        btnAddTask    = findViewById(R.id.btnAddTaskFromSearch);   // Phase 3 Add button
        lvResults     = findViewById(R.id.lvResults);
        tvResultCount = findViewById(R.id.tvResultCount);
        tvNoResults   = findViewById(R.id.tvNoResults);

        // ── Result list adapter ───────────────────────────────────────────────
        adapter = new SimpleCursorAdapter(this, R.layout.item_task_detail, null,
            new String[]{DBHelper.COL_TITLE, DBHelper.COL_PRIORITY,
                         DBHelper.COL_STATUS, DBHelper.COL_DEADLINE},
            new int[]{R.id.tvTaskTitle, R.id.tvTaskPriority,
                      R.id.tvTaskStatus, R.id.tvTaskDeadline}, 0);
        lvResults.setAdapter(adapter);

        // ── Show / hide Clear button ──────────────────────────────────────────
        etQuery.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int i,int c,int a){}
            @Override public void afterTextChanged(Editable e){}
            @Override public void onTextChanged(CharSequence s,int i,int b,int c){
                btnClear.setVisibility(s.length()>0?View.VISIBLE:View.GONE); }
        });

        // ── Search button ─────────────────────────────────────────────────────
        btnSearch.setOnClickListener(v -> runSearch());

        // ── Clear button ──────────────────────────────────────────────────────
        btnClear.setOnClickListener(v -> {
            etQuery.setText("");
            lastQuery = "";
            adapter.changeCursor(null);
            tvResultCount.setVisibility(View.GONE);
            tvNoResults.setVisibility(View.GONE);
            btnClear.setVisibility(View.GONE);
        });

        // ── Phase 3: Add button ───────────────────────────────────────────────
        btnAddTask.setOnClickListener(v -> showAddDialog());

        // ── Phase 3: Tap row → Edit dialog ───────────────────────────────────
        lvResults.setOnItemClickListener((parent, view, position, id) -> {
            // 'id' is the task_id from the cursor (because task_id is aliased as _id)
            showEditDialog((int) id);
        });

        // ── Phase 3: Long-press row → Delete confirmation ─────────────────────
        lvResults.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteDialog((int) id);
            return true;   // consume event
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Search
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Execute the database search and bind results to the ListView.
     * Stores the query in lastQuery so CRUD operations can re-run it after changes.
     */
    private void runSearch() {
        String kw = etQuery.getText().toString().trim();
        if (kw.isEmpty()) {
            Toast.makeText(this,"Please enter a search term.",Toast.LENGTH_SHORT).show();
            return;
        }
        lastQuery = kw;
        refreshResults();
    }

    /**
     * Re-run the last search query and update the ListView.
     * Called after every Add, Edit, or Delete operation so changes appear instantly.
     */
    private void refreshResults() {
        if (lastQuery.isEmpty()) return;

        Cursor c = db.searchTasks(userId, lastQuery);
        adapter.changeCursor(c);
        int count = (c != null) ? c.getCount() : 0;

        if (count == 0) {
            tvResultCount.setVisibility(View.GONE);
            tvNoResults.setVisibility(View.VISIBLE);
            tvNoResults.setText(
                "No tasks matched \"" + lastQuery + "\".\n\n" +
                "Tips:\n  • Try a shorter keyword\n  • Use % as a wildcard\n" +
                "  • Search by priority: High / Medium / Low\n" +
                "  • Search by status: Pending / In Progress / Completed");
        } else {
            tvNoResults.setVisibility(View.GONE);
            tvResultCount.setVisibility(View.VISIBLE);
            tvResultCount.setText(count + " task" + (count==1?"":"s") +
                " found for \"" + lastQuery + "\"");
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Phase 3 — ADD
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Show an AlertDialog with a form for adding a new task.
     * On save, the task is inserted and the search list refreshes in place.
     */
    private void showAddDialog() {
        // Inflate the shared add/edit dialog layout
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_task_form, null);

        EditText etTitle    = form.findViewById(R.id.dlgTitle);
        EditText etDesc     = form.findViewById(R.id.dlgDesc);
        Spinner  spPriority = form.findViewById(R.id.dlgPriority);
        Spinner  spStatus   = form.findViewById(R.id.dlgStatus);
        EditText etDeadline = form.findViewById(R.id.dlgDeadline);

        // Hide status spinner for Add (new tasks always start as Pending)
        form.findViewById(R.id.tvDlgStatusLabel).setVisibility(View.GONE);
        spStatus.setVisibility(View.GONE);

        // Populate priority spinner
        ArrayAdapter<String> pa = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, new String[]{"High","Medium","Low"});
        pa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPriority.setAdapter(pa);
        spPriority.setSelection(1);  // default: Medium

        new AlertDialog.Builder(this)
            .setTitle("Add New Task")
            .setView(form)
            .setPositiveButton("Save", (dlg, which) -> {
                String title = etTitle.getText().toString().trim();
                if (title.isEmpty()) {
                    Toast.makeText(this,"Title is required.",Toast.LENGTH_SHORT).show();
                    return;
                }
                boolean ok = db.addTask(userId, title,
                    etDesc.getText().toString().trim(),
                    spPriority.getSelectedItem().toString(),
                    etDeadline.getText().toString().trim());

                if (ok) {
                    Toast.makeText(this,"Task added!",Toast.LENGTH_SHORT).show();
                    refreshResults();   // update list immediately on the search screen
                } else {
                    Toast.makeText(this,"Error adding task.",Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Phase 3 — EDIT
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Load the task with the given ID from the DB and show a pre-filled
     * AlertDialog. On save, the row is updated and the search list refreshes.
     *
     * @param taskId the _id of the tapped row (= task_id column)
     */
    private void showEditDialog(int taskId) {
        // Fetch current task data so the form can be pre-filled
        Cursor c = db.getReadableDatabase().query(
            DBHelper.TABLE_TASKS, null,
            DBHelper.COL_TASK_ID + "=?",
            new String[]{String.valueOf(taskId)},
            null, null, null);

        if (c == null || !c.moveToFirst()) {
            Toast.makeText(this,"Task not found.",Toast.LENGTH_SHORT).show();
            return;
        }

        // Read current values
        String curTitle    = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_TITLE));
        String curDesc     = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_DESC));
        String curPriority = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_PRIORITY));
        String curStatus   = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_STATUS));
        String curDeadline = c.getString(c.getColumnIndexOrThrow(DBHelper.COL_DEADLINE));
        c.close();

        // Inflate the shared form
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_task_form, null);
        EditText etTitle    = form.findViewById(R.id.dlgTitle);
        EditText etDesc     = form.findViewById(R.id.dlgDesc);
        Spinner  spPriority = form.findViewById(R.id.dlgPriority);
        Spinner  spStatus   = form.findViewById(R.id.dlgStatus);
        EditText etDeadline = form.findViewById(R.id.dlgDeadline);

        // Pre-fill with current values
        etTitle.setText(curTitle);
        etDesc.setText(curDesc != null ? curDesc : "");
        etDeadline.setText(curDeadline != null ? curDeadline : "");

        // Priority spinner
        String[] priorities = {"High","Medium","Low"};
        ArrayAdapter<String> pa = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, priorities);
        pa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPriority.setAdapter(pa);
        for (int i=0; i<priorities.length; i++)
            if (priorities[i].equals(curPriority)) { spPriority.setSelection(i); break; }

        // Status spinner
        String[] statuses = {"Pending","In Progress","Completed"};
        ArrayAdapter<String> sa = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, statuses);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(sa);
        for (int i=0; i<statuses.length; i++)
            if (statuses[i].equals(curStatus)) { spStatus.setSelection(i); break; }

        new AlertDialog.Builder(this)
            .setTitle("Edit Task")
            .setView(form)
            .setPositiveButton("Save Changes", (dlg, which) -> {
                String newTitle = etTitle.getText().toString().trim();
                if (newTitle.isEmpty()) {
                    Toast.makeText(this,"Title is required.",Toast.LENGTH_SHORT).show();
                    return;
                }
                boolean ok = db.updateTask(taskId, newTitle,
                    etDesc.getText().toString().trim(),
                    spPriority.getSelectedItem().toString(),
                    spStatus.getSelectedItem().toString(),
                    etDeadline.getText().toString().trim());

                if (ok) {
                    Toast.makeText(this,"Task updated!",Toast.LENGTH_SHORT).show();
                    refreshResults();   // reflect changes immediately on search screen
                } else {
                    Toast.makeText(this,"Error updating task.",Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Phase 3 — DELETE
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Show a confirmation dialog before deleting the long-pressed task.
     * On confirm the row is deleted and the list refreshes immediately.
     *
     * @param taskId the _id of the long-pressed row (= task_id)
     */
    private void showDeleteDialog(int taskId) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task? This cannot be undone.")
            .setPositiveButton("Delete", (dlg, which) -> {
                boolean ok = db.deleteTask(taskId);
                if (ok) {
                    Toast.makeText(this,"Task deleted.",Toast.LENGTH_SHORT).show();
                    refreshResults();   // remove from list immediately
                } else {
                    Toast.makeText(this,"Error deleting task.",Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // ── Cleanup ───────────────────────────────────────────────────────────────
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adapter.getCursor() != null) adapter.getCursor().close();
    }
}
