package com.gabriel.musicstream.repository;

import com.gabriel.musicstream.domain.Album;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, Long> {
    @EntityGraph(attributePaths = "artist")
    List<Album> findByArtistId(Long artistId);

    @Override
    @EntityGraph(attributePaths = "artist")
    List<Album> findAll();
}
