package com.lowLevelDesign.RateLimiter.model;

import com.lowLevelDesign.RateLimiter.EnumType.UserTire;
import lombok.*;

@AllArgsConstructor
@Getter
public class User {
    private final String userId;
    private final UserTire userTire;
}
