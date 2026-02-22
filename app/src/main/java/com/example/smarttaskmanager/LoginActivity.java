package com.example.smarttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * LoginActivity.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * Launch screen. Authenticates existing users and routes them to DashboardActivity.
 * Grader can use the pre-seeded admin account:
 *   Username : admin
 *   Password : Admin@123
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button   btnLogin, btnGoRegister;
    private DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db            = new DBHelper(this);
        etUsername    = findViewById(R.id.etUsername);
        etPassword    = findViewById(R.id.etPassword);
        btnLogin      = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);

        // ── Login button ──────────────────────────────────────────────────────
        btnLogin.setOnClickListener(v -> {
            String user = etUsername.getText().toString().trim();
            String pass = etPassword.getText().toString();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please enter username and password.", Toast.LENGTH_SHORT).show();
                return;
            }

            int userId = db.loginUser(user, pass);
            if (userId != -1) {
                // Success – launch Dashboard, pass user context
                Intent i = new Intent(this, DashboardActivity.class);
                i.putExtra("USER_ID",  userId);
                i.putExtra("USERNAME", user);
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, "Invalid username or password.", Toast.LENGTH_SHORT).show();
            }
        });

        // ── Register link ─────────────────────────────────────────────────────
        btnGoRegister.setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class)));
    }
}
