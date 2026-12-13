package br.com.catalogoanimes.repository;

import br.com.catalogoanimes.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByAnimeId(Long animeId);
    boolean existsByAnimeId(Long animeId);
    void deleteByAnimeId(Long animeId);
}
