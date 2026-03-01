package com.lowLevelDesign.BookMyShow;

import com.lowLevelDesign.BookMyShow.Models.*;

public class Main {
    public static void main(String[] args) {
        Seat seat1 = new RegularSeat("RegularSeat1",150);
        Seat seat2 = new RegularSeat("RegularSeat2",150);
        Seat seat3 = new RegularSeat("RegularSeat3",150);

        Seat seat4 = new ReclinerSeat("RecLinearSeat1",500);
        Seat seat5 = new ReclinerSeat("RecLinearSeat2",500);
        Seat seat6 = new ReclinerSeat("RecLinearSeat3",500);

        Screen screen1 = new Screen("Screen1");
        screen1.addSeat(seat1);
        screen1.addSeat(seat2);
        screen1.addSeat(seat3);
        screen1.addSeat(seat4);
        screen1.addSeat(seat5);
        screen1.addSeat(seat6);

        Theater theater = new Theater("Theater1","ABC");
        theater.addScreen(screen1);

        Movie movie1 = new Movie("movie1","abc",120);
        Movie movie2 = new Movie("movie2","abcd",150);
        Movie movie3 = new Movie("movie3","abce",130);

    }
}
