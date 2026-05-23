package com.example.smartapp_elouedrhiri.ui.restaurant;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.model.Dish;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DishAdapter extends RecyclerView.Adapter<DishAdapter.VH> {
    public interface OnAddClickListener { void onAdd(Dish dish); }

    private final List<Dish> items = new ArrayList<>();
    private OnAddClickListener listener;

    public void setOnAddClickListener(OnAddClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<Dish> dishes) {
        items.clear();
        if (dishes != null) items.addAll(dishes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dish, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Dish dish = items.get(position);
        h.tvName.setText(dish.name);
        h.tvDescription.setText(dish.description != null ? dish.description : "");
        h.tvPrice.setText(String.format(Locale.getDefault(), "%.2f MAD", dish.price));
        h.btnAdd.setEnabled(dish.isAvailable);
        if (dish.photoUrl != null && !dish.photoUrl.isEmpty()) {
            Glide.with(h.itemView.getContext()).load(dish.photoUrl).into(h.ivDish);
        } else {
            h.ivDish.setImageResource(android.R.drawable.ic_menu_gallery);
        }
        h.btnAdd.setOnClickListener(v -> {
            if (listener != null) listener.onAdd(dish);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivDish;
        final TextView tvName, tvDescription, tvPrice;
        final MaterialButton btnAdd;

        VH(View itemView) {
            super(itemView);
            ivDish = itemView.findViewById(R.id.ivDish);
            tvName = itemView.findViewById(R.id.tvDishName);
            tvDescription = itemView.findViewById(R.id.tvDishDescription);
            tvPrice = itemView.findViewById(R.id.tvDishPrice);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }
    }
}

