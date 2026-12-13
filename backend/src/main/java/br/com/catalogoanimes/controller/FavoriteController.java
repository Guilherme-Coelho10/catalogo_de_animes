package br.com.catalogoanimes.controller;

import br.com.catalogoanimes.dto.FavoriteResponse;
import br.com.catalogoanimes.service.FavoriteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping("/favorites")
    public List<FavoriteResponse> findAll() {
        return favoriteService.findAll();
    }

    @GetMapping("/animes/{animeId}/favorite")
    public ResponseEntity<java.util.Map<String, Boolean>> isFavorite(@PathVariable Long animeId) {
        return ResponseEntity.ok(java.util.Map.of("favorite", favoriteService.isFavorite(animeId)));
    }

    @PostMapping("/animes/{animeId}/favorite")
    public ResponseEntity<FavoriteResponse> add(@PathVariable Long animeId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(favoriteService.add(animeId));
    }

    @DeleteMapping("/animes/{animeId}/favorite")
    public ResponseEntity<Void> remove(@PathVariable Long animeId) {
        favoriteService.remove(animeId);
        return ResponseEntity.noContent().build();
    }
}
