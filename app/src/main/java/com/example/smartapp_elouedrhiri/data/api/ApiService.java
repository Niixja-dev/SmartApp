package com.example.smartapp_elouedrhiri.data.api;

import com.example.smartapp_elouedrhiri.data.model.ApiResponse;
import com.example.smartapp_elouedrhiri.data.model.Address;
import com.example.smartapp_elouedrhiri.data.model.Cart;
import com.example.smartapp_elouedrhiri.data.model.Category;
import com.example.smartapp_elouedrhiri.data.model.Dish;
import com.example.smartapp_elouedrhiri.data.model.Order;
import com.example.smartapp_elouedrhiri.data.model.Restaurant;
import com.example.smartapp_elouedrhiri.data.model.Review;
import com.example.smartapp_elouedrhiri.data.model.User;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Interface Retrofit avec tous les endpoints du backend SmartApp.
 * Le token Firebase est ajouté automatiquement par AuthInterceptor.
 */
public interface ApiService {

    // ===== Auth =====
    class AuthSyncRequest {
        public String name;
        public String role;     // "CLIENT" ou "RESTAURATEUR"
        public String phone;
        public AuthSyncRequest(String name, String role) {
            this.name = name;
            this.role = role;
        }
    }
    class AuthSyncResponse {
        public User user;
        public Boolean emailVerified;
    }

    @POST("auth/sync")
    Call<ApiResponse<AuthSyncResponse>> authSync(@Body AuthSyncRequest body);

    @GET("auth/me")
    Call<ApiResponse<User>> me();

    @POST("auth/logout")
    Call<ApiResponse<Object>> logout();

    // ===== Catégories =====
    @GET("categories")
    Call<ApiResponse<List<Category>>> listCategories();

    // ===== Restaurants =====
    @GET("restaurants")
    Call<ApiResponse<List<Restaurant>>> listRestaurants(@Query("search") String search,
                                                       @Query("categoryId") Long categoryId,
                                                       @Query("isOpen") Boolean isOpen);

    @GET("restaurants/{id}")
    Call<ApiResponse<Restaurant>> getRestaurant(@Path("id") long id);

    @GET("restaurants/{id}/dishes")
    Call<ApiResponse<List<Dish>>> getRestaurantDishes(@Path("id") long id);

    @GET("restaurants/{id}/reviews")
    Call<ApiResponse<List<Review>>> getRestaurantReviews(@Path("id") long id);

    // ===== Cart =====
    @GET("cart")
    Call<ApiResponse<Cart>> getCart();

    class CartAddItemRequest {
        public long dishId;
        public int quantity;
        public CartAddItemRequest(long dishId, int quantity) {
            this.dishId = dishId;
            this.quantity = quantity;
        }
    }

    @POST("cart/items")
    Call<ApiResponse<Cart>> addCartItem(@Body CartAddItemRequest body);

    class QuantityRequest {
        public int quantity;
        public QuantityRequest(int quantity) { this.quantity = quantity; }
    }

    @PATCH("cart/items/{itemId}")
    Call<ApiResponse<Cart>> updateCartItem(@Path("itemId") long itemId, @Body QuantityRequest body);

    @DELETE("cart/items/{itemId}")
    Call<ApiResponse<Cart>> removeCartItem(@Path("itemId") long itemId);

    @DELETE("cart")
    Call<ApiResponse<Object>> clearCart();

    // ===== Addresses =====
    @GET("addresses")
    Call<ApiResponse<List<Address>>> listAddresses();

    @POST("addresses")
    Call<ApiResponse<Address>> createAddress(@Body Map<String, Object> body);

    @PATCH("addresses/{id}")
    Call<ApiResponse<Address>> updateAddress(@Path("id") long id, @Body Map<String, Object> body);

    @DELETE("addresses/{id}")
    Call<ApiResponse<Object>> deleteAddress(@Path("id") long id);

    // ===== Orders =====
    class CreateOrderRequest {
        public long addressId;
        public String paymentMethod;
        public CreateOrderRequest(long addressId, String paymentMethod) {
            this.addressId = addressId;
            this.paymentMethod = paymentMethod;
        }
    }

    @POST("orders")
    Call<ApiResponse<Order>> createOrder(@Body CreateOrderRequest body);

    @GET("orders")
    Call<ApiResponse<List<Order>>> listOrders(@Query("status") String status);

    @GET("orders/{id}")
    Call<ApiResponse<Order>> getOrder(@Path("id") long id);

    class StatusRequest {
        public String status;
        public StatusRequest(String status) { this.status = status; }
    }

    @PATCH("orders/{id}/status")
    Call<ApiResponse<Order>> updateOrderStatus(@Path("id") long id, @Body StatusRequest body);

    // ===== Reviews =====
    class CreateReviewRequest {
        public int rating;
        public String comment;
        public CreateReviewRequest(int rating, String comment) {
            this.rating = rating;
            this.comment = comment;
        }
    }

    @POST("orders/{orderId}/review")
    Call<ApiResponse<Review>> createReview(@Path("orderId") long orderId, @Body CreateReviewRequest body);

    // ===== AI Assistant (Ollama local via backend) =====
    class AiRequest {
        public String message;
        public AiRequest(String message) { this.message = message; }
    }

    class AiResponse {
        public String answer;
        public String model;
        public String provider;
    }

    @POST("ai/recommend")
    Call<ApiResponse<AiResponse>> askAssistant(@Body AiRequest body);
}
