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
@RequestMapping("/api/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final CatalogService catalog;

    @GetMapping
    public List<AlbumResponse> list(@RequestParam(required = false) Long artistId) {
        return catalog.listAlbums(artistId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AlbumResponse create(@Valid @RequestBody AlbumRequest request) {
        return catalog.createAlbum(request);
    }
}
