package com.lowLevelDesign.BookMyShow.Models;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public class Show {
    private final String id;
    private final Map<String, List<Theater>> movieShows = new HashMap<>();

    public Show(String id) {
        this.id = id;
    }

    public void addMovieShow(Movie movie,Theater theater) {
        movieShows.compute(movie.getId(),(id,theaterList)->{
            if(theaterList==null){
                theaterList = new ArrayList<>();
            }
            theaterList.add(theater);
            return theaterList;
        });
    }
    public List<Theater> getMovieShow(String id) {
        return movieShows.get(id);
    }
}
