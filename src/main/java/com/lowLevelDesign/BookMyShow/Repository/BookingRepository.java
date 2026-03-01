package com.lowLevelDesign.BookMyShow.Repository;

import com.lowLevelDesign.BookMyShow.Models.Booking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingRepository {
    public  final Map<String , Booking> map = new HashMap<>();

    public Booking save(Booking booking) {
        return map.put(booking.getId(), booking);
    }
    public Booking get(String id) {
        return map.get(id);
    }
    public List<Booking> getAll() {
        return new ArrayList<>(map.values());
    }
}
