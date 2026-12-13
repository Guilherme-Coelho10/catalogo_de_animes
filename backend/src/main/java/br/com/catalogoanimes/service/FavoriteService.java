package br.com.catalogoanimes.service;

import br.com.catalogoanimes.dto.FavoriteResponse;

import java.util.List;

public interface FavoriteService {
    List<FavoriteResponse> findAll();
    boolean isFavorite(Long animeId);
    FavoriteResponse add(Long animeId);
    void remove(Long animeId);
}
