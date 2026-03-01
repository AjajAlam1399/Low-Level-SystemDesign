package com.lowLevelDesign.BookMyShow.Service;

import com.lowLevelDesign.BookMyShow.EnumType.BookingStatus;
import com.lowLevelDesign.BookMyShow.EnumType.PaymentType;
import com.lowLevelDesign.BookMyShow.Exception.BookingNotConfirmException;
import com.lowLevelDesign.BookMyShow.Exception.SeatNotAvilableException;
import com.lowLevelDesign.BookMyShow.Models.Booking;
import com.lowLevelDesign.BookMyShow.Models.Seat;
import com.lowLevelDesign.BookMyShow.Repository.BookingRepository;
import com.lowLevelDesign.BookMyShow.Strategy.LockingStrategy.InMemoryLockingStrategy;
import com.lowLevelDesign.BookMyShow.Strategy.LockingStrategy.LockingStrategy;
import com.lowLevelDesign.BookMyShow.Strategy.PaymentStrategy.PaymentStrategy;

import java.util.List;

public class BookingService {
    private final LockingStrategy lockingStrategy = new InMemoryLockingStrategy();
    private BookingRepository bookingRepository = new BookingRepository();
    private  static long TTL = 8000;

    public Booking createBooking(Booking booking) throws Exception{

        for(String seatId : booking.getSeatList()){
            String key = booking.getUserId()+seatId;
            if(!lockingStrategy.tryLock(key,booking.getUserId(),TTL)){
                throw new SeatNotAvilableException("Seat " + seatId + " is currently unAvialable" );
            }
        }
        booking.setBookingStatus(BookingStatus.CREATED);
        System.out.println("Booking Created Successfully:"+booking.getId());
        return bookingRepository.save(booking);
    }

    public void confirmBooking(Booking booking, PaymentStrategy paymentStrategy) throws Exception{
        if(booking.getBookingStatus()!=BookingStatus.CREATED){
            throw new BookingNotConfirmException("Booking of bookingId: "+booking.getId()+" is not confirmed ");
        }
        for (String seatId :  booking.getSeatList()) {
            String key = booking.getUserId()+seatId;
            if(!lockingStrategy.isLockExpired(key) || !lockingStrategy.isLockedBy(key,booking.getUserId())){
                throw new SeatNotAvilableException("Seat " + seatId + " is currently unAvialable" );
            }
        }
        paymentStrategy.pay(booking);
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        System.out.println("Booking Confirmed Successfully:"+booking.getId());
    }
}
