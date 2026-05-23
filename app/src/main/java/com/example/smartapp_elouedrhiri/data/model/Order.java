package com.example.smartapp_elouedrhiri.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Order {
    public long id;
    @SerializedName(value = "client_id", alternate = "clientId")      public long clientId;
    @SerializedName(value = "restaurant_id", alternate = "restaurantId")  public long restaurantId;
    @SerializedName(value = "address_id", alternate = "addressId")     public long addressId;
    @SerializedName(value = "total_price", alternate = "totalPrice")    public double totalPrice;
    @SerializedName(value = "delivery_fee", alternate = "deliveryFee")   public double deliveryFee;
    public String status;
    @SerializedName(value = "payment_method", alternate = "paymentMethod") public String paymentMethod;
    @SerializedName(value = "created_at", alternate = "createdAt")     public String createdAt;

    public Restaurant restaurant;
    public Address address;
    public User client;
    public List<OrderItem> items;

    public static class OrderItem {
        public long id;
        @SerializedName(value = "order_id", alternate = "orderId")       public long orderId;
        @SerializedName(value = "dish_id", alternate = "dishId")        public Long dishId;
        @SerializedName(value = "dish_name", alternate = "dishName")      public String dishName;
        @SerializedName(value = "price_at_order", alternate = "priceAtOrder") public double priceAtOrder;
        public int quantity;
    }
}
