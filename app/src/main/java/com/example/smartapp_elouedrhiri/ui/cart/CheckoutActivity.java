package com.example.smartapp_elouedrhiri.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.smartapp_elouedrhiri.R;
import com.example.smartapp_elouedrhiri.data.api.ApiClient;
import com.example.smartapp_elouedrhiri.data.api.ApiService;
import com.example.smartapp_elouedrhiri.data.model.Address;
import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.Order;
import com.example.smartapp_elouedrhiri.ui.orders.OrderTrackingActivity;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {
    private ApiService api;
    private RadioGroup rgAddresses, rgPayment;
    private TextInputEditText etStreet, etCity;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);
        api = ApiClient.getApiService();
        rgAddresses = findViewById(R.id.rgAddresses);
        rgPayment = findViewById(R.id.rgPayment);
        etStreet = findViewById(R.id.etStreet);
        etCity = findViewById(R.id.etCity);
        progress = findViewById(R.id.progress);
        findViewById(R.id.btnCreateAddress).setOnClickListener(v -> createAddress());
        findViewById(R.id.btnCreateOrder).setOnClickListener(v -> createOrder());
        loadAddresses();
    }

    private void loadAddresses() {
        api.listAddresses().enqueue(new Callback<ApiResponse<List<Address>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Address>>> call, Response<ApiResponse<List<Address>>> response) {
                rgAddresses.removeAllViews();
                if (response.isSuccessful() && response.body() != null && response.body().success && response.body().data != null) {
                    for (Address address : response.body().data) addAddressRadio(address);
                }
            }

            @Override public void onFailure(Call<ApiResponse<List<Address>>> call, Throwable t) {}
        });
    }

    private void addAddressRadio(Address address) {
        RadioButton rb = new RadioButton(this);
        rb.setId((int) address.id);
        rb.setText(address.label + " - " + address.street + ", " + address.city);
        rb.setTextColor(getColor(R.color.text_primary));
        rgAddresses.addView(rb);
        if (address.isDefault || rgAddresses.getCheckedRadioButtonId() == -1) rb.setChecked(true);
    }

    private void createAddress() {
        String street = etStreet.getText() != null ? etStreet.getText().toString().trim() : "";
        String city = etCity.getText() != null ? etCity.getText().toString().trim() : "";
        if (street.isEmpty() || city.isEmpty()) {
            Toast.makeText(this, "Rue et ville requises", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("label", "Adresse");
        body.put("street", street);
        body.put("city", city);
        body.put("latitude", 33.5731);
        body.put("longitude", -7.5898);
        body.put("isDefault", true);
        api.createAddress(body).enqueue(new Callback<ApiResponse<Address>>() {
            @Override
            public void onResponse(Call<ApiResponse<Address>> call, Response<ApiResponse<Address>> response) {
                Toast.makeText(CheckoutActivity.this, "Adresse ajoutée", Toast.LENGTH_SHORT).show();
                loadAddresses();
            }

            @Override
            public void onFailure(Call<ApiResponse<Address>> call, Throwable t) {
                Toast.makeText(CheckoutActivity.this, "Erreur adresse", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createOrder() {
        int addressId = rgAddresses.getCheckedRadioButtonId();
        if (addressId == -1) {
            Toast.makeText(this, "Choisissez ou ajoutez une adresse", Toast.LENGTH_SHORT).show();
            return;
        }
        progress.setVisibility(View.VISIBLE);
        String payment = rgPayment.getCheckedRadioButtonId() == R.id.rbCard ? "CARD" : "CASH";
        api.createOrder(new ApiService.CreateOrderRequest(addressId, payment)).enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                progress.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Order order = response.body().data;
                    Toast.makeText(CheckoutActivity.this, "Commande créée", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(CheckoutActivity.this, OrderTrackingActivity.class);
                    intent.putExtra(OrderTrackingActivity.EXTRA_ORDER_ID, order.id);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(CheckoutActivity.this, "Commande impossible", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                progress.setVisibility(View.GONE);
                Toast.makeText(CheckoutActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

