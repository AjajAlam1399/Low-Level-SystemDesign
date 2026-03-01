package com.lowLevelDesign.BookMyShow.Repository;

import com.lowLevelDesign.BookMyShow.Models.Theater;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TheaterRepository {
    private final Map<String, Theater> map= new HashMap<>();

    public Theater save(Theater theater) {
        return map.put(theater.getId(), theater);
    }
    public Theater get(String id) {
        return map.get(id);
    }
    public List<Theater> getAll() {
        return new ArrayList<>(map.values());

    }
}
