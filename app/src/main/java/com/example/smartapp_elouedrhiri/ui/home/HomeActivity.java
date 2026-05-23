package com.example.smartapp_elouedrhiri.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.auth.AuthManager;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.Category;
import com.example.smartapp_elouedrhiri.data.model.Restaurant;
import com.example.smartapp_elouedrhiri.data.model.User;
import com.example.smartapp_elouedrhiri.data.session.SessionManager;
import com.example.smartapp_elouedrhiri.ui.auth.LoginActivity;
import com.example.smartapp_elouedrhiri.ui.cart.CartActivity;
import com.example.smartapp_elouedrhiri.ui.chat.ChatAssistantActivity;
import com.example.smartapp_elouedrhiri.ui.map.RestaurantMapActivity;
import com.example.smartapp_elouedrhiri.ui.orders.OrderHistoryActivity;
import com.example.smartapp_elouedrhiri.ui.profile.ProfileActivity;
import com.example.smartapp_elouedrhiri.ui.restaurant.RestaurantDetailActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private final AuthManager authManager = new AuthManager();
    private SessionManager session;
    private ApiService api;

    private TextView tvWelcome, tvEmpty;
    private View progress;
    private TextInputEditText etSearch;
    private SwipeRefreshLayout swipeRefresh;
    private androidx.recyclerview.widget.RecyclerView rvCategories, rvRestaurants;
    private CategoryAdapter catAdapter;
    private RestaurantAdapter restoAdapter;

    private List<Category> categories = new ArrayList<>();
    private List<Restaurant> allRestaurants = new ArrayList<>();
    private Long selectedCategoryId = null;
    private String currentSearch = "";
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        session = new SessionManager(this);
        api = ApiClient.getApiService();

        initViews();
        setupAdapters();
        setupListeners();

        User user = session.getUser();
        if (user != null) {
            tvWelcome.setText(user.name);
        } else {
            tvWelcome.setText("Invité");
        }

        loadCategories();
        loadRestaurants();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvEmpty = findViewById(R.id.tvEmpty);
        progress = findViewById(R.id.progress);
        etSearch = findViewById(R.id.etSearch);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        rvCategories = findViewById(R.id.rvCategories);
        rvRestaurants = findViewById(R.id.rvRestaurants);

        FloatingActionButton fabLogout = findViewById(R.id.fabLogout);
        fabLogout.setOnClickListener(v -> logout());
        findViewById(R.id.profileCard).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.btnCart).setOnClickListener(v ->
                startActivity(new Intent(this, CartActivity.class)));
        findViewById(R.id.btnMap).setOnClickListener(v ->
                startActivity(new Intent(this, RestaurantMapActivity.class)));
        findViewById(R.id.btnOrders).setOnClickListener(v ->
                startActivity(new Intent(this, OrderHistoryActivity.class)));
        findViewById(R.id.btnAssistant).setOnClickListener(v ->
                startActivity(new Intent(this, ChatAssistantActivity.class)));
    }

    private void setupAdapters() {
        catAdapter = new CategoryAdapter();
        rvCategories.setAdapter(catAdapter);

        restoAdapter = new RestaurantAdapter();
        rvRestaurants.setAdapter(restoAdapter);
    }

    private void setupListeners() {
        catAdapter.setOnCategoryClickListener((cat, pos) -> {
            selectedCategoryId = (pos == 0) ? null : cat.id;
            filterRestaurants();
        });

        restoAdapter.setOnRestaurantClickListener(r -> {
            Intent intent = new Intent(this, RestaurantDetailActivity.class);
            intent.putExtra(RestaurantDetailActivity.EXTRA_RESTAURANT_ID, r.id);
            startActivity(intent);
        });

        swipeRefresh.setColorSchemeColors(getColor(R.color.md_primary));
        swipeRefresh.setOnRefreshListener(this::loadRestaurants);

        // Debounced search
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                currentSearch = s.toString().trim();
                searchRunnable = () -> loadRestaurants();
                searchHandler.postDelayed(searchRunnable, 400);
            }
        });
    }

    private void loadCategories() {
        api.listCategories().enqueue(new Callback<ApiResponse<List<Category>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Category>>> call, Response<ApiResponse<List<Category>>> resp) {
                if (resp.isSuccessful() && resp.body() != null && resp.body().success) {
                    categories = resp.body().data != null ? resp.body().data : new ArrayList<>();
                    catAdapter.setData(categories);
                }
            }
            @Override public void onFailure(Call<ApiResponse<List<Category>>> call, Throwable t) {}
        });
    }

    private void loadRestaurants() {
        swipeRefresh.setRefreshing(true);
        progress.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        api.listRestaurants(currentSearch.isEmpty() ? null : currentSearch,
                selectedCategoryId, null).enqueue(new Callback<ApiResponse<List<Restaurant>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Restaurant>>> call, Response<ApiResponse<List<Restaurant>>> resp) {
                swipeRefresh.setRefreshing(false);
                progress.setVisibility(View.GONE);
                if (resp.isSuccessful() && resp.body() != null && resp.body().success) {
                    allRestaurants = resp.body().data != null ? resp.body().data : new ArrayList<>();
                    restoAdapter.setData(allRestaurants);
                    tvEmpty.setVisibility(allRestaurants.isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                }
            }
            @Override
            public void onFailure(Call<ApiResponse<List<Restaurant>>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                progress.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(HomeActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterRestaurants() {
        loadRestaurants();
    }

    private void logout() {
        authManager.signOut();
        session.clear();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
