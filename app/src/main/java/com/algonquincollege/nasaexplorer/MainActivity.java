package com.algonquincollege.nasaexplorer;

import android.os.Bundle;

/** Launch activity containing the required Fragment. */
public class MainActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setActivityContent(R.layout.activity_main, R.string.home);
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }
    }

    @Override
    protected int getHelpMessage() {
        return R.string.help_home;
    }
}
