package br.com.catalogoanimes.controller;

import br.com.catalogoanimes.service.CoverStorageService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;

@RestController
@RequestMapping("/api/covers")
public class CoverController {

    private final CoverStorageService coverStorageService;

    public CoverController(CoverStorageService coverStorageService) {
        this.coverStorageService = coverStorageService;
    }

    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getCover(@PathVariable String filename) {
        Path image = coverStorageService.resolve(filename);
        MediaType mediaType = switch (image.getFileName().toString().substring(
            image.getFileName().toString().lastIndexOf('.') + 1
        )) {
            case "jpg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
        return ResponseEntity.ok()
            .contentType(mediaType)
            .body(new FileSystemResource(image));
    }
}
