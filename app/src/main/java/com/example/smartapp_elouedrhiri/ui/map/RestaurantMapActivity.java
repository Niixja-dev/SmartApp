package com.example.smartapp_elouedrhiri.ui.map;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.Restaurant;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RestaurantMapActivity extends AppCompatActivity implements OnMapReadyCallback {
    private ApiService api;
    private GoogleMap map;
    private TextView tvStatus;
    private List<Restaurant> restaurants;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_map);
        api = ApiClient.getApiService();
        tvStatus = findViewById(R.id.tvStatus);

        SupportMapFragment fragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (fragment != null) fragment.getMapAsync(this);

        loadRestaurants();
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.getUiSettings().setZoomControlsEnabled(true);
        map.getUiSettings().setCompassEnabled(true);
        renderRestaurants();
    }

    private void loadRestaurants() {
        api.listRestaurants(null, null, null).enqueue(new Callback<ApiResponse<List<Restaurant>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Restaurant>>> call,
                                   Response<ApiResponse<List<Restaurant>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    restaurants = response.body().data;
                    renderRestaurants();
                } else {
                    tvStatus.setText("Impossible de charger les restaurants.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Restaurant>>> call, Throwable t) {
                tvStatus.setText("Erreur réseau pendant le chargement.");
                Toast.makeText(RestaurantMapActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderRestaurants() {
        if (map == null || restaurants == null) return;
        map.clear();
        if (restaurants.isEmpty()) {
            tvStatus.setText("Aucun restaurant à afficher.");
            return;
        }

        LatLngBounds.Builder bounds = new LatLngBounds.Builder();
        int count = 0;
        for (Restaurant restaurant : restaurants) {
            LatLng position = new LatLng(restaurant.latitude, restaurant.longitude);
            bounds.include(position);
            count++;
            map.addMarker(new MarkerOptions()
                    .position(position)
                    .title(restaurant.name)
                    .snippet(String.format(Locale.getDefault(), "%.1f/5 - %s",
                            restaurant.rating,
                            restaurant.isOpen ? "Ouvert" : "Fermé"))
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            restaurant.isOpen ? BitmapDescriptorFactory.HUE_GREEN : BitmapDescriptorFactory.HUE_RED)));
        }

        tvStatus.setText(count + " restaurants affichés sur la carte.");
        map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 120));
    }
}
