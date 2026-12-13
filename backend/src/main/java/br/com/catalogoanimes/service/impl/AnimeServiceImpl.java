package br.com.catalogoanimes.service.impl;

import br.com.catalogoanimes.dto.AnimeRequest;
import br.com.catalogoanimes.dto.AnimeResponse;
import br.com.catalogoanimes.dto.GenreResponse;
import br.com.catalogoanimes.dto.AnimeFilter;
import br.com.catalogoanimes.entity.Anime;
import br.com.catalogoanimes.entity.Genre;
import br.com.catalogoanimes.exception.ResourceNotFoundException;
import br.com.catalogoanimes.exception.BusinessRuleException;
import br.com.catalogoanimes.repository.AnimeRepository;
import br.com.catalogoanimes.repository.GenreRepository;
import br.com.catalogoanimes.service.AnimeService;
import br.com.catalogoanimes.service.CoverStorageService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class AnimeServiceImpl implements AnimeService {

    private final AnimeRepository animeRepository;
    private final GenreRepository genreRepository;
    private final CoverStorageService coverStorageService;

    public AnimeServiceImpl(
        AnimeRepository animeRepository,
        GenreRepository genreRepository,
        CoverStorageService coverStorageService
    ) {
        this.animeRepository = animeRepository;
        this.genreRepository = genreRepository;
        this.coverStorageService = coverStorageService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnimeResponse> findAll() {
        return animeRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnimeResponse> search(AnimeFilter filter) {
        Specification<Anime> specification = (root, query, builder) -> {
            java.util.List<jakarta.persistence.criteria.Predicate> predicates = new java.util.ArrayList<>();

            if (filter.title() != null && !filter.title().isBlank()) {
                predicates.add(builder.like(
                    builder.lower(root.get("title")),
                    "%" + filter.title().trim().toLowerCase() + "%"
                ));
            }
            if (filter.genreId() != null) {
                Join<Object, Object> genres = root.join("genres", JoinType.INNER);
                predicates.add(builder.equal(genres.get("id"), filter.genreId()));
            }
            if (filter.releaseYear() != null) {
                predicates.add(builder.equal(root.get("releaseYear"), filter.releaseYear()));
            }
            if (filter.studio() != null && !filter.studio().isBlank()) {
                predicates.add(builder.like(
                    builder.lower(root.get("studio")),
                    "%" + filter.studio().trim().toLowerCase() + "%"
                ));
            }
            if (filter.episodes() != null) {
                predicates.add(builder.equal(root.get("episodes"), filter.episodes()));
            }
            if (filter.status() != null) {
                Join<Object, Object> tracking = root.join("tracking", JoinType.INNER);
                predicates.add(builder.equal(tracking.get("status"), filter.status()));
            }
            if (Boolean.TRUE.equals(filter.favorite())) {
                root.join("favorite", JoinType.INNER);
            } else if (Boolean.FALSE.equals(filter.favorite())) {
                Join<Object, Object> favorite = root.join("favorite", JoinType.LEFT);
                predicates.add(builder.isNull(favorite.get("id")));
            }

            if (query != null) {
                query.distinct(true);
            }
            return builder.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };

        return animeRepository.findAll(specification).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AnimeResponse findById(Long id) {
        return toResponse(findAnime(id));
    }

    @Override
    public AnimeResponse create(AnimeRequest request) {
        Anime anime = new Anime();
        applyRequest(anime, request);
        if (anime.getCoverUrl() == null || anime.getCoverUrl().isBlank()) {
            throw new BusinessRuleException("A imagem da capa é obrigatória");
        }
        return toResponse(animeRepository.save(anime));
    }

    @Override
    public AnimeResponse createWithCover(AnimeRequest request, MultipartFile cover) {
        String coverUrl = coverStorageService.store(cover);
        try {
            Anime anime = new Anime();
            applyRequest(anime, request);
            anime.setCoverUrl(coverUrl);
            return toResponse(animeRepository.save(anime));
        } catch (RuntimeException exception) {
            try {
                coverStorageService.delete(coverUrl);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    @Override
    public AnimeResponse update(Long id, AnimeRequest request) {
        Anime anime = findAnime(id);
        applyRequest(anime, request);
        return toResponse(animeRepository.save(anime));
    }

    @Override
    public AnimeResponse updateWithCover(Long id, AnimeRequest request, MultipartFile cover) {
        Anime anime = findAnime(id);
        String previousCover = anime.getCoverUrl();
        String newCover = coverStorageService.store(cover);
        try {
            applyRequest(anime, request);
            anime.setCoverUrl(newCover);
            AnimeResponse response = toResponse(animeRepository.save(anime));
            coverStorageService.delete(previousCover);
            return response;
        } catch (RuntimeException exception) {
            try {
                coverStorageService.delete(newCover);
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    @Override
    public void delete(Long id) {
        Anime anime = findAnime(id);
        String coverUrl = anime.getCoverUrl();
        animeRepository.delete(anime);
        animeRepository.flush();
        coverStorageService.delete(coverUrl);
    }

    private void applyRequest(Anime anime, AnimeRequest request) {
        Set<Genre> genres = new LinkedHashSet<>();
        for (Long genreId : request.genreIds()) {
            Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new ResourceNotFoundException("Gênero não encontrado: " + genreId));
            genres.add(genre);
        }

        anime.setTitle(request.title().trim());
        anime.setSynopsis(request.synopsis().trim());
        anime.setEpisodes(request.episodes());
        anime.setReleaseYear(request.releaseYear());
        anime.setStudio(request.studio().trim());
        if (request.coverUrl() != null && !request.coverUrl().isBlank()) {
            anime.setCoverUrl(request.coverUrl().trim());
        }
        anime.setGenres(genres);
    }

    private Anime findAnime(Long id) {
        return animeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Anime não encontrado"));
    }

    private AnimeResponse toResponse(Anime anime) {
        Set<GenreResponse> genres = anime.getGenres().stream()
            .map(genre -> new GenreResponse(genre.getId(), genre.getName()))
            .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        return new AnimeResponse(
            anime.getId(),
            anime.getTitle(),
            anime.getSynopsis(),
            genres,
            anime.getEpisodes(),
            anime.getReleaseYear(),
            anime.getStudio(),
            anime.getCoverUrl(),
            anime.getCreatedAt()
        );
    }
}
