package com.gabriel.musicstream.controller;

import com.gabriel.musicstream.dto.Dtos.*;
import com.gabriel.musicstream.service.AuthService;
import com.gabriel.musicstream.service.PlaybackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final AuthService auth;
    private final PlaybackService playback;

    @GetMapping
    public ProfileResponse me(Authentication authentication) {
        return auth.profile(authentication.getName());
    }

    /** Troca de plano simulada (não há cobrança real neste projeto). */
    @PatchMapping("/plan")
    public ProfileResponse changePlan(@Valid @RequestBody PlanRequest request, Authentication authentication) {
        return auth.changePlan(authentication.getName(), request.plan());
    }

    @GetMapping("/history")
    public PageResponse<PlayHistoryResponse> history(Authentication authentication,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return playback.history(authentication.getName(), page, size);
    }
}
