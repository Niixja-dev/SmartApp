package com.example.smartapp_elouedrhiri.ui.restaurant;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.Cart;
import com.example.smartapp_elouedrhiri.data.model.Dish;
import com.example.smartapp_elouedrhiri.data.model.Restaurant;
import com.example.smartapp_elouedrhiri.ui.cart.CartActivity;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RestaurantDetailActivity extends AppCompatActivity {
    public static final String EXTRA_RESTAURANT_ID = "restaurant_id";

    private ApiService api;
    private long restaurantId;
    private DishAdapter adapter;
    private View progress;
    private TextView tvEmpty;
    private ExtendedFloatingActionButton fabCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant_detail);
        api = ApiClient.getApiService();
        restaurantId = getIntent().getLongExtra(EXTRA_RESTAURANT_ID, -1);
        if (restaurantId <= 0) {
            finish();
            return;
        }

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
        progress = findViewById(R.id.progressDishes);
        tvEmpty = findViewById(R.id.tvEmptyDishes);
        fabCart = findViewById(R.id.fabCart);
        fabCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));

        adapter = new DishAdapter();
        adapter.setOnAddClickListener(this::addToCart);
        RecyclerView rv = findViewById(R.id.rvDishes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        loadRestaurant();
        loadDishes();
    }

    private void loadRestaurant() {
        api.getRestaurant(restaurantId).enqueue(new Callback<ApiResponse<Restaurant>>() {
            @Override
            public void onResponse(Call<ApiResponse<Restaurant>> call, Response<ApiResponse<Restaurant>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    bindRestaurant(response.body().data);
                }
            }

            @Override public void onFailure(Call<ApiResponse<Restaurant>> call, Throwable t) {}
        });
    }

    private void bindRestaurant(Restaurant r) {
        if (r == null) return;
        ((CollapsingToolbarLayout) findViewById(R.id.collapsingToolbar)).setTitle(r.name);
        ((TextView) findViewById(R.id.tvName)).setText(r.name);
        ((TextView) findViewById(R.id.tvRating)).setText(String.format(Locale.getDefault(), "%.1f", r.rating));
        ((TextView) findViewById(R.id.tvStatus)).setText(r.isOpen ? "Ouvert" : "Fermé");
        ((TextView) findViewById(R.id.tvHours)).setText((r.openingTime != null ? r.openingTime : "") + " - " + (r.closingTime != null ? r.closingTime : ""));
        ((TextView) findViewById(R.id.tvDescription)).setText(r.description != null ? r.description : "");
        ((TextView) findViewById(R.id.tvAddress)).setText(r.address);
        ImageView photo = findViewById(R.id.ivRestaurantPhoto);
        if (r.photoUrl != null && !r.photoUrl.isEmpty()) Glide.with(this).load(r.photoUrl).into(photo);
    }

    private void loadDishes() {
        progress.setVisibility(View.VISIBLE);
        api.getRestaurantDishes(restaurantId).enqueue(new Callback<ApiResponse<List<Dish>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Dish>>> call, Response<ApiResponse<List<Dish>>> response) {
                progress.setVisibility(View.GONE);
                List<Dish> dishes = response.isSuccessful() && response.body() != null && response.body().success
                        ? response.body().data : new ArrayList<>();
                adapter.setData(dishes);
                tvEmpty.setVisibility(dishes == null || dishes.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Dish>>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(RestaurantDetailActivity.this, "Erreur chargement menu", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addToCart(Dish dish) {
        api.addCartItem(new ApiService.CartAddItemRequest(dish.id, 1)).enqueue(new Callback<ApiResponse<Cart>>() {
            @Override
            public void onResponse(Call<ApiResponse<Cart>> call, Response<ApiResponse<Cart>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    fabCart.setVisibility(View.VISIBLE);
                    Toast.makeText(RestaurantDetailActivity.this, "Ajouté au panier", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(RestaurantDetailActivity.this, "Impossible d'ajouter", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Cart>> call, Throwable t) {
                Toast.makeText(RestaurantDetailActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
