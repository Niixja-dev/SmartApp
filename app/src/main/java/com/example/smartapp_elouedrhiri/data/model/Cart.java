package com.example.smartapp_elouedrhiri.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Cart {
    public long id;
    @SerializedName(value = "client_id", alternate = "clientId")     public long clientId;
    @SerializedName(value = "restaurant_id", alternate = "restaurantId") public Long restaurantId;
    public Restaurant restaurant;
    public List<CartItem> items;
    public double total;

    public static class CartItem {
        public long id;
        @SerializedName(value = "cart_id", alternate = "cartId") public long cartId;
        @SerializedName(value = "dish_id", alternate = "dishId") public long dishId;
        public int quantity;
        public Dish dish;
    }
}
