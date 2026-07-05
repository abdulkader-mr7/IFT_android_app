package com.tamilquran.ift.view.dialog;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.tamilquran.ift.R;
import com.tamilquran.ift.controller.BookmarkController;
import com.tamilquran.ift.model.Callback;

public final class DialogUtils {

    private DialogUtils() {
    }

    public static void showExitDialog(Context context, Runnable onConfirm) {
        new AlertDialog.Builder(context)
                .setTitle(R.string.exit_dialog_title)
                .setMessage(R.string.exit_dialog_message)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    dialog.dismiss();
                    onConfirm.run();
                })
                .setNegativeButton(R.string.no, (dialog, which) -> dialog.dismiss())
                .show();
    }

    public static void showConfirmDialog(
            Context context,
            String title,
            String message,
            Runnable onConfirm
    ) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    dialog.dismiss();
                    onConfirm.run();
                })
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    public static void showBookmarkNameDialog(
            Context context,
            BookmarkController bookmarkController,
            int sura,
            int ayah,
            @Nullable String currentName,
            @Nullable Runnable onSaved
    ) {
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.alert_dialog_bookmark_name, null, false);
        EditText nameInput = dialogView.findViewById(R.id.bookmarkNameInput);
        if (currentName != null && !currentName.isEmpty()) {
            nameInput.setText(currentName);
            nameInput.setSelection(currentName.length());
        }
        new AlertDialog.Builder(context)
                .setTitle(R.string.bookmark_edit_name)
                .setView(dialogView)
                .setPositiveButton(R.string.ok, (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    bookmarkController.updateBookmarkNameAsync(sura, ayah, name, new Callback<>() {
                        @Override
                        public void onResult(Void ignored) {
                            Toast.makeText(context, R.string.bookmark_name_saved, Toast.LENGTH_SHORT).show();
                            if (onSaved != null) {
                                onSaved.run();
                            }
                        }

                        @Override
                        public void onError(Throwable error) {
                            Toast.makeText(context,
                                    "Failed to save bookmark name", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
