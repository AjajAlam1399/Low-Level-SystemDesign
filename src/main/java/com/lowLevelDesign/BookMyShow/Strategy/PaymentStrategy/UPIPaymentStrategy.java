package com.lowLevelDesign.BookMyShow.Strategy.PaymentStrategy;

import com.lowLevelDesign.BookMyShow.Models.Booking;

public class UPIPaymentStrategy implements PaymentStrategy {
    @Override
    public void pay(Booking booking) {
        System.out.println("Paid "+booking.getAmount()+" via UPI for booking Id : "+booking.getId());
    }
}
