package com.example.buddyapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.activity.OnBackPressedCallback;

import com.google.android.material.navigation.NavigationView;

public class AddFriendActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    // Drawer Variables
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton btnMenu;

    // Form Variables
    EditText etName, etPhone, etEmail, etAddress1, etAddress2, etAddress3, etAddress4;
    RadioGroup rgGender;
    RadioButton rbMale, rbFemale;
    Button btnSave, btnCancel;
    TextView tvTitle;

    DBHelper DB;
    SharedPreferences preferences;
    Friend friendToEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_friend);

        // --- DRAWER INIT ---
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        btnMenu = findViewById(R.id.btnMenu);

        // Menu Button Click
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        // Navigation Listener
        navigationView.setNavigationItemSelectedListener(this);

        // --- HANDLE BACK PRESS (Modern) ---
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        // --- ORIGINAL LOGIC ---
        DB = new DBHelper(this);
        preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        tvTitle = findViewById(R.id.add_new_friend_title);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etAddress1 = findViewById(R.id.etAddress1);
        etAddress2 = findViewById(R.id.etAddress2);
        etAddress3 = findViewById(R.id.etAddress3);
        etAddress4 = findViewById(R.id.etAddress4);
        rgGender = findViewById(R.id.rgGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Check if Editing
        if (getIntent().hasExtra("SELECTED_FRIEND")) {
            friendToEdit = (Friend) getIntent().getSerializableExtra("SELECTED_FRIEND");
        }

        // Fill Data if Editing
        if (friendToEdit != null) {
            tvTitle.setText("Edit Friend");
            btnSave.setText("Update Friend");

            etName.setText(friendToEdit.getName());
            etPhone.setText(friendToEdit.getPhone());
            etEmail.setText(friendToEdit.getEmail());
            etAddress1.setText(friendToEdit.getAddress1());
            etAddress2.setText(friendToEdit.getAddress2());
            etAddress3.setText(friendToEdit.getAddress3());
            etAddress4.setText(friendToEdit.getAddress4());

            if (friendToEdit.getGender().equalsIgnoreCase("Male")) {
                rbMale.setChecked(true);
            } else if (friendToEdit.getGender().equalsIgnoreCase("Female")) {
                rbFemale.setChecked(true);
            }
        }

        // Save Logic
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String addr1 = etAddress1.getText().toString().trim();
            String addr2 = etAddress2.getText().toString().trim();
            String addr3 = etAddress3.getText().toString().trim();
            String addr4 = etAddress4.getText().toString().trim(); // State

            String gender = "";
            if (rbMale.isChecked()) gender = "Male";
            else if (rbFemale.isChecked()) gender = "Female";

            // --- VALIDATION CHECKS ---

            // 1. Check Essential Fields (Name, Phone, and State)
            if (name.isEmpty() || phone.isEmpty() || addr4.isEmpty()) {
                Toast.makeText(this, "Please fill in Name, Phone, and State!", Toast.LENGTH_LONG).show();
                return; // Stop here
            }

            // 2. Check Gender (Pie Chart needs this)
            if (gender.isEmpty()) {
                Toast.makeText(this, "Please select a Gender!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3. Check Email Format (Must contain '@' and '.')
            if (!email.isEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Invalid Email Address format!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 4. Check Phone Length (Optional, e.g., must be at least 9 digits)
            if (phone.length() < 10 || phone.length() > 11) {
                Toast.makeText(this, "Phone number must be 10 or 11 digits!", Toast.LENGTH_SHORT).show();
                return;
            }

            // --- DATABASE OPERATIONS ---
            if (friendToEdit != null) {
                // UPDATE EXISTING FRIEND
                boolean success = DB.updateFriend(
                        friendToEdit.getId(),
                        name, gender, phone, email, addr1, addr2, addr3, addr4
                );

                if (success) {
                    Toast.makeText(this, "Friend Updated Successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(this, "Failed to Update Friend", Toast.LENGTH_SHORT).show();
                }

            } else {
                // INSERT NEW FRIEND
                String userIdStr = preferences.getString("userid", null);
                if (userIdStr != null) {
                    int userId = Integer.parseInt(userIdStr);
                    boolean success = DB.insertFriend(userId, name, gender, phone, email, addr1, addr2, addr3, addr4);

                    if (success) {
                        Toast.makeText(this, "New Friend Added!", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to Add Friend", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    // --- DRAWER METHODS ---
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            startActivity(new Intent(AddFriendActivity.this, MainActivity.class));
            finish();
        } else if (id == R.id.nav_add) {
            // Already here, close drawer
        } else if (id == R.id.nav_search) {
            startActivity(new Intent(AddFriendActivity.this, SearchActivity.class));
            finish();
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(AddFriendActivity.this, ReportsActivity.class));
            finish();
        } else if (id == R.id.nav_logout) {
            preferences.edit().clear().apply();
            startActivity(new Intent(AddFriendActivity.this, LoginActivity.class));
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}