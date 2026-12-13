package br.com.catalogoanimes.service;

import br.com.catalogoanimes.dto.AnimeRequest;
import br.com.catalogoanimes.dto.AnimeResponse;
import br.com.catalogoanimes.dto.AnimeFilter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AnimeService extends CrudService<AnimeRequest, AnimeResponse> {
    List<AnimeResponse> search(AnimeFilter filter);
    AnimeResponse createWithCover(AnimeRequest request, MultipartFile cover);
    AnimeResponse updateWithCover(Long id, AnimeRequest request, MultipartFile cover);
}
