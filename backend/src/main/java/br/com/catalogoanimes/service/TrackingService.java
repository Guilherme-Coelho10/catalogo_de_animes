package br.com.catalogoanimes.service;

import br.com.catalogoanimes.dto.TrackingRequest;
import br.com.catalogoanimes.dto.TrackingResponse;
import br.com.catalogoanimes.enums.TrackingStatus;

import java.util.List;

public interface TrackingService {
    List<TrackingResponse> findAll();
    List<TrackingResponse> findByStatus(TrackingStatus status);
    TrackingResponse findByAnimeId(Long animeId);
    TrackingResponse add(Long animeId, TrackingRequest request);
    TrackingResponse update(Long animeId, TrackingRequest request);
    void remove(Long animeId);
}
