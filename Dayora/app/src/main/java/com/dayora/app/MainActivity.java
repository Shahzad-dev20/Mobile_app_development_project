package com.dayora.app;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.drawerlayout.widget.DrawerLayout;
import com.dayora.app.data.DayoraDatabase;
import com.dayora.app.ui.AboutFragment;
import com.dayora.app.ui.AuthFragment;
import com.dayora.app.ui.DashboardFragment;
import com.dayora.app.ui.HomeFragment;
import com.dayora.app.ui.ProfileFragment;
import com.dayora.app.ui.SettingsFragment;
import com.dayora.app.ui.NotesFragment;
import com.dayora.app.ui.TasksFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private DayoraDatabase database;
    private DrawerLayout drawer;
    private MaterialToolbar toolbar;
    private final android.os.Handler launchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable launchNext = () -> {
        if (isFinishing() || isDestroyed()) return;
        long userId = getSharedPreferences("dayora_session", MODE_PRIVATE).getLong("user_id", 0);
        if (userId > 0) show("Home");
        else if (!getSharedPreferences("dayora_settings", MODE_PRIVATE).getBoolean("onboarding_complete", false)) showOnboarding();
        else showAuthentication();
    };
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String savedTheme = getSharedPreferences("dayora_settings", MODE_PRIVATE).getString("theme", "System");
        androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode("Light".equals(savedTheme) ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO : "Dark".equals(savedTheme) ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        setContentView(R.layout.activity_main);
        database = new DayoraDatabase(this);
        drawer = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.toolbar);
        NavigationView navigation = findViewById(R.id.navigation_view);
        navigation.setNavigationItemSelectedListener(this);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.drawer_open, R.string.drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        toolbar.setNavigationIcon(R.drawable.ic_menu);
        android.content.SharedPreferences session = getSharedPreferences("dayora_session", MODE_PRIVATE);
        long userId = session.getLong("user_id", 0);
        if (userId > 0) database.setActiveUserId(userId);
        if (state == null) {
            showSplash();
            launchHandler.postDelayed(launchNext, 900);
        }
    }
    private void showSplash() {
        findViewById(R.id.navigation_view).setVisibility(View.GONE);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        toolbar.setTitle(""); toolbar.setNavigationIcon(null);
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new com.dayora.app.ui.SplashFragment()).commit();
    }
    private void showOnboarding() {
        findViewById(R.id.navigation_view).setVisibility(View.GONE);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        toolbar.setTitle("Welcome"); toolbar.setNavigationIcon(null);
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new com.dayora.app.ui.OnboardingFragment()).commit();
    }
    public void onboardingComplete() {
        getSharedPreferences("dayora_settings", MODE_PRIVATE).edit().putBoolean("onboarding_complete", true).apply();
        showAuthentication();
    }
    public DayoraDatabase database() { return database; }
    public void onAuthenticated(DayoraDatabase.User user) {
        getSharedPreferences("dayora_session", MODE_PRIVATE).edit().putLong("user_id", user.id).putString("display_name", user.name).putString("email", user.email).apply();
        database.setActiveUserId(user.id);
        findViewById(R.id.navigation_view).setVisibility(View.VISIBLE);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        toolbar.setNavigationIcon(R.drawable.ic_menu);
        show("Home");
    }
    private void showAuthentication() {
        findViewById(R.id.navigation_view).setVisibility(View.GONE);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        toolbar.setTitle("Dayora"); toolbar.setNavigationIcon(null);
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new AuthFragment()).commit();
    }
    public void signOut() {
        getSharedPreferences("dayora_session", MODE_PRIVATE).edit().clear().apply();
        showAuthentication();
    }
    public void navigate(int itemId) {
        ((NavigationView) findViewById(R.id.navigation_view)).setCheckedItem(itemId);
        if (itemId == R.id.nav_tasks) show("My Tasks");
        else if (itemId == R.id.nav_notes) show("Notes");
        else if (itemId == R.id.nav_profile) show("Profile");
        else if (itemId == R.id.nav_settings) show("Settings");
        else if (itemId == R.id.nav_dashboard) show("Dashboard");
        else show("Home");
    }
    private void show(String title) {
        toolbar.setTitle(title);
        findViewById(R.id.navigation_view).setVisibility(View.VISIBLE);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        androidx.fragment.app.Fragment fragment;
        if ("My Tasks".equals(title)) fragment = new TasksFragment();
        else if ("Notes".equals(title)) fragment = new NotesFragment();
        else if ("Dashboard".equals(title)) fragment = new DashboardFragment();
        else if ("Profile".equals(title)) fragment = new ProfileFragment();
        else if ("Settings".equals(title)) fragment = new SettingsFragment();
        else if ("About".equals(title)) fragment = new AboutFragment();
        else fragment = new HomeFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, fragment).commit();
    }
    @Override public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) show("Home");
        else if (id == R.id.nav_dashboard) show("Dashboard");
        else if (id == R.id.nav_tasks) show("My Tasks");
        else if (id == R.id.nav_notes) show("Notes");
        else if (id == R.id.nav_profile) show("Profile");
        else if (id == R.id.nav_settings) show("Settings");
        else if (id == R.id.nav_about) show("About");
        else if (id == R.id.nav_logout) signOut();
        drawer.closeDrawers();
        return true;
    }
    @Override protected void onDestroy() { launchHandler.removeCallbacks(launchNext); if (database != null) database.close(); super.onDestroy(); }
}
