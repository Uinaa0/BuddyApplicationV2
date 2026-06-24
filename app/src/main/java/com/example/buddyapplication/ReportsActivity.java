package com.example.buddyapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    // Drawer Variables
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageButton btnMenu;

    // Report Variables
    private TextView tvMaleCount, tvFemaleCount, tvTotalFriends;
    private ListView lvStateDistribution;
    private PieChart pieChartGender;
    private BarChart barChartState;
    private Button btnBackToMain;

    DBHelper DB;
    int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        // --- 1. DRAWER SETUP ---
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        navigationView.setNavigationItemSelectedListener(this);

        // --- 2. EXISTING REPORT LOGIC ---
        DB = new DBHelper(this);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String idStr = prefs.getString("userid", null);
        if (idStr != null) {
            currentUserId = Integer.parseInt(idStr);
        }

        tvMaleCount = findViewById(R.id.tvMaleCount);
        tvFemaleCount = findViewById(R.id.tvFemaleCount);
        tvTotalFriends = findViewById(R.id.tvTotalFriends);
        lvStateDistribution = findViewById(R.id.lvStateDistribution);
        pieChartGender = findViewById(R.id.pieChartGender);
        barChartState = findViewById(R.id.barChartState);
        btnBackToMain = findViewById(R.id.btnBackToMain);

        updateReport();

        if (btnBackToMain != null) {
            btnBackToMain.setOnClickListener(v -> {
                startActivity(new Intent(ReportsActivity.this, MainActivity.class));
                finish();
            });
        }
    }

    private void updateReport() {
        int maleCount = 0;
        int femaleCount = 0;
        int totalCount = 0;
        HashMap<String, Integer> stateCounts = new HashMap<>();

        Cursor cursor = DB.getFriendsByUserId(currentUserId);

        if (cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                totalCount++;
                String gender = cursor.getString(3);
                String state = cursor.getString(9); // Address4 is column 9

                if ("Male".equalsIgnoreCase(gender)) maleCount++;
                else if ("Female".equalsIgnoreCase(gender)) femaleCount++;

                if (state == null || state.trim().isEmpty()) state = "Unknown";
                stateCounts.put(state, stateCounts.getOrDefault(state, 0) + 1);
            }
        }

        tvMaleCount.setText(String.valueOf(maleCount));
        tvFemaleCount.setText(String.valueOf(femaleCount));
        tvTotalFriends.setText(String.valueOf(totalCount));

        ArrayList<String> stateDisplayList = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : stateCounts.entrySet()) {
            stateDisplayList.add(entry.getKey() + ": " + entry.getValue());
        }
        lvStateDistribution.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, stateDisplayList));

        setupPieChart(maleCount, femaleCount);
        setupBarChart(stateCounts);
    }

    private void setupPieChart(int male, int female) {
        List<PieEntry> entries = new ArrayList<>();
        if (male > 0) entries.add(new PieEntry(male, "Male"));
        if (female > 0) entries.add(new PieEntry(female, "Female"));

        if (entries.isEmpty()) {
            pieChartGender.clear();
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "Gender Distribution");
        dataSet.setColors(new int[]{Color.BLUE, Color.MAGENTA});
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(16f);

        PieData data = new PieData(dataSet);
        pieChartGender.setData(data);
        pieChartGender.getDescription().setEnabled(false);
        pieChartGender.setCenterText("Gender Distribution");
        pieChartGender.animateY(1000);
        pieChartGender.invalidate();
    }

    private void setupBarChart(Map<String, Integer> stateCounts) {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;

        for (Map.Entry<String, Integer> entry : stateCounts.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        if (entries.isEmpty()) {
            barChartState.clear();
            return;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Friends by State");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);

        BarData data = new BarData(dataSet);
        barChartState.setData(data);

        XAxis xAxis = barChartState.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45);

        barChartState.getDescription().setEnabled(false);
        barChartState.animateY(1000);
        barChartState.invalidate();
    }

    // --- DRAWER METHODS ---
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            startActivity(new Intent(ReportsActivity.this, MainActivity.class));
            finish();
        } else if (id == R.id.nav_add) {
            startActivity(new Intent(ReportsActivity.this, AddFriendActivity.class));
            finish();
        } else if (id == R.id.nav_search) {
            startActivity(new Intent(ReportsActivity.this, SearchActivity.class));
            finish();
        } else if (id == R.id.nav_reports) {
            // Already here
        } else if (id == R.id.nav_logout) {
            getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(ReportsActivity.this, LoginActivity.class));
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