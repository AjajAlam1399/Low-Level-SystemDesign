package com.lowLevelDesign.BookMyShow.Repository;

import com.lowLevelDesign.BookMyShow.Models.Show;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShowRepository {
    private final Map<String, Show> map = new HashMap<>();

    public Show save(Show show) {
        return map.put(show.getId(), show);
    }
    public Show get(String id) {
        return map.get(id);
    }
    public List<Show> getAll() {
        return new ArrayList<>(map.values());
    }
}
