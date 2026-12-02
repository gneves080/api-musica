package com.gabriel.musicstream.service;

import com.gabriel.musicstream.domain.*;
import com.gabriel.musicstream.dto.Dtos.TrackResponse;
import com.gabriel.musicstream.exception.BusinessRuleException;
import com.gabriel.musicstream.repository.AppUserRepository;
import com.gabriel.musicstream.repository.PlayHistoryRepository;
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
class PlaybackServiceTest {

    @Mock AppUserRepository users;
    @Mock TrackRepository tracks;
    @Mock PlayHistoryRepository history;
    @InjectMocks PlaybackService service;

    @Test
    void freeUserCannotPlayPremiumTrack() {
        when(users.findByEmail("ana@teste.com")).thenReturn(Optional.of(user(Plan.FREE)));
        when(tracks.findById(10L)).thenReturn(Optional.of(track(true)));

        assertThatThrownBy(() -> service.play("ana@teste.com", 10L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("PREMIUM");
        verify(history, never()).save(any());
    }

    @Test
    void premiumUserPlaysPremiumTrackAndHistoryIsSaved() {
        when(users.findByEmail("ana@teste.com")).thenReturn(Optional.of(user(Plan.PREMIUM)));
        when(tracks.findById(10L)).thenReturn(Optional.of(track(true)));

        TrackResponse response = service.play("ana@teste.com", 10L);

        assertThat(response.title()).isEqualTo("Faixa");
        verify(history).save(any(PlayHistory.class));
    }

    @Test
    void freeUserPlaysRegularTrack() {
        when(users.findByEmail("ana@teste.com")).thenReturn(Optional.of(user(Plan.FREE)));
        when(tracks.findById(10L)).thenReturn(Optional.of(track(false)));

        service.play("ana@teste.com", 10L);

        verify(history).save(any(PlayHistory.class));
    }

    private AppUser user(Plan plan) {
        AppUser u = new AppUser();
        u.setId(1L);
        u.setEmail("ana@teste.com");
        u.setPlan(plan);
        return u;
    }

    private Track track(boolean premiumOnly) {
        Artist artist = new Artist();
        artist.setName("Banda");
        Album album = new Album();
        album.setTitle("Álbum");
        album.setArtist(artist);
        Track t = new Track();
        t.setId(10L);
        t.setTitle("Faixa");
        t.setDurationSeconds(200);
        t.setPremiumOnly(premiumOnly);
        t.setAlbum(album);
        return t;
    }
}
