package com.lowLevelDesign.BookMyShow.Repository;

import com.lowLevelDesign.BookMyShow.Models.Movie;

import java.util.HashMap;
import java.util.Map;

public class MovieRepository {
    private final Map<String, Movie> map = new HashMap<>();

    public Movie save(Movie movie) {
        map.put(movie.getId(), movie);
        return movie;
    }
    public Movie get(String id) {
        return map.get(id);
    }
}
