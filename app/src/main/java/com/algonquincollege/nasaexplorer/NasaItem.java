package com.algonquincollege.nasaexplorer;

import java.io.Serializable;

/** Represents one NASA Astronomy Picture of the Day record. */
public class NasaItem implements Serializable {
    private long id;
    private final String title;
    private final String date;
    private final String imageUrl;
    private final String hdUrl;
    private final String explanation;

    /** Creates an APOD item that has not yet been stored. */
    public NasaItem(String title, String date, String imageUrl, String hdUrl, String explanation) {
        this(-1, title, date, imageUrl, hdUrl, explanation);
    }

    /** Creates an APOD item with a database identifier. */
    public NasaItem(long id, String title, String date, String imageUrl, String hdUrl, String explanation) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.imageUrl = imageUrl;
        this.hdUrl = hdUrl;
        this.explanation = explanation;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getImageUrl() { return imageUrl; }
    public String getHdUrl() { return hdUrl; }
    public String getExplanation() { return explanation; }

    @Override
    public String toString() {
        return title + "\n" + date;
    }
}
