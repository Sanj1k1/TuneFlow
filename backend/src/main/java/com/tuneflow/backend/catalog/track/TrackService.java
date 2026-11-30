package com.tuneflow.backend.catalog.track;

import com.tuneflow.backend.catalog.album.Album;
import com.tuneflow.backend.catalog.album.AlbumRepository;
import com.tuneflow.backend.catalog.artist.Artist;
import com.tuneflow.backend.catalog.artist.ArtistRepository;
import com.tuneflow.backend.catalog.genre.Genre;
import com.tuneflow.backend.catalog.genre.GenreRepository;
import com.tuneflow.backend.common.exception.ResourceNotFoundException;
import com.tuneflow.backend.media.MinioStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TrackService {

    private static final Set<String> ALLOWED_AUDIO_EXTENSIONS = Set.of(".mp3", ".wav", ".ogg", ".flac", ".m4a");

    private final TrackRepository trackRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final GenreRepository genreRepository;
    private final MinioStorageService minioStorageService;

    @Transactional(readOnly = true)
    public List<TrackResponse> getAllTracks() {
        List<Track> tracks = trackRepository.findAll();
        List<TrackResponse> responses = new ArrayList<>();
        for (Track track : tracks) {
            responses.add(mapToResponse(track));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    public TrackResponse getTrackById(Long id) {
        Track track = findTrackOrThrow(id);
        return mapToResponse(track);
    }

    @Transactional
    public TrackResponse createTrack(CreateTrackRequest request) {
        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found with id: " + request.getArtistId()));

        Track track = new Track();
        track.setTitle(request.getTitle());
        track.setDuration(request.getDuration());
        track.setTrackNumber(request.getTrackNumber());
        track.setArtist(artist);

        if (request.getAlbumId() != null) {
            Album album = albumRepository.findById(request.getAlbumId())
                    .orElseThrow(() -> new ResourceNotFoundException("Album not found with id: " + request.getAlbumId()));
            track.setAlbum(album);
        }

        if (request.getGenreIds() != null && !request.getGenreIds().isEmpty()) {
            List<Genre> genres = genreRepository.findAllById(request.getGenreIds());
            track.setGenres(new HashSet<>(genres));
        }

        Track savedTrack = trackRepository.save(track);
        return mapToResponse(savedTrack);
    }

    @Transactional
    public TrackResponse uploadAudio(Long trackId, MultipartFile file) {
        validateAudioFile(file);
        Track track = findTrackOrThrow(trackId);

        String oldAudioKey = track.getAudioKey();
        String newAudioKey = minioStorageService.uploadFile(file, "tracks");

        track.setAudioKey(newAudioKey);
        Track savedTrack = trackRepository.save(track);

        if (oldAudioKey != null && !oldAudioKey.isBlank()) {
            minioStorageService.deleteFile(oldAudioKey);
        }

        return mapToResponse(savedTrack);
    }

    @Transactional(readOnly = true)
    public String getAudioKey(Long trackId) {
        Track track = findTrackOrThrow(trackId);
        if (track.getAudioKey() == null || track.getAudioKey().isBlank()) {
            throw new ResourceNotFoundException("Audio file not uploaded for track id: " + trackId);
        }
        return track.getAudioKey();
    }

    private Track findTrackOrThrow(Long id) {
        return trackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Track not found with id: " + id));
    }

    private void validateAudioFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Audio file must not be empty");
        }
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        boolean isAudioContentType = contentType != null && contentType.startsWith("audio/");
        boolean hasAudioExtension = ALLOWED_AUDIO_EXTENSIONS.stream().anyMatch(filename::endsWith);
        if (!isAudioContentType && !hasAudioExtension) {
            throw new IllegalArgumentException("Invalid file format. Allowed: mp3, wav, ogg, flac, m4a");
        }
    }

    private TrackResponse mapToResponse(Track track) {
        TrackResponse response = new TrackResponse();
        response.setId(track.getId());
        response.setTitle(track.getTitle());
        response.setDuration(track.getDuration());
        response.setTrackNumber(track.getTrackNumber());

        Artist artist = track.getArtist();
        response.setArtistId(artist.getId());
        response.setArtistName(artist.getNickname() != null ? artist.getNickname() : artist.getName());

        if (track.getAlbum() != null) {
            response.setAlbumId(track.getAlbum().getId());
            response.setAlbumTitle(track.getAlbum().getTitle());
        }

        if (track.getGenres() != null && !track.getGenres().isEmpty()) {
            Set<String> genreNames = new HashSet<>();
            for (Genre genre : track.getGenres()) {
                genreNames.add(genre.getName());
            }
            response.setGenres(genreNames);
        }

        response.setAudioKey(track.getAudioKey());
        response.setCreatedAt(track.getCreatedAt());
        return response;
    }
}
