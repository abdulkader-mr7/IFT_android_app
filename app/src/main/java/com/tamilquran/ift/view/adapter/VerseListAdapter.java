package com.tamilquran.ift.view.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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

public class VerseListAdapter extends ListAdapter<VerseRow, RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_VERSE = 0;
    private static final int VIEW_TYPE_SURA_END = 1;

    public static final int ACTION_BOOKMARK = 0;
    public static final int ACTION_GOTO = 1;
    public static final int ACTION_SHARE = 2;
    public static final int ACTION_COPY = 3;
    public static final int ACTION_REMOVE = 4;
    public static final int ACTION_EDIT = 5;
    public static final int ACTION_PLAY_AUDIO = 6;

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
    private boolean showAudioAction;
    private boolean showSuraEndFooter;
    private int audioSura = -1;
    private int audioAyah = -1;
    private int currentSura = 1;
    @Nullable
    private OnVerseInteractionListener interactionListener;
    @Nullable
    private OnVerseActionListener actionListener;
    @Nullable
    private OnSuraEndActionListener suraEndActionListener;

    public interface OnVerseInteractionListener {
        void onVerseClick(int position, VerseRow row);

        void onVerseLongClick(int position, VerseRow row);
    }

    public interface OnVerseActionListener {
        void onVerseAction(int action, int position, VerseRow row);
    }

    public interface OnSuraEndActionListener {
        void onNextSuraRequested();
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

    public void setOnSuraEndActionListener(@Nullable OnSuraEndActionListener listener) {
        this.suraEndActionListener = listener;
    }

    public void setShowSuraEndFooter(boolean showSuraEndFooter) {
        if (this.showSuraEndFooter == showSuraEndFooter) {
            return;
        }
        this.showSuraEndFooter = showSuraEndFooter;
        if (showSuraEndFooter) {
            notifyItemInserted(super.getItemCount());
        } else {
            notifyItemRemoved(super.getItemCount());
        }
    }

    public void setCurrentSura(int currentSura) {
        this.currentSura = currentSura;
        if (showSuraEndFooter) {
            notifyItemChanged(super.getItemCount());
        }
    }

    public void setVerseActions(boolean bookmark, boolean remove, boolean edit,
                                boolean gotoAction, boolean share, boolean copy,
                                boolean audio) {
        showBookmarkAction = bookmark;
        showRemoveAction = remove;
        showEditAction = edit;
        showGotoAction = gotoAction;
        showShareAction = share;
        showCopyAction = copy;
        showAudioAction = audio;
    }

    public void setFontSizes(int tamilFontSize, int arabicFontSize) {
        this.tamilFontSize = tamilFontSize;
        this.arabicFontSize = arabicFontSize;
    }

    public void setHighlightQuery(@Nullable String highlightQuery) {
        this.highlightQuery = highlightQuery;
    }

    public void setAudioPlaybackVerse(int sura, int ayah) {
        int oldPosition = findAudioPosition(audioSura, audioAyah);
        audioSura = sura;
        audioAyah = ayah;
        int newPosition = findAudioPosition(audioSura, audioAyah);
        if (oldPosition >= 0) {
            notifyItemChanged(oldPosition);
        }
        if (newPosition >= 0 && newPosition != oldPosition) {
            notifyItemChanged(newPosition);
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SURA_END) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_sura_end, parent, false);
            return new SuraEndViewHolder(view);
        }
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.listview_sura_dtl, parent, false);
        return new VerseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (viewHolder instanceof SuraEndViewHolder) {
            bindSuraEnd((SuraEndViewHolder) viewHolder);
            return;
        }
        VerseViewHolder holder = (VerseViewHolder) viewHolder;
        VerseRow row = getItem(position);
        Context context = holder.itemView.getContext();
        Typeface arabicFace = FontManager.getArabicTypeface(context);
        Typeface tamilFace = FontManager.getTamilTypeface(context);

        int tamilSize = tamilFontSize;
        int arabicSize = arabicFontSize;

        int textColor = ContextCompat.getColor(context, R.color.ift_text_primary);
        int bismillahColor = ContextCompat.getColor(context, R.color.ift_bismillah);
        int highlightColor = ContextCompat.getColor(context, R.color.ift_highlight);
        boolean audioRow = row.sura == audioSura && row.ayah == audioAyah;
        holder.itemView.setBackgroundColor(audioRow
                ? ContextCompat.getColor(context, R.color.ift_surface)
                : android.graphics.Color.TRANSPARENT);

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

    @Override
    public int getItemViewType(int position) {
        return showSuraEndFooter && position == super.getItemCount()
                ? VIEW_TYPE_SURA_END
                : VIEW_TYPE_VERSE;
    }

    @Override
    public int getItemCount() {
        return super.getItemCount() + (showSuraEndFooter ? 1 : 0);
    }

    private void bindSuraEnd(SuraEndViewHolder holder) {
        boolean hasNext = currentSura < 114;
        holder.prompt.setVisibility(hasNext ? View.VISIBLE : View.GONE);
        holder.nextButton.setVisibility(hasNext ? View.VISIBLE : View.GONE);
        holder.nextButton.setOnClickListener(v -> {
            if (suraEndActionListener != null) {
                suraEndActionListener.onNextSuraRequested();
            }
        });
    }

    private void bindActionButtons(VerseViewHolder holder, VerseRow row) {
        boolean audioPlayable = showAudioAction && isAudioPlayable(row);
        boolean verseActions = !row.bismillahRow
                && (showBookmarkAction || showRemoveAction || showEditAction || showGotoAction
                || showShareAction || showCopyAction);
        boolean showActions = actionListener != null && (audioPlayable || verseActions);
        holder.verseActions.setVisibility(showActions ? View.VISIBLE : View.GONE);
        if (!showActions) {
            return;
        }

        bindAudioButton(holder.btnAudio, audioPlayable, row, holder);
        bindBookmarkButton(holder.btnBookmark, !row.bismillahRow && showBookmarkAction, row, holder);
        setActionButton(holder.btnRemove, !row.bismillahRow && showRemoveAction,
                ACTION_REMOVE, holder, row);
        setActionButton(holder.btnEdit, !row.bismillahRow && showEditAction,
                ACTION_EDIT, holder, row);
        setActionButton(holder.btnGoto, !row.bismillahRow && showGotoAction,
                ACTION_GOTO, holder, row);
        setActionButton(holder.btnShare, !row.bismillahRow && showShareAction,
                ACTION_SHARE, holder, row);
        setActionButton(holder.btnCopy, !row.bismillahRow && showCopyAction,
                ACTION_COPY, holder, row);
    }

    private boolean isAudioPlayable(VerseRow row) {
        return row.ayah >= 0
                && ((row.tamilText != null && !row.tamilText.isEmpty())
                || (row.arabicText != null && !row.arabicText.isEmpty()));
    }

    private void bindAudioButton(ImageButton button, boolean visible, VerseRow row,
                                 VerseViewHolder holder) {
        button.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (!visible) {
            return;
        }
        boolean selected = row.sura == audioSura && row.ayah == audioAyah;
        int tintRes = selected ? R.color.ift_primary : R.color.ift_text_secondary;
        ImageViewCompat.setImageTintList(button,
                ContextCompat.getColorStateList(button.getContext(), tintRes));
        button.setOnClickListener(v -> {
            if (actionListener != null) {
                int position = holder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    return;
                }
                actionListener.onVerseAction(ACTION_PLAY_AUDIO,
                        position, row);
            }
        });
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
                int position = holder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    return;
                }
                actionListener.onVerseAction(ACTION_BOOKMARK, position, row);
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
                int position = holder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    return;
                }
                actionListener.onVerseAction(action, position, row);
            }
        });
    }

    static class VerseViewHolder extends RecyclerView.ViewHolder {
        final TextView bookmarkName;
        final TextView tamil;
        final TextView arabic;
        final LinearLayout verseActions;
        final ImageButton btnAudio;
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
            btnAudio = itemView.findViewById(R.id.btnAudio);
            btnBookmark = itemView.findViewById(R.id.btnBookmark);
            btnRemove = itemView.findViewById(R.id.btnRemove);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnGoto = itemView.findViewById(R.id.btnGoto);
            btnShare = itemView.findViewById(R.id.btnShare);
            btnCopy = itemView.findViewById(R.id.btnCopy);
        }
    }

    static class SuraEndViewHolder extends RecyclerView.ViewHolder {
        final TextView prompt;
        final Button nextButton;

        SuraEndViewHolder(@NonNull View itemView) {
            super(itemView);
            prompt = itemView.findViewById(R.id.txtSuraEndPrompt);
            nextButton = itemView.findViewById(R.id.btnNextSura);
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

    private int findAudioPosition(int sura, int ayah) {
        if (sura < 1 || ayah < 0) {
            return -1;
        }
        java.util.List<VerseRow> rows = getCurrentList();
        for (int i = 0; i < rows.size(); i++) {
            VerseRow row = rows.get(i);
            if (row.sura == sura && row.ayah == ayah) {
                return i;
            }
        }
        return -1;
    }
}
