package com.example.buddyapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.activity.OnBackPressedCallback;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    // Drawer Variables
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton btnMenu;

    // Dashboard Variables
    RecyclerView recyclerView;
    FriendAdapter adapter;
    List<Friend> friendList;
    DBHelper DB;
    TextView tvEmptyState;

    Button btnSearch, btnReports;
    FloatingActionButton btnAddFriend;

    // Session
    SharedPreferences sharedPreferences;
    int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- SESSION CHECK ---
        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String userIdStr = sharedPreferences.getString("userid", null);
        if (userIdStr == null){
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }
        try {
            currentUserId = Integer.parseInt(userIdStr);
        } catch (NumberFormatException e) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // --- DRAWER SETUP ---
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        navigationView.setNavigationItemSelectedListener(this);

        // --- HANDLE BACK PRESS (Modern OnBackPressedDispatcher) ---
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

        // --- INITIALIZE VIEWS ---
        DB = new DBHelper(this);
        friendList = new ArrayList<>();
        recyclerView = findViewById(R.id.rvFriendsList);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnAddFriend = findViewById(R.id.btnAddFriend);

        btnSearch = findViewById(R.id.btnSearch);
        btnReports = findViewById(R.id.btnReports);

        // --- ADD CLICK LISTENERS ---
        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SearchActivity.class)));
        }
        if (btnReports != null) {
            btnReports.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ReportsActivity.class)));
        }
        if (btnAddFriend != null) {
            btnAddFriend.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddFriendActivity.class)));
        }

        // --- RECYCLERVIEW SETUP ---
        adapter = new FriendAdapter(friendList, friend -> {
            Intent intent = new Intent(MainActivity.this, FriendDetailsActivity.class);
            intent.putExtra("SELECTED_FRIEND", friend);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadDataFromDB();
    }

    // --- DRAWER NAVIGATION ---
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            // Already here
        } else if (id == R.id.nav_add) {
            startActivity(new Intent(MainActivity.this, AddFriendActivity.class));
        } else if (id == R.id.nav_search) {
            startActivity(new Intent(MainActivity.this, SearchActivity.class));
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(MainActivity.this, ReportsActivity.class));
        } else if (id == R.id.nav_logout) {
            sharedPreferences.edit().clear().apply();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDataFromDB();
    }

    private void loadDataFromDB() {
        friendList.clear();
        Cursor cursor = DB.getFriendsByUserId(currentUserId);
        if (cursor != null) {
            if (cursor.getCount() == 0) {
                tvEmptyState.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                tvEmptyState.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
                while (cursor.moveToNext()){
                    friendList.add(new Friend(
                            cursor.getInt(0), cursor.getString(2), cursor.getString(3),
                            cursor.getString(4), cursor.getString(5), cursor.getString(6),
                            cursor.getString(7), cursor.getString(8), cursor.getString(9)
                    ));
                }
                adapter.notifyDataSetChanged();
            }
            cursor.close();
        } else {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        }
    }
}