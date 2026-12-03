package com.algonquincollege.nasaexplorer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

/** Shows full information for one selected ListView item. */
public class DetailsActivity extends BaseActivity {
    public static final String EXTRA_ITEM_ID = "item_id";
    private NasaItem item;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setActivityContent(R.layout.activity_details, R.string.details);
        long id = getIntent().getLongExtra(EXTRA_ITEM_ID, -1);
        try (NasaDatabaseHelper database = new NasaDatabaseHelper(this)) {
            item = database.getFavourite(id);
        }
        if (item == null) {
            Toast.makeText(this, R.string.item_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ((TextView) findViewById(R.id.detail_title)).setText(item.getTitle());
        ((TextView) findViewById(R.id.detail_date)).setText(item.getDate());
        ((TextView) findViewById(R.id.detail_url)).setText(item.getImageUrl());
        ((TextView) findViewById(R.id.detail_explanation)).setText(item.getExplanation());
        findViewById(R.id.button_open_hd).setOnClickListener(v -> openHdImage());
        findViewById(R.id.button_delete).setOnClickListener(v -> confirmDelete());
    }

    private void openHdImage() {
        Intent browser = new Intent(Intent.ACTION_VIEW, Uri.parse(item.getHdUrl()));
        startActivity(browser);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_favourite)
                .setMessage(R.string.delete_confirmation)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    try (NasaDatabaseHelper database = new NasaDatabaseHelper(this)) {
                        database.deleteFavourite(item.getId());
                    }
                    Toast.makeText(this, R.string.deleted_successfully, Toast.LENGTH_SHORT).show();
                    finish();
                }).show();
    }

    @Override
    protected int getHelpMessage() {
        return R.string.help_details;
    }
}
