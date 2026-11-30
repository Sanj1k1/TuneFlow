package com.tuneflow.backend.catalog.album;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AlbumResponse {

    private Long id;
    private String title;
    private String description;
    private Integer releaseYear;
    private Long artistId;
    private String artistName;
    private Instant createdAt;
}
