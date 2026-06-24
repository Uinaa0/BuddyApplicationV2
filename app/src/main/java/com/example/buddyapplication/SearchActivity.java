package com.example.buddyapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    // Drawer Variables
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton btnMenu;

    // Search Variables
    EditText etSearchQuery;
    ListView lvSearchResultsList;
    DBHelper DB;
    List<Friend> searchResults;
    int currentUserId;
    Button btnHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // --- 1. DRAWER SETUP ---
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        navigationView.setNavigationItemSelectedListener(this);

        // --- 2. EXISTING SEARCH LOGIC ---
        DB = new DBHelper(this);
        etSearchQuery = findViewById(R.id.etSearchQuery);
        lvSearchResultsList = findViewById(R.id.lvSearchResultsList);
        btnHome = findViewById(R.id.btnBackToHome);
        searchResults = new ArrayList<>();

        // Get User ID
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String idStr = prefs.getString("userid", null);
        if (idStr != null) currentUserId = Integer.parseInt(idStr);

        // Text Watcher for "Live Search"
        etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Handle Click on Search Result -> Go to Details
        lvSearchResultsList.setOnItemClickListener((parent, view, position, id) -> {
            Friend selected = searchResults.get(position);
            Intent intent = new Intent(SearchActivity.this, FriendDetailsActivity.class);
            intent.putExtra("SELECTED_FRIEND", selected);
            startActivity(intent);
        });

        // Back Button Logic
        btnHome.setOnClickListener(view -> {
            Intent intent = new Intent(SearchActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void performSearch(String keyword) {
        searchResults.clear();
        List<String> displayNames = new ArrayList<>();

        Cursor cursor = DB.searchFriends(currentUserId, keyword);
        if (cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                // Map DB columns to Object (Indices based on your DBHelper)
                // 0:id, 1:user_id, 2:name, 3:gender, 4:phone, 5:email, 6-9:address
                int id = cursor.getInt(0);
                String name = cursor.getString(2);
                String gender = cursor.getString(3);
                String phone = cursor.getString(4);
                String email = cursor.getString(5);
                String a1 = cursor.getString(6);
                String a2 = cursor.getString(7);
                String a3 = cursor.getString(8);
                String a4 = cursor.getString(9);

                Friend f = new Friend(id, name, gender, phone, email, a1, a2, a3, a4);
                searchResults.add(f);
                displayNames.add(name + " (" + phone + ")");
            }
        }

        // Update List View
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayNames);
        lvSearchResultsList.setAdapter(adapter);
    }

    // --- DRAWER METHODS ---
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            startActivity(new Intent(SearchActivity.this, MainActivity.class));
            finish();
        } else if (id == R.id.nav_add) {
            startActivity(new Intent(SearchActivity.this, AddFriendActivity.class));
            finish();
        } else if (id == R.id.nav_search) {
            // Already here, close drawer
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(SearchActivity.this, ReportsActivity.class));
            finish();
        } else if (id == R.id.nav_logout) {
            getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(SearchActivity.this, LoginActivity.class));
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}