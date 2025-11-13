package com.example.ac_tareaapi_13112025;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ac_tareaapi_13112025.db.CatFactEntity;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CatFactAdapter extends RecyclerView.Adapter<CatFactAdapter.FactViewHolder> {

    private final List<CatFactEntity> items = new ArrayList<>();
    public interface OnItemInteraction {
        void onClick(CatFactEntity item);
        void onLongClick(CatFactEntity item);
    }
    private OnItemInteraction interaction;

    public CatFactAdapter(List<CatFactEntity> initial) {
        if (initial != null) {
            items.addAll(initial);
        }
    }

    public void setOnItemInteraction(OnItemInteraction interaction) {
        this.interaction = interaction;
    }

    public void submitList(List<CatFactEntity> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cat_fact, parent, false);
        return new FactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FactViewHolder holder, int position) {
        CatFactEntity fact = items.get(position);
        holder.bind(fact);
        holder.itemView.setOnClickListener(v -> {
            if (interaction != null) interaction.onClick(fact);
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (interaction != null) interaction.onLongClick(fact);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class FactViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvText;
        private final TextView tvDate;

        FactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvItemText);
            tvDate = itemView.findViewById(R.id.tvItemDate);
        }

        void bind(CatFactEntity fact) {
            tvText.setText(fact.text);
            String dateStr = DateFormat.getDateTimeInstance().format(new Date(fact.createdAt));
            tvDate.setText(dateStr);
        }
    }
}


