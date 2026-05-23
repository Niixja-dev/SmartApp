package com.example.smartapp_elouedrhiri.ui.orders;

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
import com.example.smartapp_elouedrhiri.data.model.Order;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderHistoryActivity extends AppCompatActivity {
    private ApiService api;
    private OrderAdapter adapter;
    private View progress;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);
        api = ApiClient.getApiService();
        progress = findViewById(R.id.progress);
        tvEmpty = findViewById(R.id.tvEmpty);
        adapter = new OrderAdapter();
        adapter.setListener(new OrderAdapter.OnOrderActionListener() {
            @Override public void onTrack(Order order) {
                startActivity(new Intent(OrderHistoryActivity.this, OrderTrackingActivity.class)
                        .putExtra(OrderTrackingActivity.EXTRA_ORDER_ID, order.id));
            }

            @Override public void onReturn(Order order) {
                startActivity(new Intent(OrderHistoryActivity.this, OrderReturnActivity.class)
                        .putExtra(OrderReturnActivity.EXTRA_ORDER_ID, order.id));
            }
        });
        ((RecyclerView) findViewById(R.id.rvOrders)).setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        progress.setVisibility(View.VISIBLE);
        api.listOrders(null).enqueue(new Callback<ApiResponse<List<Order>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Order>>> call, Response<ApiResponse<List<Order>>> response) {
                progress.setVisibility(View.GONE);
                List<Order> orders = response.isSuccessful() && response.body() != null && response.body().success ? response.body().data : null;
                adapter.setData(orders);
                tvEmpty.setVisibility(orders == null || orders.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Order>>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(OrderHistoryActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
