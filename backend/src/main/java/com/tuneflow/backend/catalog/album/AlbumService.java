package com.tuneflow.backend.catalog.album;

import com.tuneflow.backend.catalog.artist.Artist;
import com.tuneflow.backend.catalog.artist.ArtistRepository;
import com.tuneflow.backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    // 1. Создание альбома
    public AlbumResponse createAlbum(CreateAlbumRequest request) {
        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found with id: " + request.getArtistId()));

        Album album = new Album();
        album.setTitle(request.getTitle());
        album.setDescription(request.getDescription());
        album.setReleaseYear(request.getReleaseYear());
        album.setArtist(artist);

        Album savedAlbum = albumRepository.save(album);

        return mapToResponse(savedAlbum);
    }

    // 2. Получить все альбомы
    @Transactional(readOnly = true)
    public List<AlbumResponse> getAllAlbums() {
        List<Album> albums = albumRepository.findAll();
        List<AlbumResponse> responses = new ArrayList<>();

        for (Album album : albums) {
            responses.add(mapToResponse(album));
        }

        return responses;
    }

    // 3. Получить альбом по ID
    @Transactional(readOnly = true)
    public AlbumResponse getAlbumById(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found with id: " + id));

        return mapToResponse(album);
    }

    // Вспомогательный метод маппинга
    private AlbumResponse mapToResponse(Album album) {
        AlbumResponse response = new AlbumResponse();
        response.setId(album.getId());
        response.setTitle(album.getTitle());
        response.setDescription(album.getDescription());
        response.setReleaseYear(album.getReleaseYear());

        if (album.getArtist() != null) {
            response.setArtistId(album.getArtist().getId());
            String artistName = album.getArtist().getNickname() != null
                    ? album.getArtist().getNickname()
                    : album.getArtist().getName();
            response.setArtistName(artistName);
        }

        response.setCreatedAt(album.getCreatedAt());
        return response;
    }
}
