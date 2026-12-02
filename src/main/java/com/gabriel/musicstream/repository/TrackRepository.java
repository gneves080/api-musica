package com.gabriel.musicstream.repository;

import com.gabriel.musicstream.domain.Track;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrackRepository extends JpaRepository<Track, Long> {

    @EntityGraph(attributePaths = {"album", "album.artist"})
    @Query("""
            select t from Track t
            where lower(t.title) like lower(concat('%', :q, '%'))
               or lower(t.album.title) like lower(concat('%', :q, '%'))
               or lower(t.album.artist.name) like lower(concat('%', :q, '%'))
            """)
    Page<Track> search(@Param("q") String q, Pageable pageable);
}
