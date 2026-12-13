package br.com.catalogoanimes.controller;

import br.com.catalogoanimes.dto.AnimeRequest;
import br.com.catalogoanimes.dto.AnimeResponse;
import br.com.catalogoanimes.dto.AnimeFilter;
import br.com.catalogoanimes.enums.TrackingStatus;
import br.com.catalogoanimes.service.AnimeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/animes")
public class AnimeController {

    private final AnimeService animeService;

    public AnimeController(AnimeService animeService) {
        this.animeService = animeService;
    }

    @GetMapping
    public List<AnimeResponse> findAll(
        @RequestParam(required = false) String title,
        @RequestParam(required = false) Long genreId,
        @RequestParam(required = false) Integer releaseYear,
        @RequestParam(required = false) String studio,
        @RequestParam(required = false) Integer episodes,
        @RequestParam(required = false) TrackingStatus status,
        @RequestParam(required = false) Boolean favorite
    ) {
        AnimeFilter filter = new AnimeFilter(
            title,
            genreId,
            releaseYear,
            studio,
            episodes,
            status,
            favorite
        );
        if (title == null && genreId == null && releaseYear == null
            && studio == null && episodes == null && status == null && favorite == null) {
            return animeService.findAll();
        }
        return animeService.search(filter);
    }

    @GetMapping("/{id}")
    public AnimeResponse findById(@PathVariable Long id) {
        return animeService.findById(id);
    }

    @PostMapping
    public ResponseEntity<AnimeResponse> create(@Valid @RequestBody AnimeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(animeService.create(request));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AnimeResponse> createWithCover(
        @Valid @RequestPart("anime") AnimeRequest request,
        @RequestPart("cover") MultipartFile cover
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(animeService.createWithCover(request, cover));
    }

    @PutMapping("/{id}")
    public AnimeResponse update(@PathVariable Long id, @Valid @RequestBody AnimeRequest request) {
        return animeService.update(id, request);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AnimeResponse updateWithCover(
        @PathVariable Long id,
        @Valid @RequestPart("anime") AnimeRequest request,
        @RequestPart("cover") MultipartFile cover
    ) {
        return animeService.updateWithCover(id, request, cover);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        animeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
