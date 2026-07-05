package com.tamilquran.ift.view.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.tamilquran.ift.R;
import com.tamilquran.ift.model.entity.VerseRow;
import com.tamilquran.ift.utils.ArabicTextHelper;
import com.tamilquran.ift.utils.FontManager;

public class VerseListAdapter extends ListAdapter<VerseRow, VerseListAdapter.VerseViewHolder> {

    public static final int ACTION_BOOKMARK = 0;
    public static final int ACTION_GOTO = 1;
    public static final int ACTION_SHARE = 2;
    public static final int ACTION_COPY = 3;
    public static final int ACTION_REMOVE = 4;
    public static final int ACTION_EDIT = 5;

    @Nullable
    private String highlightQuery;
    private int tamilFontSize = 16;
    private int arabicFontSize = 24;
    private boolean showBookmarkAction;
    private boolean showRemoveAction;
    private boolean showEditAction;
    private boolean showGotoAction;
    private boolean showShareAction;
    private boolean showCopyAction;
    @Nullable
    private OnVerseInteractionListener interactionListener;
    @Nullable
    private OnVerseActionListener actionListener;

    public interface OnVerseInteractionListener {
        void onVerseClick(int position, VerseRow row);

        void onVerseLongClick(int position, VerseRow row);
    }

    public interface OnVerseActionListener {
        void onVerseAction(int action, int position, VerseRow row);
    }

    public VerseListAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnVerseInteractionListener(@Nullable OnVerseInteractionListener listener) {
        this.interactionListener = listener;
    }

    public void setOnVerseActionListener(@Nullable OnVerseActionListener listener) {
        this.actionListener = listener;
    }

    public void setVerseActions(boolean bookmark, boolean remove, boolean edit,
                                boolean gotoAction, boolean share, boolean copy) {
        showBookmarkAction = bookmark;
        showRemoveAction = remove;
        showEditAction = edit;
        showGotoAction = gotoAction;
        showShareAction = share;
        showCopyAction = copy;
    }

    public void setFontSizes(int tamilFontSize, int arabicFontSize) {
        this.tamilFontSize = tamilFontSize;
        this.arabicFontSize = arabicFontSize;
    }

    public void setHighlightQuery(@Nullable String highlightQuery) {
        this.highlightQuery = highlightQuery;
    }

