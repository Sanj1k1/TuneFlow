package com.tuneflow.backend.catalog.artist;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ArtistResponse {
    private Long id;
    private String nickname;
    private String name;
    private String surname;
    private String description;
    private Instant createdAt;
}
