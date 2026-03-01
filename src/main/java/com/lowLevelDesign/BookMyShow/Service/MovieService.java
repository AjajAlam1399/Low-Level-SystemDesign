package com.lowLevelDesign.BookMyShow.Service;

import com.lowLevelDesign.BookMyShow.Models.Movie;
import com.lowLevelDesign.BookMyShow.Repository.MovieRepository;

public class MovieService {
    public  final MovieRepository movieRepository =  new MovieRepository();

    public Movie createMovie(Movie movie) {
       return movieRepository.save(movie);
    }

    public  Movie getMovie(String id) {
        return  movieRepository.get(id);
    }
}
