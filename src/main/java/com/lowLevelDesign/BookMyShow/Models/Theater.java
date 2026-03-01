package com.lowLevelDesign.BookMyShow.Models;

import lombok.Getter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Getter
public class Theater {
    private final String id;
    private final String name;
    private final Map<String,Screen> screens = new HashMap<>();

    public Theater(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void addScreen(Screen screen) {
        screens.put(screen.getId(),screen);
    }
    public void removeScreen(Screen screen) {
        screens.remove(screen.getId());
    }
    public Screen getScreen(String id) {
        return screens.get(id);
    }
}
