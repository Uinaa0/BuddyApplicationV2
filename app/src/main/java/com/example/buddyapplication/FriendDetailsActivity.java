package com.example.buddyapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class FriendDetailsActivity extends AppCompatActivity {

    Friend currentFriend;
    DBHelper DB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friend_details);

        DB = new DBHelper(this);

        // 1. Get the Friend Object sent from Main or Search
        if (getIntent().hasExtra("SELECTED_FRIEND")) {
            currentFriend = (Friend) getIntent().getSerializableExtra("SELECTED_FRIEND");
        }

        if (currentFriend == null) {
            Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 2. Setup Views
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvGender = findViewById(R.id.tvDetailGender);
        TextView tvPhone = findViewById(R.id.tvDetailPhone);
        TextView tvEmail = findViewById(R.id.tvDetailEmail);
        TextView tvAddress = findViewById(R.id.tvDetailAddress);

        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnBack = findViewById(R.id.btnBack);

        // 3. Fill Data
        tvName.setText(currentFriend.getName());
        tvGender.setText(currentFriend.getGender());
        tvPhone.setText(currentFriend.getPhone());
        tvEmail.setText(currentFriend.getEmail());

        String fullAddress = currentFriend.getAddress1() + ", " +
                currentFriend.getAddress2() + "\n" +
                currentFriend.getAddress3() + ", " +
                currentFriend.getAddress4();
        tvAddress.setText(fullAddress);

        // 4. Edit Button
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(FriendDetailsActivity.this, AddFriendActivity.class);
            // Pass the object to AddFriendActivity so it knows we are editing
            intent.putExtra("SELECTED_FRIEND", currentFriend);
            startActivity(intent);
            finish();
        });

        // 5. Delete Button
        btnDelete.setOnClickListener(v -> {
            boolean deleted = DB.deleteFriend(currentFriend.getId());
            if (deleted) {
                Toast.makeText(this, "Friend Deleted", Toast.LENGTH_SHORT).show();
                finish(); // Return to Main List
            } else {
                Toast.makeText(this, "Delete Failed", Toast.LENGTH_SHORT).show();
            }
        });

        // 6. Back Button
        btnBack.setOnClickListener(v -> finish());
    }
}