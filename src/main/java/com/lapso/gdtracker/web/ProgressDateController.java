package com.lapso.gdtracker.web;

import com.lapso.gdtracker.model.AppUser;
import com.lapso.gdtracker.model.Level;
import com.lapso.gdtracker.model.Progress;
import com.lapso.gdtracker.repository.AppUserRepository;
import com.lapso.gdtracker.repository.LevelRepository;
import com.lapso.gdtracker.repository.ProgressRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

/** Permite a los editores apuntar o corregir la fecha en que un jugador completo un nivel. */
@RestController
@RequestMapping("/admin/api/niveles")
public class ProgressDateController {

    private final LevelRepository levelRepository;
    private final AppUserRepository userRepository;
    private final ProgressRepository progressRepository;

    public ProgressDateController(LevelRepository levelRepository, AppUserRepository userRepository,
                                  ProgressRepository progressRepository) {
        this.levelRepository = levelRepository;
        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
    }

    private ResponseEntity<?> bad(String message) {
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }

    @PostMapping("/{id}/completado")
    public ResponseEntity<?> setCompletionDate(@PathVariable Long id, @RequestBody CompletionDateRequest req,
                                               HttpSession session) {
        if (!SessionUtil.isEditor(session)) {
            return ResponseEntity.status(403).body(Map.of("error", "No autorizado"));
        }

        Level level = levelRepository.findById(id).orElse(null);
        if (level == null) return bad("Nivel no encontrado");

        AppUser user = userRepository.findByUsername(req.username() == null ? "" : req.username()).orElse(null);
        if (user == null) return bad("Usuario no encontrado");

        Progress progress = progressRepository.findByLevelAndUser(level, user).orElse(null);
        if (progress == null || !progress.isCompleted()) {
            return bad("Ese jugador no tiene el nivel completado");
        }

        LocalDateTime when = null;
        if (req.date() != null && !req.date().isBlank()) {
            try {
                when = parse(req.date().trim());
            } catch (DateTimeParseException e) {
                return bad("Fecha no válida");
            }
        }

        progress.setCompletedAt(when);
        progressRepository.save(progress);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    /** "yyyy-MM-ddTHH:mm" = fecha y hora; "yyyy-MM-dd" = ese dia a las 12:00. */
    private LocalDateTime parse(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            return LocalDate.parse(value).atTime(12, 0);
        }
    }
}
