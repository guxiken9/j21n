package com.example;

import java.text.SimpleDateFormat;

public class InternalApiUsage {
    private final ThreadLocal<String> cache = new ThreadLocal<>();

    public String format() {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
        return format.format(new java.util.Date()) + cache.get();
    }
}
