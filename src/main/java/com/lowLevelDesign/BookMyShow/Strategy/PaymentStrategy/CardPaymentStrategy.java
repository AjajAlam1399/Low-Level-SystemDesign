package com.lowLevelDesign.BookMyShow.Strategy.PaymentStrategy;

import com.lowLevelDesign.BookMyShow.Models.Booking;

public class CardPaymentStrategy implements PaymentStrategy {
    @Override
    public void pay(Booking booking) {
        System.out.println("Paid "+booking.getAmount()+" via Card for booking Id : "+booking.getId());
    }
}
