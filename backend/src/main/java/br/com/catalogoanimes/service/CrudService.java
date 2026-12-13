package br.com.catalogoanimes.service;

import java.util.List;

public interface CrudService<TRequest, TResponse> {
    List<TResponse> findAll();
    TResponse findById(Long id);
    TResponse create(TRequest request);
    TResponse update(Long id, TRequest request);
    void delete(Long id);
}
