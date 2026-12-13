package br.com.catalogoanimes.service.impl;

import br.com.catalogoanimes.dto.TrackingRequest;
import br.com.catalogoanimes.dto.TrackingResponse;
import br.com.catalogoanimes.entity.Anime;
import br.com.catalogoanimes.entity.TrackedAnime;
import br.com.catalogoanimes.enums.TrackingStatus;
import br.com.catalogoanimes.exception.BusinessRuleException;
import br.com.catalogoanimes.exception.ResourceNotFoundException;
import br.com.catalogoanimes.repository.AnimeRepository;
import br.com.catalogoanimes.repository.TrackedAnimeRepository;
import br.com.catalogoanimes.service.TrackingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TrackingServiceImpl implements TrackingService {

    private final TrackedAnimeRepository trackedAnimeRepository;
    private final AnimeRepository animeRepository;

    public TrackingServiceImpl(
        TrackedAnimeRepository trackedAnimeRepository,
        AnimeRepository animeRepository
    ) {
        this.trackedAnimeRepository = trackedAnimeRepository;
        this.animeRepository = animeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingResponse> findAll() {
        return trackedAnimeRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrackingResponse> findByStatus(TrackingStatus status) {
        return trackedAnimeRepository.findByStatus(status).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse findByAnimeId(Long animeId) {
        return toResponse(trackedAnimeRepository.findByAnimeId(animeId)
            .orElseThrow(() -> new ResourceNotFoundException("Anime não está em Meus Animes")));
    }

    @Override
    public TrackingResponse add(Long animeId, TrackingRequest request) {
        Anime anime = findAnime(animeId);
        if (trackedAnimeRepository.existsByAnimeId(animeId)) {
            throw new BusinessRuleException("Este anime já está em Meus Animes");
        }

        TrackedAnime trackedAnime = new TrackedAnime();
        trackedAnime.setAnime(anime);
        trackedAnime.setStatus(request.status());
        trackedAnime.setScore(request.score());
        anime.setTracking(trackedAnime);
        return toResponse(trackedAnimeRepository.save(trackedAnime));
    }

    @Override
    public TrackingResponse update(Long animeId, TrackingRequest request) {
        TrackedAnime trackedAnime = trackedAnimeRepository.findByAnimeId(animeId)
            .orElseThrow(() -> new ResourceNotFoundException("Anime não está em Meus Animes"));
        trackedAnime.setStatus(request.status());
        trackedAnime.setScore(request.score());
        return toResponse(trackedAnimeRepository.save(trackedAnime));
    }

    @Override
    public void remove(Long animeId) {
        TrackedAnime trackedAnime = trackedAnimeRepository.findByAnimeId(animeId)
            .orElseThrow(() -> new ResourceNotFoundException("Anime não está em Meus Animes"));
        trackedAnime.getAnime().setTracking(null);
        trackedAnimeRepository.delete(trackedAnime);
    }

    private Anime findAnime(Long animeId) {
        return animeRepository.findById(animeId)
            .orElseThrow(() -> new ResourceNotFoundException("Anime não encontrado"));
    }

    private TrackingResponse toResponse(TrackedAnime trackedAnime) {
        return new TrackingResponse(
            trackedAnime.getId(),
            trackedAnime.getAnime().getId(),
            trackedAnime.getAnime().getTitle(),
            trackedAnime.getStatus(),
            trackedAnime.getScore(),
            trackedAnime.getUpdatedAt()
        );
    }
}
