package com.tuneflow.backend.catalog.genre;

import com.tuneflow.backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    // 1. Создать жанр
    public GenreResponse createGenre(CreateGenreRequest request) {
        Genre genre = new Genre();
        genre.setName(request.getName());
        genre.setDescription(request.getDescription());

        Genre savedGenre = genreRepository.save(genre);

        return mapToResponse(savedGenre);
    }

    // 2. Получить все жанры
    @Transactional(readOnly = true)
    public List<GenreResponse> getAllGenres() {
        List<Genre> genres = genreRepository.findAll();
        List<GenreResponse> responses = new ArrayList<>();

        for (Genre genre : genres) {
            responses.add(mapToResponse(genre));
        }

        return responses;
    }

    // 3. Получить жанр по ID
    @Transactional(readOnly = true)
    public GenreResponse getGenreById(Long id) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found with id: " + id));

        return mapToResponse(genre);
    }

    // Вспомогательный метод маппинга
    private GenreResponse mapToResponse(Genre genre) {
        GenreResponse response = new GenreResponse();
        response.setId(genre.getId());
        response.setName(genre.getName());
        response.setDescription(genre.getDescription());
        response.setCreatedAt(genre.getCreatedAt());
        return response;
    }
}
