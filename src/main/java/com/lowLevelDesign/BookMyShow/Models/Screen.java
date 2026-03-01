package com.lowLevelDesign.BookMyShow.Models;

import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class Screen {
    private String id;
    private Map<String,Seat> seats= new HashMap<>();

    public Screen(String id) {
        this.id = id;
    }
    public void addSeat(Seat seat) {
        seats.put(seat.getId(),seat);
    }
    public void removeSeat(Seat seat) {
        seats.remove(seat.getId());
    }
    public Seat getSeat(String id) {
        return seats.get(id);
    }
    public List<Seat> getSeats() {
        return new ArrayList<>(seats.values());
    }
}
