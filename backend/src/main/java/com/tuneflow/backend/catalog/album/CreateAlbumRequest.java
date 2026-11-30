package com.tuneflow.backend.catalog.album;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateAlbumRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private Integer releaseYear;

    @NotNull(message = "Artist ID is required")
    private Long artistId;
}
