package com.gabriel.musicstream.service;

import com.gabriel.musicstream.domain.AppUser;
import com.gabriel.musicstream.domain.Plan;
import com.gabriel.musicstream.domain.Playlist;
import com.gabriel.musicstream.domain.Track;
import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.dto.Mapper;
import com.gabriel.musicstream.exception.BusinessRuleException;
import com.gabriel.musicstream.exception.ResourceNotFoundException;
import com.gabriel.musicstream.repository.AppUserRepository;
import com.gabriel.musicstream.repository.PlaylistRepository;
import com.gabriel.musicstream.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    static final int FREE_PLAYLIST_LIMIT = 3;

    private final PlaylistRepository playlists;
    private final AppUserRepository users;
    private final TrackRepository tracks;

    @Transactional
    public PlaylistResponse create(String email, PlaylistRequest request) {
        AppUser user = findUser(email);
        if (user.getPlan() == Plan.FREE && playlists.countByOwnerId(user.getId()) >= FREE_PLAYLIST_LIMIT) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN,
                    "O plano FREE permite até " + FREE_PLAYLIST_LIMIT + " playlists. Faça upgrade para PREMIUM.");
        }
        Playlist playlist = new Playlist();
        playlist.setName(request.name());
        playlist.setOwner(user);
        return Mapper.toPlaylist(playlists.save(playlist));
    }

    @Transactional(readOnly = true)
    public List<PlaylistResponse> list(String email) {
        AppUser user = findUser(email);
        return playlists.findByOwnerId(user.getId()).stream().map(Mapper::toPlaylist).toList();
    }

    @Transactional
    public PlaylistResponse addTrack(String email, Long playlistId, Long trackId) {
        Playlist playlist = findOwned(email, playlistId);
        Track track = tracks.findById(trackId)
                .orElseThrow(() -> new ResourceNotFoundException("Faixa não encontrada"));
        playlist.getTracks().add(track);
        return Mapper.toPlaylist(playlist);
    }

    @Transactional
    public PlaylistResponse removeTrack(String email, Long playlistId, Long trackId) {
        Playlist playlist = findOwned(email, playlistId);
        playlist.getTracks().removeIf(t -> t.getId().equals(trackId));
        return Mapper.toPlaylist(playlist);
    }

    @Transactional
    public void delete(String email, Long playlistId) {
        playlists.delete(findOwned(email, playlistId));
    }

    private Playlist findOwned(String email, Long playlistId) {
        AppUser user = findUser(email);
        return playlists.findByIdAndOwnerId(playlistId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Playlist não encontrada"));
    }

    private AppUser findUser(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }
}
