package com.tuneflow.backend.catalog.artist;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="artists")
public class Artist {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="nickname",length = 50)
    private String nickname;

    @Column(name = "name",length = 50,nullable = false)
    private String name;

    @Column(name = "surname",length = 50,nullable = false)
    private String surname;

    @Column(name="description",columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at",nullable = false,updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate(){
        this.createdAt = Instant.now();
    }
}
