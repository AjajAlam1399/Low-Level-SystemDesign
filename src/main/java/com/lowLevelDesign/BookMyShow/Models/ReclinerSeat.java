package com.lowLevelDesign.BookMyShow.Models;

import com.lowLevelDesign.BookMyShow.EnumType.SeatType;

public class ReclinerSeat extends Seat {

    public ReclinerSeat(String id, double price) {
        super(id, price);
    }

    @Override
    public SeatType getSeatType() {
        return SeatType.RECLINER;
    }
}
