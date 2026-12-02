package com.gabriel.musicstream.repository;

import com.gabriel.musicstream.domain.Playlist;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    long countByOwnerId(Long ownerId);

    @EntityGraph(attributePaths = {"tracks", "tracks.album", "tracks.album.artist"})
    List<Playlist> findByOwnerId(Long ownerId);

    @EntityGraph(attributePaths = {"tracks", "tracks.album", "tracks.album.artist"})
    Optional<Playlist> findByIdAndOwnerId(Long id, Long ownerId);
}
