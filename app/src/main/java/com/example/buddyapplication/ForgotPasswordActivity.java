package com.example.buddyapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    EditText etUsername, etFirstFriend, etNewPass, etConfirmPass;
    Button btnVerifyUsername, btnVerifyFriend, btnReset;
    LinearLayout layoutFriendCheck, layoutResetPass;
    TextView tvBackToLogin;
    ScrollView scrollForgot;

    DBHelper DB;

    int attemptsLeft = 3;
    int userId = -1;
    String realFirstFriend = null;
    boolean friendVerified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        DB = new DBHelper(this);

        // ScrollView
        scrollForgot = findViewById(R.id.scrollForgot);

        // Inputs
        etUsername = findViewById(R.id.etUsername);
        etFirstFriend = findViewById(R.id.etFirstFriend);
        etNewPass = findViewById(R.id.etNewPass);
        etConfirmPass = findViewById(R.id.etConfirmPass);

        // Buttons
        btnVerifyUsername = findViewById(R.id.btnVerifyUsername);
        btnVerifyFriend = findViewById(R.id.btnVerifyFriend);
        btnReset = findViewById(R.id.btnReset);

        // Layout sections
        layoutFriendCheck = findViewById(R.id.layoutFriendCheck);
        layoutResetPass = findViewById(R.id.layoutResetPass);

        // Back
        tvBackToLogin = findViewById(R.id.tvBackToLogin);

        layoutFriendCheck.setVisibility(View.GONE);
        layoutResetPass.setVisibility(View.GONE);

        // ✅ Auto-scroll when any field is focused (prevents keyboard overlap)
        setupAutoScroll(etUsername);
        setupAutoScroll(etFirstFriend);
        setupAutoScroll(etNewPass);
        setupAutoScroll(etConfirmPass);

        btnVerifyUsername.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();

            if (username.isEmpty()) {
                Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show();
                return;
            }

            Integer id = DB.getUserIdByUsername(username);
            if (id == null) {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                return;
            }

            userId = id;
            realFirstFriend = DB.getFirstFriendName(userId);

            if (realFirstFriend == null || realFirstFriend.trim().isEmpty()) {
                Toast.makeText(this, "No friends found. Add at least 1 friend first.", Toast.LENGTH_LONG).show();
                return;
            }

            layoutFriendCheck.setVisibility(View.VISIBLE);

            // scroll down to friend section
            scrollToView(layoutFriendCheck);

            Toast.makeText(this, "Username verified. Enter FIRST friend name.", Toast.LENGTH_SHORT).show();
        });

        btnVerifyFriend.setOnClickListener(v -> {
            if (userId == -1) {
                Toast.makeText(this, "Verify username first", Toast.LENGTH_SHORT).show();
                return;
            }

            if (friendVerified) {
                Toast.makeText(this, "Already verified. Reset password now.", Toast.LENGTH_SHORT).show();
                return;
            }

            String inputFriend = etFirstFriend.getText().toString().trim();
            if (inputFriend.isEmpty()) {
                Toast.makeText(this, "Enter your first friend name", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean correct = inputFriend.equalsIgnoreCase(realFirstFriend.trim());
            if (correct) {
                friendVerified = true;
                layoutResetPass.setVisibility(View.VISIBLE);

                // scroll down to reset section
                scrollToView(layoutResetPass);

                Toast.makeText(this, "Verified! Now reset your password.", Toast.LENGTH_SHORT).show();
            } else {
                attemptsLeft--;
                Toast.makeText(this, "Wrong friend name. Attempts left: " + attemptsLeft, Toast.LENGTH_SHORT).show();

                if (attemptsLeft <= 0) {
                    btnVerifyFriend.setEnabled(false);
                    btnVerifyUsername.setEnabled(false);
                    Toast.makeText(this, "Too many attempts. Try again later.", Toast.LENGTH_LONG).show();
                }
            }
        });

        btnReset.setOnClickListener(v -> {
            if (userId == -1 || !friendVerified) {
                Toast.makeText(this, "Please verify first", Toast.LENGTH_SHORT).show();
                return;
            }

            String p1 = etNewPass.getText().toString();
            String p2 = etConfirmPass.getText().toString();

            if (p1.isEmpty() || p2.isEmpty()) {
                Toast.makeText(this, "Please fill both password fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!p1.equals(p2)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = DB.updatePassword(userId, p1);
            if (success) {
                Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
            }
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void setupAutoScroll(View target) {
        target.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                scrollForgot.post(() -> scrollForgot.smoothScrollTo(0, v.getTop()));
            }
        });
    }

    private void scrollToView(View v) {
        scrollForgot.post(() -> scrollForgot.smoothScrollTo(0, v.getTop()));
    }
}
