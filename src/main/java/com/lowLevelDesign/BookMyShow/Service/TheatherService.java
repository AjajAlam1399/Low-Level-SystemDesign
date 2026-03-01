package com.lowLevelDesign.BookMyShow.Service;

import com.lowLevelDesign.BookMyShow.Models.Theater;
import com.lowLevelDesign.BookMyShow.Repository.TheaterRepository;

import java.util.List;

public class TheatherService {
    private final TheaterRepository theaterRepository= new TheaterRepository();

    public Theater createTheater(Theater theater){
        return theaterRepository.save(theater);
    }

    public Theater getTheater(String id){
        return theaterRepository.get(id);
    }

    public List<Theater> getAllTheater(){
        return theaterRepository.getAll();
    }
}
