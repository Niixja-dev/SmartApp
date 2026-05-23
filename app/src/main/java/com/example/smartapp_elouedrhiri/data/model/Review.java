package com.example.smartapp_elouedrhiri.data.model;

import com.google.gson.annotations.SerializedName;

public class Review {
    public long id;
    @SerializedName("client_id")     public long clientId;
    @SerializedName("restaurant_id") public long restaurantId;
    @SerializedName("order_id")      public long orderId;
    public int rating;
    public String comment;
    @SerializedName("created_at")    public String createdAt;
    public User client;
}
