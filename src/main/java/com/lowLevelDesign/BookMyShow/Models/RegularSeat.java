package com.lowLevelDesign.BookMyShow.Models;

import com.lowLevelDesign.BookMyShow.EnumType.SeatType;

public class RegularSeat extends Seat {

    public RegularSeat(String id , double price){
        super(id,price);
    }

    @Override
    public SeatType getSeatType() {
        return SeatType.REGULAR;
    }
}
