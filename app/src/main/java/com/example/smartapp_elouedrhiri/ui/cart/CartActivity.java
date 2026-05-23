package com.example.smartapp_elouedrhiri.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.Cart;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {
    private ApiService api;
    private CartItemAdapter adapter;
    private View progress;
    private TextView tvRestaurant, tvTotal, tvEmpty;
    private MaterialButton btnCheckout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        api = ApiClient.getApiService();
        progress = findViewById(R.id.progress);
        tvRestaurant = findViewById(R.id.tvRestaurant);
        tvTotal = findViewById(R.id.tvTotal);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnCheckout = findViewById(R.id.btnCheckout);
        adapter = new CartItemAdapter();
        ((RecyclerView) findViewById(R.id.rvCart)).setAdapter(adapter);
        btnCheckout.setOnClickListener(v -> startActivity(new Intent(this, CheckoutActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {
        progress.setVisibility(View.VISIBLE);
        api.getCart().enqueue(new Callback<ApiResponse<Cart>>() {
            @Override
            public void onResponse(Call<ApiResponse<Cart>> call, Response<ApiResponse<Cart>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    bindCart(response.body().data);
                } else {
                    Toast.makeText(CartActivity.this, "Panier indisponible", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Cart>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(CartActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindCart(Cart cart) {
        boolean empty = cart == null || cart.items == null || cart.items.isEmpty();
        adapter.setData(empty ? null : cart.items);
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        btnCheckout.setEnabled(!empty);
        tvRestaurant.setText(cart != null && cart.restaurant != null ? cart.restaurant.name : "");
        tvTotal.setText(String.format(Locale.getDefault(), "Total: %.2f MAD", cart != null ? cart.total : 0));
    }
}
