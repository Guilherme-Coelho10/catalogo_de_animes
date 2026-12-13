package br.com.catalogoanimes.service.impl;

import br.com.catalogoanimes.dto.FavoriteResponse;
import br.com.catalogoanimes.entity.Anime;
import br.com.catalogoanimes.entity.Favorite;
import br.com.catalogoanimes.exception.BusinessRuleException;
import br.com.catalogoanimes.exception.ResourceNotFoundException;
import br.com.catalogoanimes.repository.AnimeRepository;
import br.com.catalogoanimes.repository.FavoriteRepository;
import br.com.catalogoanimes.service.FavoriteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final AnimeRepository animeRepository;

    public FavoriteServiceImpl(FavoriteRepository favoriteRepository, AnimeRepository animeRepository) {
        this.favoriteRepository = favoriteRepository;
        this.animeRepository = animeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FavoriteResponse> findAll() {
        return favoriteRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(Long animeId) {
        return favoriteRepository.existsByAnimeId(animeId);
    }

    @Override
    public FavoriteResponse add(Long animeId) {
        Anime anime = findAnime(animeId);
        if (favoriteRepository.existsByAnimeId(animeId)) {
            throw new BusinessRuleException("Este anime já está nos favoritos");
        }

        Favorite favorite = new Favorite();
        favorite.setAnime(anime);
        anime.setFavorite(favorite);
        return toResponse(favoriteRepository.save(favorite));
    }

    @Override
    public void remove(Long animeId) {
        Favorite favorite = favoriteRepository.findByAnimeId(animeId)
            .orElseThrow(() -> new ResourceNotFoundException("Anime não está nos favoritos"));
        Anime anime = favorite.getAnime();
        anime.setFavorite(null);
        favoriteRepository.delete(favorite);
    }

    private Anime findAnime(Long animeId) {
        return animeRepository.findById(animeId)
            .orElseThrow(() -> new ResourceNotFoundException("Anime não encontrado"));
    }

    private FavoriteResponse toResponse(Favorite favorite) {
        return new FavoriteResponse(
            favorite.getId(),
            favorite.getAnime().getId(),
            favorite.getAnime().getTitle(),
            favorite.getCreatedAt()
        );
    }
}
