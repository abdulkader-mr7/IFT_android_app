package com.tamilquran.ift.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamilquran.ift.R;

import java.util.ArrayList;
import java.util.List;

public class QuickLinkAdapter extends RecyclerView.Adapter<QuickLinkAdapter.ChipViewHolder> {

    public interface OnQuickLinkClickListener {
        void onQuickLinkClick(int suraNo);
    }

    public static class QuickLinkItem {
        public final int suraNo;
        public final String label;

        public QuickLinkItem(int suraNo, String label) {
            this.suraNo = suraNo;
            this.label = label;
        }
    }

    private final List<QuickLinkItem> items = new ArrayList<>();
    private final OnQuickLinkClickListener listener;

    public QuickLinkAdapter(OnQuickLinkClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<QuickLinkItem> links) {
        items.clear();
        items.addAll(links);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quick_link_chip, parent, false);
        return new ChipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChipViewHolder holder, int position) {
        QuickLinkItem item = items.get(position);
        holder.text.setText(item.label);
        holder.itemView.setOnClickListener(v -> listener.onQuickLinkClick(item.suraNo));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ChipViewHolder extends RecyclerView.ViewHolder {
        final TextView text;

        ChipViewHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.chipText);
        }
    }
}
