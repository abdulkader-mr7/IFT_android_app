package com.tamilquran.ift.utils;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.tamilquran.ift.R;

public final class ShareUtils {

    private ShareUtils() {
    }

    public static void shareText(Context context, String text) {
        if (text == null || text.trim().isEmpty()) {
            Toast.makeText(context, R.string.share_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        Intent chooser = Intent.createChooser(intent, context.getString(R.string.menu_share_with));
        try {
            context.startActivity(chooser);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.share_no_apps, Toast.LENGTH_SHORT).show();
        }
    }
}
