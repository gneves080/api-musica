package com.gabriel.musicstream.controller;

import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final CatalogService catalog;

    @GetMapping
    public List<ArtistResponse> list() {
        return catalog.listArtists();
    }

    @GetMapping("/{id}")
    public ArtistResponse get(@PathVariable Long id) {
        return catalog.getArtist(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ArtistResponse create(@Valid @RequestBody ArtistRequest request) {
        return catalog.createArtist(request);
    }
}
