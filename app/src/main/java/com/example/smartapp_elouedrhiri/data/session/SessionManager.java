package com.example.smartapp_elouedrhiri.data.session;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.smartapp_elouedrhiri.data.model.User;
import com.google.gson.Gson;

/**
 * Stocke localement (SharedPreferences) le profil de l'utilisateur connecté
 * pour éviter de le re-fetcher à chaque démarrage.
 */
public class SessionManager {

    private static final String PREFS = "smartapp_session";
    private static final String KEY_USER = "current_user";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public SessionManager(Context ctx) {
        this.prefs = ctx.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveUser(User user) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply();
    }

    public User getUser() {
        String json = prefs.getString(KEY_USER, null);
        if (json == null) return null;
        try { return gson.fromJson(json, User.class); }
        catch (Exception e) { return null; }
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
