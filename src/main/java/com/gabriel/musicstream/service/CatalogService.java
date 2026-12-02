package com.gabriel.musicstream.service;

import com.gabriel.musicstream.domain.Album;
import com.gabriel.musicstream.domain.Artist;
import com.gabriel.musicstream.domain.Track;
import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.dto.Mapper;
import com.gabriel.musicstream.exception.ResourceNotFoundException;
import com.gabriel.musicstream.repository.AlbumRepository;
import com.gabriel.musicstream.repository.ArtistRepository;
import com.gabriel.musicstream.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final ArtistRepository artists;
    private final AlbumRepository albums;
    private final TrackRepository tracks;

    @Transactional
    public ArtistResponse createArtist(ArtistRequest request) {
        Artist artist = new Artist();
        artist.setName(request.name());
        artist.setGenre(request.genre());
        return Mapper.toArtist(artists.save(artist));
    }

    @Transactional(readOnly = true)
    public List<ArtistResponse> listArtists() {
        return artists.findAll().stream().map(Mapper::toArtist).toList();
    }

    @Transactional(readOnly = true)
    public ArtistResponse getArtist(Long id) {
        return Mapper.toArtist(findArtist(id));
    }

    @Transactional
    public AlbumResponse createAlbum(AlbumRequest request) {
        Album album = new Album();
        album.setTitle(request.title());
        album.setReleaseYear(request.releaseYear());
        album.setArtist(findArtist(request.artistId()));
        return Mapper.toAlbum(albums.save(album));
    }

    @Transactional(readOnly = true)
    public List<AlbumResponse> listAlbums(Long artistId) {
        List<Album> result = artistId == null ? albums.findAll() : albums.findByArtistId(artistId);
        return result.stream().map(Mapper::toAlbum).toList();
    }

    @Transactional
    public TrackResponse createTrack(TrackRequest request) {
        Album album = albums.findById(request.albumId())
                .orElseThrow(() -> new ResourceNotFoundException("Álbum não encontrado"));
        Track track = new Track();
        track.setTitle(request.title());
        track.setDurationSeconds(request.durationSeconds());
        track.setPremiumOnly(request.premiumOnly());
        track.setAlbum(album);
        return Mapper.toTrack(tracks.save(track));
    }

    @Transactional(readOnly = true)
    public PageResponse<TrackResponse> searchTracks(String query, int page, int size) {
        String q = query == null ? "" : query.trim();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("title"));
        return PageResponse.of(tracks.search(q, pageable), Mapper::toTrack);
    }

    @Transactional(readOnly = true)
    public TrackResponse getTrack(Long id) {
        Track track = tracks.findById(id).orElseThrow(() -> new ResourceNotFoundException("Faixa não encontrada"));
        return Mapper.toTrack(track);
    }

    private Artist findArtist(Long id) {
        return artists.findById(id).orElseThrow(() -> new ResourceNotFoundException("Artista não encontrado"));
    }
}
