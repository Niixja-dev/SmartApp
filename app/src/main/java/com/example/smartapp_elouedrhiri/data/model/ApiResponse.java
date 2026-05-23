package com.example.smartapp_elouedrhiri.data.model;

/**
 * Wrapper standard des réponses du backend : { success: bool, data: T, error?: { code, message } }
 */
public class ApiResponse<T> {
    public boolean success;
    public T data;
    public ApiError error;

    public static class ApiError {
        public String code;
        public String message;
    }
}
