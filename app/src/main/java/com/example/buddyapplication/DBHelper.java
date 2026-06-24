package com.example.buddyapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DBNAME = "BuddyApp.db";

    public DBHelper(Context context) {
        super(context, DBNAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase MyDB) {
        // 1. User Table (Login/Signup)
        MyDB.execSQL("CREATE TABLE USER (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "password TEXT, " +
                "created_at TEXT)");

        // 2. Friend Table (CRUDS)
        MyDB.execSQL("CREATE TABLE FRIEND (" +
                "friend_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "name TEXT, " +
                "gender TEXT, " +
                "phone TEXT, " +
                "email TEXT, " +
                "address1 TEXT, " +
                "address2 TEXT, " +
                "address3 TEXT, " +
                "address4 TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES USER(user_id))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase MyDB, int i, int i1) {
        MyDB.execSQL("DROP TABLE IF EXISTS USER");
        MyDB.execSQL("DROP TABLE IF EXISTS FRIEND");
        onCreate(MyDB);
    }

    // --- USER METHODS ---
    public Boolean insertUser(String username, String password) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("username", username);
        contentValues.put("password", password);
        contentValues.put("created_at", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
        long result = MyDB.insert("USER", null, contentValues);
        return result != -1;
    }

    public Boolean checkUsername(String username) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT * FROM USER WHERE username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public Boolean checkUsernamePassword(String username, String password) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT * FROM USER WHERE username = ? AND password = ?", new String[]{username, password});
        boolean ok = cursor.getCount() > 0;
        cursor.close();
        return ok;
    }

    public int getUserId(String username) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT user_id FROM USER WHERE username = ?", new String[]{username});
        int id = -1;
        if (cursor.moveToFirst()) id = cursor.getInt(0);
        cursor.close();
        return id;
    }

    // --- CRUDS METHODS ---

    // 1. CREATE
    public boolean insertFriend(int userId, String name, String gender, String phone, String email, String a1, String a2, String a3, String a4) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("name", name);
        cv.put("gender", gender);
        cv.put("phone", phone);
        cv.put("email", email);
        cv.put("address1", a1);
        cv.put("address2", a2);
        cv.put("address3", a3);
        cv.put("address4", a4);
        return MyDB.insert("FRIEND", null, cv) != -1;
    }

    // 2. READ (Get All for User)
    public Cursor getFriendsByUserId(int userId) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        return MyDB.rawQuery("SELECT * FROM FRIEND WHERE user_id = ?", new String[]{String.valueOf(userId)});
    }

    // 3. UPDATE
    public boolean updateFriend(int friendId, String name, String gender, String phone, String email, String a1, String a2, String a3, String a4) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("gender", gender);
        cv.put("phone", phone);
        cv.put("email", email);
        cv.put("address1", a1);
        cv.put("address2", a2);
        cv.put("address3", a3);
        cv.put("address4", a4);
        return MyDB.update("FRIEND", cv, "friend_id=?", new String[]{String.valueOf(friendId)}) > 0;
    }

    // 4. DELETE
    public boolean deleteFriend(int friendId) {
        SQLiteDatabase MyDB = this.getWritableDatabase();
        return MyDB.delete("FRIEND", "friend_id=?", new String[]{String.valueOf(friendId)}) > 0;
    }

    // 5. SEARCH
    public Cursor searchFriends(int userId, String keyword) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        String query = "SELECT * FROM FRIEND WHERE user_id = ? AND (name LIKE ? OR phone LIKE ?)";
        String likeArgs = "%" + keyword + "%";
        return MyDB.rawQuery(query, new String[]{String.valueOf(userId), likeArgs, likeArgs});
    }

    // 6. REPORTS (Total Count)
    public int getTotalFriends(int userId) {
        SQLiteDatabase MyDB = this.getReadableDatabase();
        Cursor cursor = MyDB.rawQuery("SELECT count(*) FROM FRIEND WHERE user_id = ?", new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // ===============================
    // FORGOT PASSWORD SUPPORT
    // ===============================

    // Get user_id by username (returns null if not found)
    public Integer getUserIdByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT user_id FROM USER WHERE username = ?",
                new String[]{username}
        );

        Integer userId = null;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        return userId;
    }

    // Get FIRST friend name for that user (earliest friend_id)
    public String getFirstFriendName(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT name FROM FRIEND WHERE user_id = ? ORDER BY friend_id ASC LIMIT 1",
                new String[]{String.valueOf(userId)}
        );

        String name = null;
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }

    // Update password by user_id
    public boolean updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("password", newPassword);

        int result = db.update(
                "USER",
                cv,
                "user_id = ?",
                new String[]{String.valueOf(userId)}
        );

        return result > 0;
    }
}
