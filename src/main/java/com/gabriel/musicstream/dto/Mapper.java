package com.gabriel.musicstream.dto;

import com.gabriel.musicstream.domain.*;
import com.gabriel.musicstream.dto.Dtos.*;

public final class Mapper {
    private Mapper() {}

    public static ProfileResponse toProfile(AppUser u) {
        return new ProfileResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.getPlan());
    }

    public static ArtistResponse toArtist(Artist a) {
        return new ArtistResponse(a.getId(), a.getName(), a.getGenre());
    }

    public static AlbumResponse toAlbum(Album a) {
        return new AlbumResponse(a.getId(), a.getTitle(), a.getReleaseYear(),
                a.getArtist().getId(), a.getArtist().getName());
    }

    public static TrackResponse toTrack(Track t) {
        return new TrackResponse(t.getId(), t.getTitle(), t.getDurationSeconds(), t.isPremiumOnly(),
                t.getAlbum().getTitle(), t.getAlbum().getArtist().getName());
    }

    public static PlaylistResponse toPlaylist(Playlist p) {
        return new PlaylistResponse(p.getId(), p.getName(),
                p.getTracks().stream().map(Mapper::toTrack).toList());
    }

    public static PlayHistoryResponse toHistory(PlayHistory h) {
        return new PlayHistoryResponse(h.getId(), toTrack(h.getTrack()), h.getPlayedAt());
    }
}
