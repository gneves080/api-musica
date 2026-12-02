package com.gabriel.musicstream.service;

import com.gabriel.musicstream.domain.AppUser;
import com.gabriel.musicstream.domain.Plan;
import com.gabriel.musicstream.domain.Playlist;
import com.gabriel.musicstream.dto.Dtos.PlaylistRequest;
import com.gabriel.musicstream.exception.BusinessRuleException;
import com.gabriel.musicstream.repository.AppUserRepository;
import com.gabriel.musicstream.repository.PlaylistRepository;
import com.gabriel.musicstream.repository.TrackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceTest {

    @Mock PlaylistRepository playlists;
    @Mock AppUserRepository users;
    @Mock TrackRepository tracks;
    @InjectMocks PlaylistService service;

    @Test
    void freeUserCannotExceedPlaylistLimit() {
        when(users.findByEmail("ana@teste.com")).thenReturn(Optional.of(user(Plan.FREE)));
        when(playlists.countByOwnerId(1L)).thenReturn(3L);

        assertThatThrownBy(() -> service.create("ana@teste.com", new PlaylistRequest("Nova")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("FREE");
        verify(playlists, never()).save(any());
    }

    @Test
    void premiumUserHasNoPlaylistLimit() {
        when(users.findByEmail("ana@teste.com")).thenReturn(Optional.of(user(Plan.PREMIUM)));
        when(playlists.save(any(Playlist.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.create("ana@teste.com", new PlaylistRequest("Nova"));

        assertThat(response.name()).isEqualTo("Nova");
        verify(playlists, never()).countByOwnerId(any());
    }

    private AppUser user(Plan plan) {
        AppUser u = new AppUser();
        u.setId(1L);
        u.setEmail("ana@teste.com");
        u.setPlan(plan);
        return u;
    }
}
