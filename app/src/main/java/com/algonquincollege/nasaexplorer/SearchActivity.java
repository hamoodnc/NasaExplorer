package com.algonquincollege.nasaexplorer;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;

import androidx.core.text.HtmlCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Retrieves NASA APOD records and allows users to save them. */
public class SearchActivity extends BaseActivity {
    private static final String APOD_BASE_URL =
            "https://science.nasa.gov/wp-json/wp/v2/apod-basic/";
    private static final String LEGACY_APOD_URL =
            "https://api.nasa.gov/planetary/apod?api_key=";
    private static final String PREFS = "nasa_preferences";
    private static final String LAST_DATE = "last_date";
    private EditText dateInput;
    private ProgressBar progressBar;
    private ImageView imageView;
    private TextView titleView;
    private TextView dateView;
    private TextView explanationView;
    private Button saveButton;
    private View root;
    private NasaItem currentItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setActivityContent(R.layout.activity_search, R.string.search_apod);
        root = findViewById(R.id.search_root);
        dateInput = findViewById(R.id.edit_date);
        progressBar = findViewById(R.id.progress_bar);
        imageView = findViewById(R.id.apod_image);
        titleView = findViewById(R.id.text_title);
        dateView = findViewById(R.id.text_date);
        explanationView = findViewById(R.id.text_explanation);
        saveButton = findViewById(R.id.button_save);
        Button searchButton = findViewById(R.id.button_search);

        SharedPreferences preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        dateInput.setText(preferences.getString(LAST_DATE, today()));
        dateInput.setOnClickListener(v -> showDatePicker());
        searchButton.setOnClickListener(v -> search());
        saveButton.setOnClickListener(v -> saveCurrentItem());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (picker, year, month, day) -> {
                    String value = String.format(Locale.CANADA, "%04d-%02d-%02d", year, month + 1, day);
                    dateInput.setText(value);
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void search() {
        String date = dateInput.getText().toString().trim();
        if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
            dateInput.setError(getString(R.string.invalid_date));
            return;
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(LAST_DATE, date).apply();
        InputMethodManager keyboard = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        keyboard.hideSoftInputFromWindow(dateInput.getWindowToken(), 0);
        new ApodTask().execute(date);
    }

    private void saveCurrentItem() {
        if (currentItem == null) return;
        try (NasaDatabaseHelper database = new NasaDatabaseHelper(this)) {
            long id = database.addFavourite(currentItem);
            Toast.makeText(this, id == -1 ? R.string.already_saved : R.string.saved_successfully,
                    Toast.LENGTH_SHORT).show();
        }
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.CANADA).format(Calendar.getInstance().getTime());
    }

    @Override
    protected int getHelpMessage() {
        return R.string.help_search;
    }

    /** Required background task for HTTP and image retrieval. */
    @SuppressLint("StaticFieldLeak")
    @SuppressWarnings("deprecation")
    private class ApodTask extends AsyncTask<String, Void, SearchResult> {
        @Override
        protected void onPreExecute() {
            progressBar.setVisibility(View.VISIBLE);
            saveButton.setEnabled(false);
            Snackbar.make(root, R.string.loading_nasa, Snackbar.LENGTH_SHORT).show();
        }

        @Override
        protected SearchResult doInBackground(String... dates) {
            try {
                String dateCode = dates[0].replace("-", "").substring(2);
                JSONObject object;
                boolean hasPersonalKey = !"DEMO_KEY".equals(BuildConfig.NASA_API_KEY)
                        && !"PASTE_YOUR_KEY_HERE".equals(BuildConfig.NASA_API_KEY);
                if (hasPersonalKey) {
                    try {
                        object = requestJson(LEGACY_APOD_URL + BuildConfig.NASA_API_KEY
                                + "&date=" + dates[0]);
                    } catch (Exception legacyFailure) {
                        object = requestJson(APOD_BASE_URL + dateCode);
                    }
                } else {
                    object = requestJson(APOD_BASE_URL + dateCode);
                }
                String mediaType = object.optString("media_type", "image");
                if (!"image".equals(mediaType)) throw new Exception(getString(R.string.video_not_supported));
                String imageUrl = object.optString("hdurl");
                if (imageUrl.isEmpty()) throw new Exception(getString(R.string.image_not_available));
                String explanation = HtmlCompat.fromHtml(object.optString("explanation"),
                        HtmlCompat.FROM_HTML_MODE_LEGACY).toString().trim();
                NasaItem item = new NasaItem(object.optString("title"), object.optString("date"),
                        imageUrl, imageUrl, explanation);
                Bitmap bitmap;
                HttpURLConnection imageConnection = (HttpURLConnection) new URL(item.getImageUrl()).openConnection();
                imageConnection.setConnectTimeout(10000);
                imageConnection.setReadTimeout(15000);
                try (InputStream imageStream = imageConnection.getInputStream()) {
                    bitmap = BitmapFactory.decodeStream(imageStream);
                } finally {
                    imageConnection.disconnect();
                }
                return new SearchResult(item, bitmap, null);
            } catch (Exception exception) {
                return new SearchResult(null, null, exception.getMessage());
            }
        }

        private JSONObject requestJson(String urlValue) throws Exception {
            HttpURLConnection connection = (HttpURLConnection) new URL(urlValue).openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            try {
                int status = connection.getResponseCode();
                InputStream stream = status >= 200 && status < 300
                        ? connection.getInputStream() : connection.getErrorStream();
                StringBuilder json = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) json.append(line);
                }
                if (status < 200 || status >= 300) {
                    throw new Exception(new JSONObject(json.toString())
                            .optString("msg", "NASA request failed"));
                }
                return new JSONObject(json.toString());
            } finally {
                connection.disconnect();
            }
        }

        @Override
        protected void onPostExecute(SearchResult result) {
            progressBar.setVisibility(View.GONE);
            if (result.error != null) {
                Snackbar.make(root, getString(R.string.load_failed, result.error), Snackbar.LENGTH_LONG).show();
                return;
            }
            currentItem = result.item;
            imageView.setImageBitmap(result.bitmap);
            titleView.setText(currentItem.getTitle());
            dateView.setText(currentItem.getDate());
            explanationView.setText(currentItem.getExplanation());
            saveButton.setEnabled(true);
        }
    }

    /** Groups the APOD record, decoded image, and possible error. */
    private static class SearchResult {
        final NasaItem item;
        final Bitmap bitmap;
        final String error;
        SearchResult(NasaItem item, Bitmap bitmap, String error) {
            this.item = item;
            this.bitmap = bitmap;
            this.error = error;
        }
    }
}
