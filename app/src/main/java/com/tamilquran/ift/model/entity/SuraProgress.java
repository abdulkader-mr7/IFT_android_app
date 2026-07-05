package com.tamilquran.ift.model.entity;

public class SuraProgress {

    public int sura;
    public int listPosition;
    public long updatedAt;

    public SuraProgress() {
    }

    public SuraProgress(int sura, int listPosition, long updatedAt) {
        this.sura = sura;
        this.listPosition = listPosition;
        this.updatedAt = updatedAt;
    }

    public SuraProgress copy() {
        return new SuraProgress(sura, listPosition, updatedAt);
    }
}
