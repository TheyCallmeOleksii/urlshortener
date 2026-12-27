package com.example.urlshortener.common;

public class ShortCodeGenerationException extends RuntimeException {
    public ShortCodeGenerationException() {
        super("Could not generate a unique short code, please try again");
    }
}