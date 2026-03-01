package com.lowLevelDesign.BookMyShow.Models;

import com.lowLevelDesign.BookMyShow.EnumType.BookingStatus;
import com.lowLevelDesign.BookMyShow.EnumType.PaymentType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;
@AllArgsConstructor
@ToString
@Getter
@Setter
public class Booking {
    private final String id;
    private final String userId;
    private final String showId;
    private BookingStatus bookingStatus;
    private final PaymentType paymentType;
    private final double amount;
    private final List<String> seatList;
}
