package com.tamilquran.ift.controller;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

import com.tamilquran.ift.R;
import com.tamilquran.ift.view.activity.BookmarksActivity;
import com.tamilquran.ift.view.activity.BooksActivity;
import com.tamilquran.ift.view.activity.MainActivity;
import com.tamilquran.ift.view.activity.SamarasamActivity;
import com.tamilquran.ift.view.activity.SearchActivity;
import com.tamilquran.ift.view.activity.SettingsActivity;
import com.tamilquran.ift.view.activity.SuraDetailActivity;
import com.tamilquran.ift.view.activity.SuraIndexActivity;
import com.tamilquran.ift.utils.VersePositionHelper;

public class NavigationController {

    private final Activity activity;

    public NavigationController(Activity activity) {
        this.activity = activity;
    }

    public boolean onNavigationItemSelected(int itemId) {
        return openDestination(itemId, true);
    }

    public boolean openDestination(int itemId, boolean finishCurrent) {
        if (itemId == R.id.bottom_home || itemId == R.id.nav_home) {
            activity.startActivity(new Intent(activity, MainActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.bottom_bookmarks || itemId == R.id.nav_favourite) {
            activity.startActivity(new Intent(activity, BookmarksActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.bottom_settings) {
            activity.startActivity(new Intent(activity, SettingsActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.nav_suraindex) {
            activity.startActivity(new Intent(activity, MainActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.nav_search) {
            activity.startActivity(new Intent(activity, SearchActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.nav_settings) {
            activity.startActivity(new Intent(activity, SettingsActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.nav_site) {
            openUrl(activity.getString(R.string.website_url));
            return true;
        }
        if (itemId == R.id.nav_rate) {
            openUrl("market://details?id=in.iftchennai.tamilquran");
            return true;
        }
        if (itemId == R.id.nav_contact) {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:" + activity.getString(R.string.feedback_email)));
            intent.putExtra(Intent.EXTRA_SUBJECT, activity.getString(R.string.feedback_subject));
            if (intent.resolveActivity(activity.getPackageManager()) != null) {
                activity.startActivity(intent);
            }
            return true;
        }
        if (itemId == R.id.nav_book1) {
            activity.startActivity(new Intent(activity, BooksActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.nav_book2) {
            activity.startActivity(new Intent(activity, SamarasamActivity.class));
            if (finishCurrent) {
                activity.finish();
            }
            return true;
        }
        if (itemId == R.id.nav_book_play) {
            openUrl("https://play.google.com/store/search?q=IFT%20CHENNAI&c=books");
            return true;
        }
        return false;
    }

    public void openSuraDetail(int sura, int listPosition) {
        openSuraDetailInternal(sura, listPosition, false);
    }

    public void openSuraDetailAtPosition(int sura, int listPosition) {
        openSuraDetailInternal(sura, listPosition, true);
    }

    public void openSuraDetailAtAyah(int sura, int ayah) {
        openSuraDetailAtPosition(sura, VersePositionHelper.ayahToListPosition(sura, ayah));
    }

    private void openSuraDetailInternal(int sura, int listPosition, boolean explicitJump) {
        Intent intent = new Intent(activity, SuraDetailActivity.class);
        intent.putExtra(SuraDetailActivity.EXTRA_SURA_NO, sura);
        intent.putExtra(SuraDetailActivity.EXTRA_AYAH_NO, listPosition);
        intent.putExtra(SuraDetailActivity.EXTRA_EXPLICIT_JUMP, explicitJump);
        activity.startActivity(intent);
    }

    private void openUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (intent.resolveActivity(activity.getPackageManager()) != null) {
            activity.startActivity(intent);
        }
    }
}
