package com.lapso.gdtracker.web;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.lapso.gdtracker.model.LevelLogEntry;
import com.lapso.gdtracker.service.BackupService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** Descarga una copia de seguridad completa de los datos en un archivo .json (solo para quien haya iniciado sesion). */
@Controller
public class BackupController {

    private final BackupService backupService;
    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public BackupController(BackupService backupService) {
        this.backupService = backupService;
    }

    @GetMapping("/admin/backup")
    public ResponseEntity<byte[]> download(HttpSession session) {
        if (!SessionUtil.isEditor(session)) {
            return ResponseEntity.status(302).header(HttpHeaders.LOCATION, "/login").build();
        }
        try {
            String json = objectMapper.writeValueAsString(backupService.build(SessionUtil.currentUser(session)));
            String filename = "jesuslist-backup-" + LocalDate.now(LevelLogEntry.ZONE) + ".json";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(json.getBytes(StandardCharsets.UTF_8));
        } catch (JsonProcessingException e) {
            return ResponseEntity.status(500).build();
        }
    }
}
