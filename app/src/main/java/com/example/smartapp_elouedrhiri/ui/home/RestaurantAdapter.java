package com.example.smartapp_elouedrhiri.ui.home;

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
import com.example.smartapp_elouedrhiri.data.model.Restaurant;

import java.util.ArrayList;
import java.util.List;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.VH> {

    private final List<Restaurant> items = new ArrayList<>();
    private OnRestaurantClickListener listener;

    public interface OnRestaurantClickListener {
        void onRestaurantClick(Restaurant r);
    }

    public void setOnRestaurantClickListener(OnRestaurantClickListener l) {
        this.listener = l;
    }

    public void setData(List<Restaurant> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurant, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Restaurant r = items.get(pos);
        h.tvName.setText(r.name);
        h.tvCuisine.setText(r.description != null ? r.description : "");
        h.tvRating.setText(String.format("%.1f", r.rating));
        h.tvDelivery.setText("Livraison disponible");

        if (r.isOpen) {
            h.tvStatus.setText("Ouvert");
            h.tvStatus.setBackgroundResource(R.drawable.bg_status_open);
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.colorOpen));
        } else {
            h.tvStatus.setText("Fermé");
            h.tvStatus.setBackgroundResource(R.drawable.bg_status_closed);
            h.tvStatus.setTextColor(ContextCompat.getColor(h.itemView.getContext(), R.color.colorClosed));
        }

        if (r.photoUrl != null && !r.photoUrl.isEmpty()) {
            Glide.with(h.itemView.getContext())
                    .load(r.photoUrl)
                    .placeholder(R.color.md_surfaceVariant)
                    .into(h.ivPhoto);
        } else {
            h.ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRestaurantClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView ivPhoto;
        final TextView tvName, tvCuisine, tvRating, tvDelivery, tvStatus;
        VH(View v) {
            super(v);
            ivPhoto = v.findViewById(R.id.ivRestaurant);
            tvName = v.findViewById(R.id.tvName);
            tvCuisine = v.findViewById(R.id.tvCuisine);
            tvRating = v.findViewById(R.id.tvRating);
            tvDelivery = v.findViewById(R.id.tvDelivery);
            tvStatus = v.findViewById(R.id.tvStatus);
        }
    }
}
