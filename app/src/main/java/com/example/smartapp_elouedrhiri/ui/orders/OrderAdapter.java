package com.example.smartapp_elouedrhiri.ui.orders;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.model.Order;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {
    public interface OnOrderActionListener {
        void onTrack(Order order);
        void onReturn(Order order);
    }

    private final List<Order> items = new ArrayList<>();
    private OnOrderActionListener listener;

    public void setListener(OnOrderActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Order> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Order order = items.get(position);
        String resto = order.restaurant != null ? order.restaurant.name : "Restaurant";
        h.tvTitle.setText(String.format(Locale.getDefault(), "Commande #%d - %s", order.id, resto));
        h.tvMeta.setText(String.format(Locale.getDefault(), "%s | %.2f MAD", label(order.status), order.totalPrice));
        h.btnTrack.setOnClickListener(v -> {
            if (listener != null) listener.onTrack(order);
        });
        h.btnReturn.setOnClickListener(v -> {
            if (listener != null) listener.onReturn(order);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String label(String status) {
        if ("PENDING".equals(status)) return "En attente";
        if ("ACCEPTED".equals(status)) return "Acceptée";
        if ("PREPARING".equals(status)) return "Préparation";
        if ("READY".equals(status)) return "Prête";
        if ("DELIVERED".equals(status)) return "Livrée";
        if ("CANCELLED".equals(status)) return "Annulée";
        return status != null ? status : "";
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvMeta;
        final MaterialButton btnTrack, btnReturn;

        VH(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            btnTrack = itemView.findViewById(R.id.btnTrack);
            btnReturn = itemView.findViewById(R.id.btnReturn);
        }
    }
}
