package com.example.smartapp_elouedrhiri.ui.home;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    private final List<Category> items = new ArrayList<>();
    private int selectedPosition = 0; // 0 = "Tout"
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category, int position);
    }

    public void setOnCategoryClickListener(OnCategoryClickListener l) {
        this.listener = l;
    }

    public void setData(List<Category> data) {
        items.clear();
        // Ajouter un item "Tout" en premier
        Category all = new Category();
        all.id = 0;
        all.name = "Tout";
        items.add(all);
        if (data != null) items.addAll(data);
        selectedPosition = 0;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Category c = items.get(pos);
        h.tvName.setText(c.name);

        boolean selected = pos == selectedPosition;
        h.ivIcon.setBackgroundResource(selected ? R.drawable.bg_category_selected : R.drawable.bg_category_unselected);
        h.ivIcon.setColorFilter(selected ? Color.WHITE : ContextCompat.getColor(h.itemView.getContext(), R.color.md_onSurfaceVariant));
        h.tvName.setTextColor(selected
                ? ContextCompat.getColor(h.itemView.getContext(), R.color.md_primary)
                : ContextCompat.getColor(h.itemView.getContext(), R.color.md_onSurfaceVariant));
        h.tvName.setTypeface(null, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);

        if (c.iconUrl != null && !c.iconUrl.isEmpty()) {
            Glide.with(h.itemView.getContext()).load(c.iconUrl).into(h.ivIcon);
        } else {
            h.ivIcon.setImageResource(android.R.drawable.ic_menu_search);
        }

        h.itemView.setOnClickListener(v -> {
            int old = selectedPosition;
            selectedPosition = pos;
            notifyItemChanged(old);
            notifyItemChanged(pos);
            if (listener != null) listener.onCategoryClick(c, pos);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView tvName;
        VH(View v) {
            super(v);
            ivIcon = v.findViewById(R.id.ivCategoryIcon);
            tvName = v.findViewById(R.id.tvCategoryName);
        }
    }
}
