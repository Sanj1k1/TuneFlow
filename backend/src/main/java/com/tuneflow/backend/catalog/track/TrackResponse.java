package com.tuneflow.backend.catalog.track;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrackResponse {

    private Long id;
    private String title;
    private Integer duration;
    private Integer trackNumber;

    private Long artistId;
    private String artistName;

    private Long albumId;
    private String albumTitle;

    private Set<String> genres;
    private String audioKey;
    private Instant createdAt;
}