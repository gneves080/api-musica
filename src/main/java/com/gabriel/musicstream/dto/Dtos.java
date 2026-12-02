package com.gabriel.musicstream.dto;

import com.gabriel.musicstream.domain.Plan;
import com.gabriel.musicstream.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;
import java.util.function.Function;

public final class Dtos {
    private Dtos() {}

    public record RegisterRequest(
            @NotBlank String name,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, message = "deve ter pelo menos 8 caracteres") String password) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    public record TokenResponse(String token, String tokenType, long expiresInMs) {}

    public record ProfileResponse(Long id, String name, String email, Role role, Plan plan) {}

    public record PlanRequest(@NotNull Plan plan) {}

    public record ArtistRequest(@NotBlank String name, String genre) {}

    public record ArtistResponse(Long id, String name, String genre) {}

    public record AlbumRequest(
            @NotBlank String title,
            @NotNull @Min(1900) Integer releaseYear,
            @NotNull Long artistId) {}

    public record AlbumResponse(Long id, String title, Integer releaseYear, Long artistId, String artistName) {}

    public record TrackRequest(
            @NotBlank String title,
            @NotNull @Positive Integer durationSeconds,
            boolean premiumOnly,
            @NotNull Long albumId) {}

    public record TrackResponse(Long id, String title, Integer durationSeconds, boolean premiumOnly,
                                String album, String artist) {}

    public record PlaylistRequest(@NotBlank String name) {}

    public record PlaylistResponse(Long id, String name, List<TrackResponse> tracks) {}

    public record PlayHistoryResponse(Long id, TrackResponse track, Instant playedAt) {}

    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
        public static <S, T> PageResponse<T> of(Page<S> page, Function<S, T> mapper) {
            return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                    page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
        }
    }
}
