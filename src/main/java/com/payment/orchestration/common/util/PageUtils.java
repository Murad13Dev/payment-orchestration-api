package com.payment.orchestration.common.util;

import com.payment.orchestration.config.WebMvcConfig;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/**
 * Utility for building PageRequest objects with an enforced maximum page size.
 * Prevents unbounded queries caused by large client-supplied size values.
 */
public final class PageUtils {

    private PageUtils() {}

    public static PageRequest of(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(0, page), clamp(size), sort);
    }

    public static PageRequest of(int page, int size) {
        return PageRequest.of(Math.max(0, page), clamp(size));
    }

    private static int clamp(int size) {
        return Math.min(Math.max(1, size), WebMvcConfig.MAX_PAGE_SIZE);
    }
}
