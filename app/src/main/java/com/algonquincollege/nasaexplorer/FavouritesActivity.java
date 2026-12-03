package com.algonquincollege.nasaexplorer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Displays database-backed favourites in the required ListView. */
public class FavouritesActivity extends BaseActivity {
    private ListView listView;
    private TextView emptyView;
    private final List<NasaItem> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setActivityContent(R.layout.activity_favourites, R.string.favourites);
        listView = findViewById(R.id.favourites_list);
        emptyView = findViewById(R.id.empty_view);
        listView.setEmptyView(emptyView);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailsActivity.class);
            intent.putExtra(DetailsActivity.EXTRA_ITEM_ID, items.get(position).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        try (NasaDatabaseHelper database = new NasaDatabaseHelper(this)) {
            items.clear();
            items.addAll(database.getAllFavourites());
        }
        ArrayAdapter<NasaItem> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, items);
        listView.setAdapter(adapter);
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected int getHelpMessage() {
        return R.string.help_favourites;
    }
}
