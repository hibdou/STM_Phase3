package com.example.smarttaskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * RegisterActivity.java  –  SmartTaskManager Phase 3
 * Student: Hibtall Dousa
 *
 * User registration screen with live password-strength indicator and five
 * complexity rule labels. Unchanged from Phase 2.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText    etUser, etEmail, etPass, etConfirm;
    private Button      btnRegister, btnGoLogin;
    private ProgressBar pbStrength;
    private TextView    tvStrength, tvRLen, tvRUpper, tvRLower, tvRDigit, tvRSpecial;
    private DBHelper    db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        setTitle("Create Account");

        db           = new DBHelper(this);
        etUser       = findViewById(R.id.etRegUsername);
        etEmail      = findViewById(R.id.etRegEmail);
        etPass       = findViewById(R.id.etRegPassword);
        etConfirm    = findViewById(R.id.etRegConfirm);
        btnRegister  = findViewById(R.id.btnRegister);
        btnGoLogin   = findViewById(R.id.btnGoLogin);
        pbStrength   = findViewById(R.id.pbStrength);
        tvStrength   = findViewById(R.id.tvStrengthLabel);
        tvRLen       = findViewById(R.id.tvRuleLen);
        tvRUpper     = findViewById(R.id.tvRuleUpper);
        tvRLower     = findViewById(R.id.tvRuleLower);
        tvRDigit     = findViewById(R.id.tvRuleDigit);
        tvRSpecial   = findViewById(R.id.tvRuleSpecial);

        // Live strength meter
        etPass.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int i,int c,int a){}
            @Override public void afterTextChanged(Editable e){}
            @Override public void onTextChanged(CharSequence s,int i,int b,int c){ updateStrength(s.toString()); }
        });

        btnRegister.setOnClickListener(v -> attemptRegister());
        btnGoLogin.setOnClickListener(v -> { startActivity(new Intent(this, LoginActivity.class)); finish(); });
    }

    private void attemptRegister() {
        String user = etUser.getText().toString().trim();
        String email= etEmail.getText().toString().trim();
        String pass = etPass.getText().toString();
        String conf = etConfirm.getText().toString();

        if (user.isEmpty()||email.isEmpty()||pass.isEmpty()||conf.isEmpty()) {
            Toast.makeText(this,"All fields are required.",Toast.LENGTH_SHORT).show(); return; }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this,"Enter a valid email address.",Toast.LENGTH_SHORT).show(); return; }
        if (!pass.equals(conf)) {
            Toast.makeText(this,"Passwords do not match.",Toast.LENGTH_SHORT).show(); return; }

        PasswordUtils.ValidationResult vr = PasswordUtils.validatePassword(pass);
        if (!vr.isValid) { Toast.makeText(this,vr.errorMessage,Toast.LENGTH_LONG).show(); return; }

        if (db.registerUser(user, email, pass)) {
            Toast.makeText(this,"Account created! Please log in.",Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class)); finish();
        } else {
            Toast.makeText(this,"Username or email already registered.",Toast.LENGTH_LONG).show();
        }
    }

    private void updateStrength(String pw) {
        boolean l = pw.length()>=8, u = pw.matches(".*[A-Z].*"),
                lo= pw.matches(".*[a-z].*"), d = pw.matches(".*[0-9].*"),
                sp= pw.matches(".*[!@#$%^&*()\\-_=+\\[\\]{};:'\",.<>?/\\\\|`~].*");
        setRule(tvRLen,l); setRule(tvRUpper,u); setRule(tvRLower,lo); setRule(tvRDigit,d); setRule(tvRSpecial,sp);
        int s=(l?1:0)+(u?1:0)+(lo?1:0)+(d?1:0)+(sp?1:0);
        pbStrength.setProgress(s*20);
        String[] lbs={"","Weak","Fair","Fair","Good","Strong ✓"};
        int[]    cls={android.R.color.darker_gray,android.R.color.holo_red_light,
                      android.R.color.holo_orange_light,android.R.color.holo_orange_light,
                      android.R.color.holo_blue_light,android.R.color.holo_green_dark};
        if(s>0){ tvStrength.setText(lbs[s]); tvStrength.setTextColor(getColor(cls[s])); }
    }
    private void setRule(TextView tv, boolean ok){
        tv.setTextColor(getColor(ok?android.R.color.holo_green_dark:android.R.color.darker_gray)); }
}
