package com.tamilquran.ift.audio;

import androidx.annotation.NonNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class AudioReciter {

    public static final String DEFAULT_FOLDER = "Abdul_Basit_Murattal_192kbps";

    private static final List<AudioReciter> RECITERS = Collections.unmodifiableList(Arrays.asList(
            new AudioReciter("Abdul Basit Murattal", "Abdul_Basit_Murattal_192kbps"),
            new AudioReciter("Minshawy Murattal", "Minshawy_Murattal_128kbps"),
            new AudioReciter("Husary", "Husary_128kbps"),
            new AudioReciter("Abu Bakr Ash-Shaatree", "Abu_Bakr_Ash-Shaatree_128kbps")
    ));

    private final String displayName;
    private final String folder;

    private AudioReciter(String displayName, String folder) {
        this.displayName = displayName;
        this.folder = folder;
    }

    public static List<AudioReciter> all() {
        return RECITERS;
    }

    public static AudioReciter defaultReciter() {
        return RECITERS.get(0);
    }

    public static AudioReciter findByFolder(String folder) {
        for (AudioReciter reciter : RECITERS) {
            if (reciter.folder.equals(folder)) {
                return reciter;
            }
        }
        return defaultReciter();
    }

    public static int indexOfFolder(String folder) {
        for (int i = 0; i < RECITERS.size(); i++) {
            if (RECITERS.get(i).folder.equals(folder)) {
                return i;
            }
        }
        return 0;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getFolder() {
        return folder;
    }

    @NonNull
    @Override
    public String toString() {
        return displayName;
    }
}
