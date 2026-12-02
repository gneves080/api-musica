package com.gabriel.musicstream.service;

import com.gabriel.musicstream.domain.AppUser;
import com.gabriel.musicstream.domain.PlayHistory;
import com.gabriel.musicstream.domain.Plan;
import com.gabriel.musicstream.domain.Track;
import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.dto.Mapper;
import com.gabriel.musicstream.exception.BusinessRuleException;
import com.gabriel.musicstream.exception.ResourceNotFoundException;
import com.gabriel.musicstream.repository.AppUserRepository;
import com.gabriel.musicstream.repository.PlayHistoryRepository;
import com.gabriel.musicstream.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PlaybackService {

    private final AppUserRepository users;
    private final TrackRepository tracks;
    private final PlayHistoryRepository history;

    /** Registra a reprodução. Faixas exclusivas exigem plano PREMIUM. */
    @Transactional
    public TrackResponse play(String email, Long trackId) {
        AppUser user = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        Track track = tracks.findById(trackId)
                .orElseThrow(() -> new ResourceNotFoundException("Faixa não encontrada"));
        if (track.isPremiumOnly() && user.getPlan() == Plan.FREE) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN, "Faixa exclusiva para assinantes PREMIUM");
        }
        PlayHistory entry = new PlayHistory();
        entry.setUser(user);
        entry.setTrack(track);
        entry.setPlayedAt(Instant.now());
        history.save(entry);
        return Mapper.toTrack(track);
    }

    @Transactional(readOnly = true)
    public PageResponse<PlayHistoryResponse> history(String email, int page, int size) {
        AppUser user = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        return PageResponse.of(history.findByUserIdOrderByPlayedAtDesc(user.getId(), pageable), Mapper::toHistory);
    }
}
