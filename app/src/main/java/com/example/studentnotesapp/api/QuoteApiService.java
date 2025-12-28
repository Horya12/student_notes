package com.example.studentnotesapp.api;

import com.example.studentnotesapp.models.Quote;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

/**
 * Retrofit API interface for ZenQuotes API
 * Public API integration for motivational quotes
 */
public interface QuoteApiService {
    
    /**
     * Get today's quote
     */
    @GET("today")
    Call<List<Quote>> getTodayQuote();
    
    /**
     * Get random quote
     */
    @GET("random")
    Call<List<Quote>> getRandomQuote();
}
