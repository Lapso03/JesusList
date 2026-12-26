package com.lapso.gdtracker.service;

import com.lapso.gdtracker.model.AppUser;
import com.lapso.gdtracker.model.GameList;
import com.lapso.gdtracker.model.Level;
import com.lapso.gdtracker.model.LevelComment;
import com.lapso.gdtracker.model.LevelLogEntry;
import com.lapso.gdtracker.model.Progress;
import com.lapso.gdtracker.repository.AppUserRepository;
import com.lapso.gdtracker.repository.GameListRepository;
import com.lapso.gdtracker.repository.LevelCommentRepository;
import com.lapso.gdtracker.repository.LevelLogRepository;
import com.lapso.gdtracker.repository.LevelRepository;
import com.lapso.gdtracker.repository.ProgressRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Reune todos los datos de la web en una estructura lista para guardarse como JSON: listas, niveles,
 * progreso (con fecha de completado), comentarios e historial. Las claves siguen los nombres de los campos
 * (y el formato de seed/classic.json). No incluye contraseñas: los usuarios se vuelven a registrar al
 * iniciar sesion si algun dia hubiera que restaurar.
 */
@Service
public class BackupService {

    public static final int FORMAT_VERSION = 1;

    private final GameListRepository gameListRepository;
    private final LevelRepository levelRepository;
    private final ProgressRepository progressRepository;
    private final LevelCommentRepository commentRepository;
    private final LevelLogRepository levelLogRepository;
    private final AppUserRepository userRepository;

    public BackupService(GameListRepository gameListRepository, LevelRepository levelRepository,
                         ProgressRepository progressRepository, LevelCommentRepository commentRepository,
                         LevelLogRepository levelLogRepository, AppUserRepository userRepository) {
        this.gameListRepository = gameListRepository;
        this.levelRepository = levelRepository;
        this.progressRepository = progressRepository;
        this.commentRepository = commentRepository;
        this.levelLogRepository = levelLogRepository;
        this.userRepository = userRepository;
    }

    public Map<String, Object> build(String exportedBy) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("format", "jesuslist-backup");
        root.put("version", FORMAT_VERSION);
        root.put("exportedAt", LocalDateTime.now(LevelLogEntry.ZONE).toString());
        root.put("exportedBy", exportedBy);
        root.put("users", userRepository.findAll().stream().map(AppUser::getUsername).toList());

        // Se cargan de golpe y se agrupan por nivel, en vez de hacer una consulta por cada nivel.
        Map<Long, List<Progress>> progressByLevel = progressRepository.findAll().stream()
                .collect(Collectors.groupingBy(p -> p.getLevel().getId()));
        Map<Long, List<LevelComment>> commentsByLevel = commentRepository.findAll().stream()
                .collect(Collectors.groupingBy(c -> c.getLevel().getId()));

        List<Map<String, Object>> lists = new ArrayList<>();
        for (GameList list : gameListRepository.findAllByOrderByDisplayOrderAsc()) {
            Map<String, Object> l = new LinkedHashMap<>();
            l.put("slug", list.getSlug());
            l.put("name", list.getName());
            l.put("emoji", list.getEmoji());
            l.put("description", list.getDescription());
            l.put("hasDifficulty", list.isHasDifficulty());
            l.put("displayOrder", list.getDisplayOrder());

            List<Map<String, Object>> levels = new ArrayList<>();
            for (Level level : levelRepository.findByGameListOrderByPositionAsc(list)) {
                levels.add(levelToMap(level,
                        progressByLevel.getOrDefault(level.getId(), List.of()),
                        commentsByLevel.getOrDefault(level.getId(), List.of())));
            }
            l.put("levels", levels);

            l.put("log", levelLogRepository.findByGameListOrderByCreatedAtDescIdDesc(list).stream()
                    .map(BackupService::logToMap)
                    .toList());
            lists.add(l);
        }
        root.put("lists", lists);
        return root;
    }

    private Map<String, Object> levelToMap(Level level, List<Progress> progress, List<LevelComment> comments) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("position", level.getPosition());
        m.put("legacy", level.isLegacy());
        m.put("name", level.getName());
        m.put("gdId", level.getGdId());
        m.put("staticDifficulty", level.getStaticDifficulty());
        m.put("aredlPosition", level.getAredlPosition());
        m.put("gddlDifficulty", level.getGddlDifficulty());
        m.put("lastSyncedAt", level.getLastSyncedAt() == null ? null : level.getLastSyncedAt().toString());
        m.put("showcaseVideoUrl", level.getShowcaseVideoUrl());

        Map<String, Object> progressMap = new LinkedHashMap<>();
        progress.stream()
                .sorted((a, b) -> a.getUser().getUsername().compareToIgnoreCase(b.getUser().getUsername()))
                .forEach(p -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("percentage", p.getPercentage());
                    entry.put("completedAt", p.getCompletedAt() == null ? null : p.getCompletedAt().toString());
                    progressMap.put(p.getUser().getUsername(), entry);
                });
        m.put("progress", progressMap);

        m.put("comments", comments.stream()
                .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .map(c -> {
                    Map<String, Object> cm = new LinkedHashMap<>();
                    cm.put("user", c.getUser().getUsername());
                    cm.put("text", c.getText());
                    cm.put("createdAt", c.getCreatedAt().toString());
                    cm.put("editedAt", c.getEditedAt() == null ? null : c.getEditedAt().toString());
                    return cm;
                })
                .toList());
        return m;
    }

    private static Map<String, Object> logToMap(LevelLogEntry e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", e.getType().name());
        m.put("levelName", e.getLevelName());
        m.put("levelId", e.getLevelId());
        m.put("oldPosition", e.getOldPosition());
        m.put("newPosition", e.getNewPosition());
        m.put("actor", e.getActor());
        m.put("createdAt", e.getCreatedAt().toString());
        return m;
    }
}
