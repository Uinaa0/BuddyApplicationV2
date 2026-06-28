# 👥 Buddy Application

An Android friend-management app that lets you store, search, and visualize your friends' contact details — all stored locally on-device using SQLite.

---

## 📱 Features

- **User Authentication** — Register and log in with a username and password. Sessions are persisted across app restarts.
- **Forgot Password** — Recover your account by verifying your first registered friend's name as a security question.
- **Friend Management (CRUDS)**
  - ➕ Add a friend with name, gender, phone, email, and a 4-part address
  - 📋 View all friends in a scrollable list on the dashboard
  - 🔍 Search friends by name or phone number
  - ✏️ Edit friend details
  - 🗑️ Delete a friend
- **Reports & Analytics**
  - Total friend count
  - Gender breakdown (Male / Female counts)
  - **Pie chart** — Gender distribution
  - **Bar chart** — Friends grouped by state/region
- **Navigation Drawer** — Slide-out side menu for quick access to all sections

---

## 🧱 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| UI | XML Layouts, RecyclerView, DrawerLayout |
| Database | SQLite (via `SQLiteOpenHelper`) |
| Charts | [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) |
| Session | `SharedPreferences` |
| Min SDK | 24 (Android 7.0) |
| Target SDK | 36 |

---

## 🗂️ Project Structure

```
app/src/main/java/com/example/buddyapplication/
├── LoginActivity.java           # Entry point — login screen
├── SignupActivity.java           # New account registration
├── ForgotPasswordActivity.java   # Password recovery
├── MainActivity.java             # Dashboard — friends list
├── AddFriendActivity.java        # Add / edit a friend
├── FriendDetailsActivity.java    # View a single friend's details
├── SearchActivity.java           # Search friends by name or phone
├── ReportsActivity.java          # Analytics with charts
├── Friend.java                   # Friend data model
├── FriendAdapter.java            # RecyclerView adapter
└── DBHelper.java                 # SQLite database helper (CRUDS + auth)
```

---

## 🗄️ Database Schema

**USER table**

| Column | Type | Notes |
|---|---|---|
| `user_id` | INTEGER | Primary key, auto-increment |
| `username` | TEXT | Unique |
| `password` | TEXT | |
| `created_at` | TEXT | ISO date string |

**FRIEND table**

| Column | Type | Notes |
|---|---|---|
| `friend_id` | INTEGER | Primary key, auto-increment |
| `user_id` | INTEGER | Foreign key → USER |
| `name` | TEXT | |
| `gender` | TEXT | `Male` or `Female` |
| `phone` | TEXT | |
| `email` | TEXT | |
| `address1` | TEXT | Street / Unit |
| `address2` | TEXT | Area / Neighbourhood |
| `address3` | TEXT | City |
| `address4` | TEXT | State / Region |

---

## 🚀 Getting Started

### Prerequisites

- Android Studio (Ladybug or newer recommended)
- JDK 17 (required — see note below)
- Android device or emulator running API 24+

### Build & Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/Uinaa0/BuddyApplicationV2.git
   cd BuddyApplicationV2
   ```

2. **Open in Android Studio**
   File → Open → select the cloned folder.

3. **Set Gradle JDK to 17**
   Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK → **JDK 17**

   > ⚠️ **Important:** This project uses AGP 8.13.2 + Gradle 8.13, which require **JDK 17 or 21**. Using JDK 24/25 will cause a build error (`Type T not present`).

4. **Sync & Run**
   Click **Sync Now**, then press **▶ Run**.

---

## ⚙️ Build Configuration

| Property | Value |
|---|---|
| Android Gradle Plugin | 8.13.2 |
| Gradle | 8.13 |
| Kotlin | 2.0.21 |
| `compileSdk` | 36 |
| `minSdk` | 24 |
| `targetSdk` | 36 |

---

## 📄 License

This project is for educational purposes.
