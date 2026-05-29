package com.tonguehealth.backend.common;

import java.util.List;
import java.util.Map;


public class PageResponse {

    public static <T> Map<String, Object> of(List<T> items) {
        return Map.of("results", items);
    }
}
