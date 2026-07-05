package com.tamilquran.ift.view.dialog;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.tamilquran.ift.R;
import com.tamilquran.ift.utils.ThemeHelper;

public final class ColorPickerDialog {

    public interface Listener {
        void onColorPicked(@ColorInt int color, String hex);
    }

    private ColorPickerDialog() {
    }

    public static void show(@NonNull Context context, @ColorInt int initialColor,
                            @NonNull Listener listener) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_color_picker, null, false);
        View preview = view.findViewById(R.id.colorPreview);
        TextView hexValue = view.findViewById(R.id.colorHexValue);
        SeekBar red = view.findViewById(R.id.seekRed);
        SeekBar green = view.findViewById(R.id.seekGreen);
        SeekBar blue = view.findViewById(R.id.seekBlue);

        red.setMax(255);
        green.setMax(255);
        blue.setMax(255);
        red.setProgress(Color.red(initialColor));
        green.setProgress(Color.green(initialColor));
        blue.setProgress(Color.blue(initialColor));

        Runnable updatePreview = () -> {
            int color = Color.rgb(red.getProgress(), green.getProgress(), blue.getProgress());
            preview.setBackgroundColor(color);
            hexValue.setText(ThemeHelper.toHex(color));
        };
        SeekBar.OnSeekBarChangeListener barListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updatePreview.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        };
        red.setOnSeekBarChangeListener(barListener);
        green.setOnSeekBarChangeListener(barListener);
        blue.setOnSeekBarChangeListener(barListener);
        updatePreview.run();

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(R.string.settings_pick_color)
                .setView(view)
                .setPositiveButton(R.string.ok, (d, which) -> {
                    int color = Color.rgb(red.getProgress(), green.getProgress(), blue.getProgress());
                    listener.onColorPicked(color, ThemeHelper.toHex(color));
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
        dialog.show();
    }
}
