package com.example.smartapp_elouedrhiri.data.model;

import com.google.gson.annotations.SerializedName;

public class User {
    public long id;
    @SerializedName(value = "firebase_uid", alternate = "firebaseUid") public String firebaseUid;
    public String email;
    public String name;
    public String phone;
    @SerializedName(value = "photo_url", alternate = "photoUrl") public String photoUrl;
    public String role; // "CLIENT" ou "RESTAURATEUR"
}
