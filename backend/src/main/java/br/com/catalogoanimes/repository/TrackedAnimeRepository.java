package br.com.catalogoanimes.repository;

import br.com.catalogoanimes.entity.TrackedAnime;
import br.com.catalogoanimes.enums.TrackingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrackedAnimeRepository extends JpaRepository<TrackedAnime, Long> {
    Optional<TrackedAnime> findByAnimeId(Long animeId);
    boolean existsByAnimeId(Long animeId);
    List<TrackedAnime> findByStatus(TrackingStatus status);
}
