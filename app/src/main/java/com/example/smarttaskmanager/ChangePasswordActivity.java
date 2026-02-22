package com.example.smarttaskmanager;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * ChangePasswordActivity.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * Allows a logged-in user to update their password.
 * Unchanged from Phase 2.
 */
public class ChangePasswordActivity extends AppCompatActivity {

    private EditText etCurrent, etNew, etConfirm;
    private Button   btnUpdate, btnCancel;
    private DBHelper db;
    private int      userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
        setTitle("Change Password");

        db      = new DBHelper(this);
        userId  = getIntent().getIntExtra("USER_ID",-1);
        if (userId==-1){ Toast.makeText(this,"Session error.",Toast.LENGTH_SHORT).show(); finish(); return; }

        etCurrent = findViewById(R.id.etCurrentPass);
        etNew     = findViewById(R.id.etNewPass);
        etConfirm = findViewById(R.id.etConfirmPass);
        btnUpdate = findViewById(R.id.btnUpdatePass);
        btnCancel = findViewById(R.id.btnCancelPass);

        btnUpdate.setOnClickListener(v -> {
            String cur  = etCurrent.getText().toString();
            String nw   = etNew.getText().toString();
            String conf = etConfirm.getText().toString();

            if (cur.isEmpty()||nw.isEmpty()||conf.isEmpty()){
                Toast.makeText(this,"Fill in all fields.",Toast.LENGTH_SHORT).show(); return; }

            PasswordUtils.ValidationResult vr = PasswordUtils.validatePassword(nw);
            if (!vr.isValid){ Toast.makeText(this,vr.errorMessage,Toast.LENGTH_LONG).show(); return; }

            if (!nw.equals(conf)){
                Toast.makeText(this,"New passwords do not match.",Toast.LENGTH_SHORT).show(); return; }

            if (nw.equals(cur)){
                Toast.makeText(this,"New password must differ from current.",Toast.LENGTH_SHORT).show(); return; }

            if (db.updatePassword(userId,cur,nw)){
                Toast.makeText(this,"Password updated!",Toast.LENGTH_LONG).show(); finish();
            } else {
                Toast.makeText(this,"Current password is incorrect.",Toast.LENGTH_LONG).show();
            }
        });

        btnCancel.setOnClickListener(v -> finish());
    }
}
