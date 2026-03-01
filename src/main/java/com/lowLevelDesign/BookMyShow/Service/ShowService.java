package com.lowLevelDesign.BookMyShow.Service;

import com.lowLevelDesign.BookMyShow.Models.Show;
import com.lowLevelDesign.BookMyShow.Repository.ShowRepository;

import java.util.List;

public class ShowService {
    private final ShowRepository showRepository= new ShowRepository();

    public Show createShow(Show show) {
        return showRepository.save(show);
    }

    public Show getShow(String id) {
        return showRepository.get(id);
    }
    public List<Show> getAllShow (){
        return showRepository.getAll();
    }
}
