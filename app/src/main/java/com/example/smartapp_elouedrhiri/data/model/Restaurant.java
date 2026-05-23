package com.example.smartapp_elouedrhiri.data.model;

import com.google.gson.annotations.SerializedName;

public class Restaurant {
    public long id;
    @SerializedName(value = "owner_id", alternate = "ownerId") public long ownerId;
    public String name;
    public String description;
    @SerializedName(value = "photo_url", alternate = "photoUrl") public String photoUrl;
    public String address;
    public double latitude;
    public double longitude;
    public String phone;
    @SerializedName(value = "opening_time", alternate = "openingTime") public String openingTime;
    @SerializedName(value = "closing_time", alternate = "closingTime") public String closingTime;
    public float rating;
    @SerializedName(value = "is_open", alternate = "isOpen") public boolean isOpen;
    @SerializedName(value = "is_approved", alternate = "isApproved") public boolean isApproved;
}
