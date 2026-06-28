package com.tamilquran.ift.view.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tamilquran.ift.R;
import com.tamilquran.ift.model.HomeCard;

import java.util.ArrayList;
import java.util.List;

public class HomeCardAdapter extends RecyclerView.Adapter<HomeCardAdapter.HomeCardViewHolder> {

    public interface OnHomeCardClickListener {
        void onHomeCardClick(HomeCard card);
    }

    private final List<HomeCard> cards = new ArrayList<>();
    private final OnHomeCardClickListener listener;

    public HomeCardAdapter(OnHomeCardClickListener listener) {
        this.listener = listener;
    }

    public void submitCards(List<HomeCard> items) {
        cards.clear();
        cards.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HomeCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_home_card, parent, false);
        return new HomeCardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeCardViewHolder holder, int position) {
        HomeCard card = cards.get(position);
        holder.title.setText(card.titleResId);
        holder.image.setImageResource(card.imageResId);
        holder.itemView.setOnClickListener(v -> listener.onHomeCardClick(card));
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    static class HomeCardViewHolder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView title;

        HomeCardViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.cardImage);
            title = itemView.findViewById(R.id.cardTitle);
        }
    }
}
