package com.tuneflow.backend.catalog.artist;

import com.tuneflow.backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;

    // 1. Создание артиста
    public ArtistResponse createArtist(CreateArtistRequest request) {
        Artist artist = new Artist();
        artist.setNickname(request.getNickName());
        artist.setName(request.getName());
        artist.setSurname(request.getSurname());
        artist.setDescription(request.getDescription());

        Artist savedArtist = artistRepository.save(artist);

        return mapToResponse(savedArtist);
    }

    // 2. Получить всех артистов
    @Transactional(readOnly = true)
    public List<ArtistResponse> getAllArtists() {
        List<Artist> artists = artistRepository.findAll();
        List<ArtistResponse> responses = new ArrayList<>();

        for (Artist artist : artists) {
            responses.add(mapToResponse(artist));
        }

        return responses;
    }

    // 3. Получить артиста по ID
    @Transactional(readOnly = true)
    public ArtistResponse getArtistById(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found with id: " + id));

        return mapToResponse(artist);
    }

    // Вспомогательный метод маппинга Entity -> DTO
    private ArtistResponse mapToResponse(Artist artist) {
        ArtistResponse response = new ArtistResponse();
        response.setId(artist.getId());
        response.setNickname(artist.getNickname());
        response.setName(artist.getName());
        response.setSurname(artist.getSurname());
        response.setDescription(artist.getDescription());
        response.setCreatedAt(artist.getCreatedAt());
        return response;
    }
}
