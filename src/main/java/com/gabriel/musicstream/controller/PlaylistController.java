package com.gabriel.musicstream.controller;

import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlists;

    @GetMapping
    public List<PlaylistResponse> list(Authentication auth) {
        return playlists.list(auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaylistResponse create(@Valid @RequestBody PlaylistRequest request, Authentication auth) {
        return playlists.create(auth.getName(), request);
    }

    @PostMapping("/{playlistId}/tracks/{trackId}")
    public PlaylistResponse addTrack(@PathVariable Long playlistId, @PathVariable Long trackId, Authentication auth) {
        return playlists.addTrack(auth.getName(), playlistId, trackId);
    }

    @DeleteMapping("/{playlistId}/tracks/{trackId}")
    public PlaylistResponse removeTrack(@PathVariable Long playlistId, @PathVariable Long trackId, Authentication auth) {
        return playlists.removeTrack(auth.getName(), playlistId, trackId);
    }

    @DeleteMapping("/{playlistId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long playlistId, Authentication auth) {
        playlists.delete(auth.getName(), playlistId);
    }
}
