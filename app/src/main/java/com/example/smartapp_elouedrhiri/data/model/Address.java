package com.example.smartapp_elouedrhiri.data.model;

import com.google.gson.annotations.SerializedName;

public class Address {
    public long id;
    @SerializedName(value = "client_id", alternate = "clientId") public long clientId;
    public String label;
    public String street;
    public String city;
    public double latitude;
    public double longitude;
    @SerializedName(value = "is_default", alternate = "isDefault") public boolean isDefault;
}
