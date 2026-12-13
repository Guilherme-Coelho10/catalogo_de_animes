package br.com.catalogoanimes.controller;

import br.com.catalogoanimes.dto.TrackingRequest;
import br.com.catalogoanimes.dto.TrackingResponse;
import br.com.catalogoanimes.enums.TrackingStatus;
import br.com.catalogoanimes.service.TrackingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    private final TrackingService trackingService;

    public TrackingController(TrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping
    public List<TrackingResponse> findAll(@RequestParam(required = false) TrackingStatus status) {
        if (status == null) {
            return trackingService.findAll();
        }
        return trackingService.findByStatus(status);
    }

    @GetMapping("/anime/{animeId}")
    public TrackingResponse findByAnimeId(@PathVariable Long animeId) {
        return trackingService.findByAnimeId(animeId);
    }

    @PostMapping("/anime/{animeId}")
    public ResponseEntity<TrackingResponse> add(
        @PathVariable Long animeId,
        @Valid @RequestBody TrackingRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(trackingService.add(animeId, request));
    }

    @PutMapping("/anime/{animeId}")
    public TrackingResponse update(
        @PathVariable Long animeId,
        @Valid @RequestBody TrackingRequest request
    ) {
        return trackingService.update(animeId, request);
    }

    @DeleteMapping("/anime/{animeId}")
    public ResponseEntity<Void> remove(@PathVariable Long animeId) {
        trackingService.remove(animeId);
        return ResponseEntity.noContent().build();
    }
}
