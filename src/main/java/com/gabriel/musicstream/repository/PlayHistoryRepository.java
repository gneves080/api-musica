package com.gabriel.musicstream.repository;

import com.gabriel.musicstream.domain.PlayHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayHistoryRepository extends JpaRepository<PlayHistory, Long> {

    @EntityGraph(attributePaths = {"track", "track.album", "track.album.artist"})
    Page<PlayHistory> findByUserIdOrderByPlayedAtDesc(Long userId, Pageable pageable);
}
