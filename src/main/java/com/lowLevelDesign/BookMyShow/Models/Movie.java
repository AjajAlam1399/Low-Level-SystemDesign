package com.lowLevelDesign.BookMyShow.Models;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Movie {
    private final String id;
    private final String name;
    private final int durationInMinutes;
}
