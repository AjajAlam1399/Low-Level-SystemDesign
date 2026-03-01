package com.lowLevelDesign.BookMyShow.Strategy.PaymentStrategy;

import com.lowLevelDesign.BookMyShow.Models.Booking;

public interface PaymentStrategy {
    public void pay(Booking booking);
}
