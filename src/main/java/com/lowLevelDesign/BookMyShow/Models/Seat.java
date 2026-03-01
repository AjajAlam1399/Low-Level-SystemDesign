package com.lowLevelDesign.BookMyShow.Models;

import com.lowLevelDesign.BookMyShow.EnumType.SeatType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public abstract class Seat {
    private final String id;
    private final double price;
    public abstract SeatType getSeatType();
}
