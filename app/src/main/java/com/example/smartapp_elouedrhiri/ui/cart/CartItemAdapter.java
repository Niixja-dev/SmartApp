package com.example.smartapp_elouedrhiri.ui.cart;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.model.Cart;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartItemAdapter extends RecyclerView.Adapter<CartItemAdapter.VH> {
    private final List<Cart.CartItem> items = new ArrayList<>();

    public void setData(List<Cart.CartItem> data) {
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Cart.CartItem item = items.get(position);
        String name = item.dish != null ? item.dish.name : "Plat";
        double price = item.dish != null ? item.dish.price : 0;
        h.tvName.setText(name);
        h.tvMeta.setText(String.format(Locale.getDefault(), "%d x %.2f MAD", item.quantity, price));
        h.tvTotal.setText(String.format(Locale.getDefault(), "%.2f MAD", price * item.quantity));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvName, tvMeta, tvTotal;

        VH(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvMeta = itemView.findViewById(R.id.tvMeta);
            tvTotal = itemView.findViewById(R.id.tvTotal);
        }
    }
}

