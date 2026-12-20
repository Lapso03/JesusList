package com.lapso.gdtracker.web;

import com.lapso.gdtracker.model.GameList;
import com.lapso.gdtracker.model.Level;
import com.lapso.gdtracker.repository.GameListRepository;
import com.lapso.gdtracker.repository.LevelRepository;
import com.lapso.gdtracker.service.sync.GdBrowserClient;
import com.lapso.gdtracker.service.sync.GdLevelInfo;
import com.lapso.gdtracker.service.sync.GddlClient;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Autocompletado del formulario "Añadir nivel": busca un nivel por su ID de GD en GDBrowser (y GDDL). */
@RestController
@RequestMapping("/admin/api/gd")
public class GdLookupController {

    private final GdBrowserClient gdBrowserClient;
    private final GddlClient gddlClient;
    private final GameListRepository gameListRepository;
    private final LevelRepository levelRepository;

    public GdLookupController(GdBrowserClient gdBrowserClient, GddlClient gddlClient,
                              GameListRepository gameListRepository, LevelRepository levelRepository) {
        this.gdBrowserClient = gdBrowserClient;
        this.gddlClient = gddlClient;
        this.gameListRepository = gameListRepository;
        this.levelRepository = levelRepository;
    }

    @GetMapping("/{gdId}")
    public ResponseEntity<?> lookup(@PathVariable long gdId, @RequestParam(required = false) String tipo,
                                    HttpSession session) {
        if (!SessionUtil.isEditor(session)) {
            return ResponseEntity.status(403).body(Map.of("error", "No autorizado"));
        }

        GdLevelInfo info = gdBrowserClient.fetchLevel(gdId);
        if (info == null) {
            return ResponseEntity.ok(GdLookupResponse.notFound());
        }

        GameList list = (tipo == null || tipo.isBlank()) ? null : gameListRepository.findBySlug(tipo).orElse(null);

        // En listas con dificultad, GDDL da el tier (el mismo formato que luego escribira la sincronizacion).
        String difficulty = info.difficulty();
        if (list != null && list.isHasDifficulty()) {
            String tier = gddlClient.fetchDifficulty(gdId);
            if (tier != null) {
                difficulty = tier;
            }
        }

        Integer alreadyAt = list == null ? null
                : levelRepository.findFirstByGameListAndGdId(list, gdId).map(Level::getPosition).orElse(null);

        return ResponseEntity.ok(new GdLookupResponse(true, info.name(), info.author(), difficulty,
                info.stars(), info.platformer(), alreadyAt));
    }
}
