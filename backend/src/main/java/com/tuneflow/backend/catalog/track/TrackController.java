package com.tuneflow.backend.catalog.track;

import com.tuneflow.backend.media.MinioStorageService;
import io.minio.StatObjectResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tracks")
@RequiredArgsConstructor
public class TrackController {

    private static final long STREAM_CHUNK_SIZE = 1024L * 1024L;

    private final TrackService trackService;
    private final MinioStorageService minioStorageService;

    @GetMapping
    public ResponseEntity<List<TrackResponse>> getAllTracks() {
        return ResponseEntity.ok(trackService.getAllTracks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrackResponse> getTrackById(@PathVariable Long id) {
        return ResponseEntity.ok(trackService.getTrackById(id));
    }

    @PostMapping
    public ResponseEntity<TrackResponse> createTrack(@Valid @RequestBody CreateTrackRequest request) {
        TrackResponse response = trackService.createTrack(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping(value = "/{id}/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TrackResponse> uploadAudio(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(trackService.uploadAudio(id, file));
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamAudio(
            @PathVariable Long id,
            @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader
    ) {
        String audioKey = trackService.getAudioKey(id);
        StatObjectResponse metadata = minioStorageService.getFileMetadata(audioKey);
        long fileSize = metadata.size();
        MediaType mediaType = parseMediaType(metadata.contentType());

        if (rangeHeader == null || !rangeHeader.startsWith("bytes=")) {
            InputStream stream = minioStorageService.getFileStream(audioKey);
            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .contentLength(fileSize)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .body(new InputStreamResource(stream));
        }

        long[] range = parseByteRange(rangeHeader, fileSize);
        if (range == null) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + fileSize)
                    .build();
        }

        long start = range[0];
        long end = range[1];
        long contentLength = end - start + 1;
        InputStream rangeStream = minioStorageService.getFileRange(audioKey, start, contentLength);

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(mediaType)
                .contentLength(contentLength)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileSize)
                .body(new InputStreamResource(rangeStream));
    }

    private MediaType parseMediaType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.valueOf("audio/mpeg");
        }
        try {
            return MediaType.parseMediaType(contentType);
        } catch (IllegalArgumentException e) {
            return MediaType.valueOf("audio/mpeg");
        }
    }

    private long[] parseByteRange(String rangeHeader, long fileSize) {
        if (fileSize <= 0) {
            return null;
        }
        String rangeValue = rangeHeader.substring("bytes=".length()).split(",")[0].trim();
        String[] parts = rangeValue.split("-", 2);
        if (parts.length != 2) {
            return null;
        }

        try {
            long start;
            long end;
            if (parts[0].isEmpty()) {
                long suffixLength = Long.parseLong(parts[1]);
                if (suffixLength <= 0) {
                    return null;
                }
                start = Math.max(0, fileSize - suffixLength);
                end = fileSize - 1;
            } else {
                start = Long.parseLong(parts[0]);
                if (parts[1].isEmpty()) {
                    end = Math.min(start + STREAM_CHUNK_SIZE - 1, fileSize - 1);
                } else {
                    end = Math.min(Long.parseLong(parts[1]), fileSize - 1);
                }
            }

            if (start < 0 || start >= fileSize || start > end) {
                return null;
            }
            return new long[]{start, end};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
