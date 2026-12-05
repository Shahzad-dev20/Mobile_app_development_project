package com.dayora.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public final class DayoraDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "dayora.db";
    private static final int DB_VERSION = 1;
    public DayoraDatabase(Context context) { super(context, DB_NAME, null, DB_VERSION); }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, email TEXT NOT NULL UNIQUE, username TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL, created_at TEXT NOT NULL)");
        db.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL DEFAULT 1, title TEXT NOT NULL, description TEXT, category TEXT NOT NULL DEFAULT 'Personal', priority TEXT NOT NULL DEFAULT 'Medium', due_date TEXT, due_time TEXT, reminder_time TEXT, is_completed INTEGER NOT NULL DEFAULT 0, created_at TEXT NOT NULL, updated_at TEXT NOT NULL, FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE notes (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL DEFAULT 1, title TEXT NOT NULL, content TEXT, created_at TEXT NOT NULL, updated_at TEXT NOT NULL, FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE preferences (key TEXT PRIMARY KEY, value TEXT NOT NULL)");
        db.execSQL("CREATE TABLE streak_history (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, day TEXT NOT NULL, completed_count INTEGER NOT NULL DEFAULT 0, UNIQUE(user_id,day), FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
        db.execSQL("CREATE TABLE focus_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, started_at TEXT NOT NULL, duration_seconds INTEGER NOT NULL, completed INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE)");
        db.execSQL("CREATE INDEX tasks_completion_idx ON tasks(is_completed)");
        db.execSQL("CREATE INDEX tasks_due_date_idx ON tasks(due_date)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    private long activeUserId = 1;
    @Override public void onConfigure(SQLiteDatabase db) { super.onConfigure(db); db.setForeignKeyConstraintsEnabled(true); }
    public void setActiveUserId(long id) { activeUserId = Math.max(1, id); }
    public long createUser(String name, String email, String username, String password) {
        byte[] salt = new byte[16]; new java.security.SecureRandom().nextBytes(salt);
        String encoded = android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP) + ":" + hashPassword(password, salt);
        ContentValues values = new ContentValues(); values.put("name", name.trim()); values.put("email", email.trim().toLowerCase(Locale.ROOT)); values.put("username", username.trim()); values.put("password_hash", encoded); values.put("created_at", now());
        try { return getWritableDatabase().insertOrThrow("users", null, values); } catch (android.database.SQLException ex) { return -1; }
    }
    public int updateUser(String name, String email) {
        ContentValues values = new ContentValues(); values.put("name", name.trim()); values.put("email", email.trim().toLowerCase(Locale.ROOT));
        try { return getWritableDatabase().update("users", values, "id=?", new String[]{String.valueOf(activeUserId)}); } catch (android.database.SQLException ex) { return -1; }
    }
    public void clearUserData() {
        SQLiteDatabase db = getWritableDatabase(); db.beginTransaction();
        try { db.delete("tasks", "user_id=?", new String[]{String.valueOf(activeUserId)}); db.delete("notes", "user_id=?", new String[]{String.valueOf(activeUserId)}); db.delete("focus_sessions", "user_id=?", new String[]{String.valueOf(activeUserId)}); db.delete("streak_history", "user_id=?", new String[]{String.valueOf(activeUserId)}); db.setTransactionSuccessful(); }
        finally { db.endTransaction(); }
    }
    public User authenticate(String identity, String password) {
        try (Cursor c = getReadableDatabase().query("users", new String[]{"id", "name", "email", "username", "password_hash"}, "email=? OR username=?", new String[]{identity.trim().toLowerCase(Locale.ROOT), identity.trim()}, null, null, null, "1")) {
            if (!c.moveToFirst()) return null;
            String[] parts = c.getString(4).split(":", 2); if (parts.length != 2) return null;
            byte[] salt = android.util.Base64.decode(parts[0], android.util.Base64.NO_WRAP);
            if (!java.security.MessageDigest.isEqual(parts[1].getBytes(java.nio.charset.StandardCharsets.UTF_8), hashPassword(password, salt).getBytes(java.nio.charset.StandardCharsets.UTF_8))) return null;
            return new User(c.getLong(0), c.getString(1), c.getString(2), c.getString(3));
        }
    }
    private String hashPassword(String password, byte[] salt) {
        try { javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(password.toCharArray(), salt, 120000, 256); byte[] result = javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); spec.clearPassword(); return android.util.Base64.encodeToString(result, android.util.Base64.NO_WRAP); }
        catch (java.security.GeneralSecurityException ex) { throw new IllegalStateException("Password hashing unavailable", ex); }
    }
    public static final class User { public final long id; public final String name, email, username; public User(long id, String name, String email, String username) { this.id=id; this.name=name; this.email=email; this.username=username; } }
    private String now() { return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(new Date()); }
    public long saveTask(long id, String title, String description, String category, String priority, String dueDate, String dueTime, String reminderTime) {
        SQLiteDatabase db = getWritableDatabase(); String stamp = now(); ContentValues v = new ContentValues();
        v.put("title", title.trim()); v.put("description", description.trim()); v.put("category", category); v.put("priority", priority);
        v.put("due_date", dueDate); v.put("due_time", dueTime); v.put("reminder_time", reminderTime); v.put("updated_at", stamp);
        if (id == 0) { v.put("user_id", activeUserId); v.put("created_at", stamp); return db.insertOrThrow("tasks", null, v); }
        return db.update("tasks", v, "id=? AND user_id=?", new String[]{String.valueOf(id),String.valueOf(activeUserId)}) == 1 ? id : -1;
    }
    public ArrayList<Task> tasks(String filter, String search) {
        ArrayList<Task> out = new ArrayList<>(); String where = "1=1";
        if ("Pending".equals(filter)) where += " AND is_completed=0";
        if ("Completed".equals(filter)) where += " AND is_completed=1";
        where += " AND user_id=?";
        if (search != null && !search.trim().isEmpty()) where += " AND (title LIKE ? OR description LIKE ?)";
        String[] args = search == null || search.trim().isEmpty() ? new String[]{String.valueOf(activeUserId)} : new String[]{String.valueOf(activeUserId),"%"+search.trim()+"%", "%"+search.trim()+"%"};
        try (Cursor c = getReadableDatabase().query("tasks", null, where, args, null, null, "is_completed ASC, CASE WHEN due_date IS NULL OR due_date='' THEN 1 ELSE 0 END, due_date ASC, created_at DESC")) {
            while (c.moveToNext()) out.add(readTask(c));
        }
        return out;
    }
    private Task readTask(Cursor c) { return new Task(c.getLong(c.getColumnIndexOrThrow("id")), c.getString(c.getColumnIndexOrThrow("title")), c.getString(c.getColumnIndexOrThrow("description")), c.getString(c.getColumnIndexOrThrow("category")), c.getString(c.getColumnIndexOrThrow("priority")), c.getString(c.getColumnIndexOrThrow("due_date")), c.getString(c.getColumnIndexOrThrow("due_time")), c.getString(c.getColumnIndexOrThrow("reminder_time")), c.getInt(c.getColumnIndexOrThrow("is_completed")) == 1); }
    public Task taskById(long id) { try (Cursor c = getReadableDatabase().query("tasks", null, "id=? AND user_id=?", new String[]{String.valueOf(id), String.valueOf(activeUserId)}, null, null, null)) { return c.moveToFirst() ? readTask(c) : null; } }
    public void setCompleted(long id, boolean completed) { ContentValues v = new ContentValues(); v.put("is_completed", completed ? 1 : 0); v.put("updated_at", now()); getWritableDatabase().update("tasks", v, "id=? AND user_id=?", new String[]{String.valueOf(id),String.valueOf(activeUserId)}); }
    public void deleteTask(long id) { getWritableDatabase().delete("tasks", "id=? AND user_id=?", new String[]{String.valueOf(id),String.valueOf(activeUserId)}); }
    public int[] taskCounts() { int[] counts = new int[3]; try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*), COALESCE(SUM(is_completed),0) FROM tasks WHERE user_id=?", new String[]{String.valueOf(activeUserId)})) { if (c.moveToFirst()) { counts[0]=c.getInt(0); counts[1]=c.getInt(1); counts[2]=counts[0]-counts[1]; } } return counts; }
    public int overdueCount() { try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM tasks WHERE user_id=? AND is_completed=0 AND due_date<>'' AND due_date < date('now','localtime')", new String[]{String.valueOf(activeUserId)})) { return c.moveToFirst()?c.getInt(0):0; } }
    public void saveFocusSession(long durationSeconds, boolean completed) {
        ContentValues values = new ContentValues(); values.put("user_id", activeUserId); values.put("started_at", now()); values.put("duration_seconds", Math.max(0, durationSeconds)); values.put("completed", completed ? 1 : 0);
        getWritableDatabase().insertOrThrow("focus_sessions", null, values);
    }
    public int completedFocusSessions() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM focus_sessions WHERE user_id=? AND completed=1", new String[]{String.valueOf(activeUserId)})) { return c.moveToFirst() ? c.getInt(0) : 0; }
    }

    public long saveNote(long id, String title, String content) {
        String stamp=now(); ContentValues v=new ContentValues(); v.put("title",title.trim()); v.put("content",content.trim()); v.put("updated_at",stamp);
        if(id==0){v.put("user_id",activeUserId);v.put("created_at",stamp); return getWritableDatabase().insertOrThrow("notes",null,v);}
        return getWritableDatabase().update("notes",v,"id=? AND user_id=?",new String[]{String.valueOf(id),String.valueOf(activeUserId)})==1?id:-1;
    }
    public ArrayList<Note> notes(String search) {
        ArrayList<Note> out=new ArrayList<>(); String where="1=1"; String[] args=null;
        where="user_id=?";args=new String[]{String.valueOf(activeUserId)};
        if(search!=null&&!search.trim().isEmpty()){where+=" AND (title LIKE ? OR content LIKE ?)";args=new String[]{String.valueOf(activeUserId),"%"+search.trim()+"%","%"+search.trim()+"%"};}
        try(Cursor c=getReadableDatabase().query("notes",null,where,args,null,null,"updated_at DESC")){while(c.moveToNext())out.add(new Note(c.getLong(c.getColumnIndexOrThrow("id")),c.getString(c.getColumnIndexOrThrow("title")),c.getString(c.getColumnIndexOrThrow("content"))));} return out;
    }
    public void deleteNote(long id){getWritableDatabase().delete("notes","id=? AND user_id=?",new String[]{String.valueOf(id),String.valueOf(activeUserId)});}
    public static final class Task { public final long id; public final String title,description,category,priority,dueDate,dueTime,reminderTime; public final boolean completed; public Task(long id,String title,String description,String category,String priority,String dueDate,String dueTime,String reminderTime,boolean completed){this.id=id;this.title=title;this.description=description;this.category=category;this.priority=priority;this.dueDate=dueDate;this.dueTime=dueTime;this.reminderTime=reminderTime;this.completed=completed;} }
    public static final class Note { public final long id; public final String title,content; public Note(long id,String title,String content){this.id=id;this.title=title;this.content=content;} }
}
