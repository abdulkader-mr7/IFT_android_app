package com.tamilquran.ift.model;

public class HomeCard {

    public final int destinationId;
    public final int titleResId;
    public final int imageResId;

    public HomeCard(int destinationId, int titleResId, int imageResId) {
        this.destinationId = destinationId;
        this.titleResId = titleResId;
        this.imageResId = imageResId;
    }
}
