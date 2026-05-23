package com.example.smartapp_elouedrhiri.data.model;

import com.google.gson.annotations.SerializedName;

public class Dish {
    public long id;
    @SerializedName(value = "restaurant_id", alternate = "restaurantId") public long restaurantId;
    @SerializedName(value = "category_id", alternate = "categoryId")   public long categoryId;
    public String name;
    public String description;
    public double price;
    @SerializedName(value = "photo_url", alternate = "photoUrl") public String photoUrl;
    @SerializedName(value = "is_available", alternate = "isAvailable") public boolean isAvailable;
    public Category category;
}
