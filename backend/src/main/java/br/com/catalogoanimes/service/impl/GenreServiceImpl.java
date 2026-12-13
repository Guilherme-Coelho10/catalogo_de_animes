package br.com.catalogoanimes.service.impl;

import br.com.catalogoanimes.dto.GenreRequest;
import br.com.catalogoanimes.dto.GenreResponse;
import br.com.catalogoanimes.entity.Genre;
import br.com.catalogoanimes.exception.BusinessRuleException;
import br.com.catalogoanimes.exception.ResourceNotFoundException;
import br.com.catalogoanimes.repository.GenreRepository;
import br.com.catalogoanimes.service.GenreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;

    public GenreServiceImpl(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GenreResponse> findAll() {
        return genreRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public GenreResponse findById(Long id) {
        return toResponse(findGenre(id));
    }

    @Override
    public GenreResponse create(GenreRequest request) {
        validateUniqueName(request.name(), null);
        Genre genre = new Genre();
        genre.setName(request.name().trim());
        return toResponse(genreRepository.save(genre));
    }

    @Override
    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = findGenre(id);
        validateUniqueName(request.name(), id);
        genre.setName(request.name().trim());
        return toResponse(genreRepository.save(genre));
    }

    @Override
    public void delete(Long id) {
        Genre genre = findGenre(id);
        if (!genre.getAnimes().isEmpty()) {
            throw new BusinessRuleException("Não é possível excluir um gênero associado a animes");
        }
        genreRepository.delete(genre);
    }

    private void validateUniqueName(String name, Long currentId) {
        genreRepository.findByNameIgnoreCase(name.trim()).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new BusinessRuleException("Já existe um gênero com este nome");
            }
        });
    }

    private Genre findGenre(Long id) {
        return genreRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Gênero não encontrado"));
    }

    private GenreResponse toResponse(Genre genre) {
        return new GenreResponse(genre.getId(), genre.getName());
    }
}
