package com.gabriel.musicstream.config;

import com.gabriel.musicstream.domain.*;
import com.gabriel.musicstream.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria um administrador e um catálogo de exemplo na primeira execução. */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository users;
    private final ArtistRepository artists;
    private final AlbumRepository albums;
    private final TrackRepository tracks;
    private final PasswordEncoder encoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (!users.existsByEmail(adminEmail)) {
            AppUser admin = new AppUser();
            admin.setName("Administrador");
            admin.setEmail(adminEmail);
            admin.setPassword(encoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setPlan(Plan.PREMIUM);
            users.save(admin);
        }
        if (artists.count() == 0) {
            Artist artist = new Artist();
            artist.setName("Banda Exemplo");
            artist.setGenre("Rock");
            artists.save(artist);

            Album album = new Album();
            album.setTitle("Primeiro Álbum");
            album.setReleaseYear(2024);
            album.setArtist(artist);
            albums.save(album);

            tracks.save(track("Faixa de Abertura", 215, false, album));
            tracks.save(track("Faixa Exclusiva", 240, true, album));
        }
    }

    private Track track(String title, int seconds, boolean premiumOnly, Album album) {
        Track t = new Track();
        t.setTitle(title);
        t.setDurationSeconds(seconds);
        t.setPremiumOnly(premiumOnly);
        t.setAlbum(album);
        return t;
    }
}
