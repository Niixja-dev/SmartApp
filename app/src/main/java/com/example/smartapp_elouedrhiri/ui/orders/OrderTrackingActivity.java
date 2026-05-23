package com.example.smartapp_elouedrhiri.ui.orders;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.Order;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderTrackingActivity extends AppCompatActivity implements OnMapReadyCallback {
    public static final String EXTRA_ORDER_ID = "order_id";

    private ApiService api;
    private long orderId;
    private GoogleMap map;
    private Order order;
    private TextView tvTitle, tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_tracking);
        api = ApiClient.getApiService();
        orderId = getIntent().getLongExtra(EXTRA_ORDER_ID, -1);
        tvTitle = findViewById(R.id.tvTitle);
        tvStatus = findViewById(R.id.tvStatus);
        SupportMapFragment fragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (fragment != null) fragment.getMapAsync(this);
        loadOrder();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        renderMap();
    }

    private void loadOrder() {
        api.getOrder(orderId).enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    order = response.body().data;
                    bindOrder();
                    renderMap();
                } else {
                    Toast.makeText(OrderTrackingActivity.this, "Commande introuvable", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                Toast.makeText(OrderTrackingActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindOrder() {
        if (order == null) return;
        tvTitle.setText("Commande #" + order.id);
        tvStatus.setText("Statut: " + label(order.status) + " | Trajet restaurant -> adresse client");
    }

    private void renderMap() {
        if (map == null || order == null || order.restaurant == null || order.address == null) return;
        LatLng restaurant = new LatLng(order.restaurant.latitude, order.restaurant.longitude);
        LatLng client = new LatLng(order.address.latitude, order.address.longitude);
        LatLng courier = interpolate(restaurant, client, progressFor(order.status));

        map.clear();
        map.addMarker(new MarkerOptions().position(restaurant).title(order.restaurant.name)
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
        map.addMarker(new MarkerOptions().position(client).title("Adresse de livraison")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
        map.addMarker(new MarkerOptions().position(courier).title("Livreur - " + label(order.status))
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
        map.addPolyline(new PolylineOptions().add(restaurant, courier, client).color(getColor(R.color.brand_primary)).width(8f));
        map.animateCamera(CameraUpdateFactory.newLatLngBounds(new LatLngBounds.Builder()
                .include(restaurant).include(client).include(courier).build(), 120));
    }

    private LatLng interpolate(LatLng start, LatLng end, double percent) {
        return new LatLng(start.latitude + (end.latitude - start.latitude) * percent,
                start.longitude + (end.longitude - start.longitude) * percent);
    }

    private double progressFor(String status) {
        if ("PENDING".equals(status)) return 0.05;
        if ("ACCEPTED".equals(status)) return 0.15;
        if ("PREPARING".equals(status)) return 0.30;
        if ("READY".equals(status)) return 0.55;
        if ("DELIVERED".equals(status)) return 1.0;
        return 0.0;
    }

    private String label(String status) {
        if ("PENDING".equals(status)) return "en attente";
        if ("ACCEPTED".equals(status)) return "acceptée";
        if ("PREPARING".equals(status)) return "en préparation";
        if ("READY".equals(status)) return "en livraison";
        if ("DELIVERED".equals(status)) return "livrée";
        if ("CANCELLED".equals(status)) return "annulée";
        return status != null ? status : "";
    }
}

