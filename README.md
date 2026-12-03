# NASA Explorer

NASA Explorer is a Java Android application for the CST2335 final project. It retrieves NASA's Astronomy Picture of the Day for a selected date and stores favourites in a local SQLite database.

## Open and run

1. Open this folder in Android Studio.
2. Allow Gradle synchronization to finish.
3. Select an emulator or Android device and click **Run**.
4. Internet access is required for NASA searches.

Add your personal key to the untracked `local.properties` file:

```properties
NASA_API_KEY=your_key_here
```

The app reads the key into `BuildConfig` and attempts the assignment's keyed APOD endpoint. Because NASA retired that legacy endpoint on December 1, 2026, the app automatically falls back to NASA's official APOD Basic JSON endpoint. Never commit `local.properties` or paste the key into Java source.

## Rubric coverage

- Four activities: Home, Search, Favourites, and Details
- Fragment on the Home screen
- Toolbar icons and NavigationDrawer
- ListView with selectable details
- ProgressBar, buttons, EditText/date picker, Toast, and Snackbar
- SQLite add/read/delete persistence
- AsyncTask for HTTP retrieval as required by the assignment
- SharedPreferences remembers the last searched date
- Help AlertDialog in every activity
- English and Canadian French resources
- JavaDoc comments on custom program elements

## Submission reminders

Add student names and emails to the Activity Worksheet, capture emulator screenshots for each rubric item, push the final version to the GitHub `main` branch, export a ZIP from GitHub, and submit both the ZIP and requirements PDF to Brightspace.