    @NonNull
    @Override
    public VerseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.listview_sura_dtl, parent, false);
        return new VerseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VerseViewHolder holder, int position) {
        VerseRow row = getItem(position);
        Context context = holder.itemView.getContext();
        Typeface arabicFace = FontManager.getArabicTypeface(context);
        Typeface tamilFace = FontManager.getTamilTypeface(context);

        int tamilSize = tamilFontSize;
        int arabicSize = arabicFontSize;

        int textColor = ContextCompat.getColor(context, R.color.ift_text_primary);
        int bismillahColor = ContextCompat.getColor(context, R.color.ift_bismillah);
        int highlightColor = ContextCompat.getColor(context, R.color.ift_highlight);

        if (row.bismillahRow) {
            holder.tamil.setTextColor(bismillahColor);
            holder.tamil.setGravity(android.view.Gravity.CENTER);
            holder.arabic.setTextColor(bismillahColor);
            holder.arabic.setGravity(android.view.Gravity.CENTER);
        } else {
            holder.tamil.setTextColor(textColor);
            holder.tamil.setGravity(android.view.Gravity.START);
            holder.arabic.setTextColor(textColor);
            holder.arabic.setGravity(android.view.Gravity.END);
        }

        if (row.tamilText != null && !row.tamilText.isEmpty()) {
            CharSequence tamilText = row.tamilText;
            if (highlightQuery != null && !highlightQuery.isEmpty()) {
                SpannableStringBuilder builder = new SpannableStringBuilder(row.tamilText);
                int index = 0;
                while ((index = row.tamilText.indexOf(highlightQuery, index)) >= 0) {
                    builder.setSpan(
                            new android.text.style.BackgroundColorSpan(highlightColor),
                            index,
                            index + highlightQuery.length(),
                            android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    );
                    index += highlightQuery.length();
                }
                tamilText = builder;
            }
            holder.tamil.setText(tamilText);
            holder.tamil.setTypeface(tamilFace);
            holder.tamil.setTextSize(tamilSize);
        } else {
            holder.tamil.setText("");
            holder.tamil.setTextSize(1);
        }

        if (row.arabicText != null && !row.arabicText.isEmpty()) {
            holder.arabic.setText(ArabicTextHelper.buildStyledArabic(row.arabicText));
            holder.arabic.setTypeface(arabicFace);
            holder.arabic.setTextSize(arabicSize);
        } else {
            holder.arabic.setText("");
            holder.arabic.setTextSize(1);
        }

        if (row.bookmarkName != null && !row.bookmarkName.isEmpty()) {
            holder.bookmarkName.setText(row.bookmarkName);
            holder.bookmarkName.setVisibility(View.VISIBLE);
        } else {
            holder.bookmarkName.setText("");
            holder.bookmarkName.setVisibility(View.GONE);
        }

        bindActionButtons(holder, row);

        holder.itemView.setOnClickListener(v -> {
            if (interactionListener != null) {
                interactionListener.onVerseClick(holder.getBindingAdapterPosition(), row);
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (interactionListener != null) {
                interactionListener.onVerseLongClick(holder.getBindingAdapterPosition(), row);
                return true;
            }
            return false;
        });
    }

    private void bindActionButtons(VerseViewHolder holder, VerseRow row) {
        boolean showActions = actionListener != null
                && !row.bismillahRow
                && (showBookmarkAction || showRemoveAction || showEditAction || showGotoAction
                || showShareAction || showCopyAction);
        holder.verseActions.setVisibility(showActions ? View.VISIBLE : View.GONE);
        if (!showActions) {
            return;
        }

        bindBookmarkButton(holder.btnBookmark, showBookmarkAction, row, holder);
        setActionButton(holder.btnRemove, showRemoveAction, ACTION_REMOVE, holder, row);
        setActionButton(holder.btnEdit, showEditAction, ACTION_EDIT, holder, row);
        setActionButton(holder.btnGoto, showGotoAction, ACTION_GOTO, holder, row);
        setActionButton(holder.btnShare, showShareAction, ACTION_SHARE, holder, row);
        setActionButton(holder.btnCopy, showCopyAction, ACTION_COPY, holder, row);
    }

    private void bindBookmarkButton(ImageButton button, boolean visible, VerseRow row,
                                    VerseViewHolder holder) {
        button.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (!visible) {
            return;
        }
        button.setSelected(row.bookmarked);
        ColorStateList tint = ContextCompat.getColorStateList(
                button.getContext(), R.color.bookmark_icon_tint);
        ImageViewCompat.setImageTintList(button, tint);
        button.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onVerseAction(ACTION_BOOKMARK, holder.getBindingAdapterPosition(), row);
            }
        });
    }

    private void setActionButton(ImageButton button, boolean visible, int action,
                                 VerseViewHolder holder, VerseRow row) {
        button.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (!visible) {
            return;
        }
        button.setOnClickListener(v -> {
            if (actionListener != null) {
                actionListener.onVerseAction(action, holder.getBindingAdapterPosition(), row);
            }
        });
    }

    static class VerseViewHolder extends RecyclerView.ViewHolder {
        final TextView bookmarkName;
        final TextView tamil;
        final TextView arabic;
        final LinearLayout verseActions;
        final ImageButton btnBookmark;
        final ImageButton btnRemove;
        final ImageButton btnEdit;
        final ImageButton btnGoto;
        final ImageButton btnShare;
        final ImageButton btnCopy;

        VerseViewHolder(@NonNull View itemView) {
            super(itemView);
            bookmarkName = itemView.findViewById(R.id.txtBookmarkName);
            tamil = itemView.findViewById(R.id.txtTitle);
            arabic = itemView.findViewById(R.id.txtArabic);
            verseActions = itemView.findViewById(R.id.verseActions);
            btnBookmark = itemView.findViewById(R.id.btnBookmark);
            btnRemove = itemView.findViewById(R.id.btnRemove);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnGoto = itemView.findViewById(R.id.btnGoto);
            btnShare = itemView.findViewById(R.id.btnShare);
            btnCopy = itemView.findViewById(R.id.btnCopy);
        }
    }

    private static final DiffUtil.ItemCallback<VerseRow> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<VerseRow>() {
                @Override
                public boolean areItemsTheSame(@NonNull VerseRow oldItem, @NonNull VerseRow newItem) {
                    return oldItem.sura == newItem.sura && oldItem.ayah == newItem.ayah;
                }

                @Override
                public boolean areContentsTheSame(@NonNull VerseRow oldItem, @NonNull VerseRow newItem) {
                    return oldItem.tamilText.equals(newItem.tamilText)
                            && oldItem.arabicText.equals(newItem.arabicText)
                            && oldItem.bookmarked == newItem.bookmarked
                            && java.util.Objects.equals(oldItem.bookmarkName, newItem.bookmarkName);
                }
            };
}
