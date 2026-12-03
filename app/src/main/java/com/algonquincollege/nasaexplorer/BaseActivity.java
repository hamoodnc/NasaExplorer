package com.algonquincollege.nasaexplorer;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

/** Shared presentation layer for the toolbar, navigation drawer, and help menu. */
public abstract class BaseActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    private DrawerLayout drawerLayout;
    private Toolbar toolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(R.layout.activity_base);
        toolbar = findViewById(R.id.toolbar);
        ViewCompat.setOnApplyWindowInsetsListener(toolbar, (view, insets) -> {
            int statusBarHeight = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            view.setPadding(view.getPaddingLeft(), statusBarHeight,
                    view.getPaddingRight(), view.getPaddingBottom());
            return insets;
        });
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(this);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.open_navigation, R.string.close_navigation);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    /** Places an activity-specific layout inside the shared navigation shell. */
    protected void setActivityContent(@LayoutRes int layoutId, int titleId) {
        FrameLayout container = findViewById(R.id.content_container);
        View.inflate(this, layoutId, container);
        toolbar.setTitle(titleId);
        toolbar.setSubtitle(getString(R.string.version_format, BuildConfig.VERSION_NAME));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search) {
            navigateTo(SearchActivity.class);
            return true;
        } else if (id == R.id.action_favourites) {
            navigateTo(FavouritesActivity.class);
            return true;
        } else if (id == R.id.action_help) {
            showHelpDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) navigateTo(MainActivity.class);
        else if (id == R.id.nav_search) navigateTo(SearchActivity.class);
        else if (id == R.id.nav_favourites) navigateTo(FavouritesActivity.class);
        else if (id == R.id.nav_about) showAboutDialog();
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    /** Shows activity-specific instructions in the required AlertDialog. */
    protected void showHelpDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.help)
                .setMessage(getHelpMessage())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    /** Supplies the localized instructions for an activity. */
    protected abstract int getHelpMessage();

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about)
                .setMessage(R.string.about_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void navigateTo(Class<?> activityClass) {
        if (!getClass().equals(activityClass)) startActivity(new Intent(this, activityClass));
    }
}
