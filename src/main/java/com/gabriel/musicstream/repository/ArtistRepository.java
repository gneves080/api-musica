package com.gabriel.musicstream.repository;

import com.gabriel.musicstream.domain.Artist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistRepository extends JpaRepository<Artist, Long> {
}
