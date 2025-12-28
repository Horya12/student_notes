package com.example.studentnotesapp.models;

import com.google.gson.annotations.SerializedName;

/**
 * Model for motivational quotes from public API
 * Using ZenQuotes API as an example public API integration
 */
public class Quote {
    @SerializedName("q")
    private String quote;
    
    @SerializedName("a")
    private String author;
    
    @SerializedName("h")
    private String htmlContent;

    public Quote() {
    }

    public Quote(String quote, String author) {
        this.quote = quote;
        this.author = author;
    }

    public String getQuote() {
        return quote;
    }

    public void setQuote(String quote) {
        this.quote = quote;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getHtmlContent() {
        return htmlContent;
    }

    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
    }
}
