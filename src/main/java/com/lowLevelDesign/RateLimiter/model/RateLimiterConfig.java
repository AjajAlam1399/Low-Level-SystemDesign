package com.lowLevelDesign.RateLimiter.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class RateLimiterConfig {
    private final Long maxRequests;
    private final Long windowInSeconds;
}
