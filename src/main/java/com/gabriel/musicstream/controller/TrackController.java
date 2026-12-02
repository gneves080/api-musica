package com.gabriel.musicstream.controller;

import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.service.CatalogService;
import com.gabriel.musicstream.service.PlaybackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracks")
@RequiredArgsConstructor
public class TrackController {

    private final CatalogService catalog;
    private final PlaybackService playback;

    /** Busca por título da faixa, título do álbum ou nome do artista. */
    @GetMapping
    public PageResponse<TrackResponse> search(@RequestParam(required = false) String q,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size) {
        return catalog.searchTracks(q, page, size);
    }

    @GetMapping("/{id}")
    public TrackResponse get(@PathVariable Long id) {
        return catalog.getTrack(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TrackResponse create(@Valid @RequestBody TrackRequest request) {
        return catalog.createTrack(request);
    }

    @PostMapping("/{id}/play")
    public TrackResponse play(@PathVariable Long id, Authentication authentication) {
        return playback.play(authentication.getName(), id);
    }
}
