package com.lapso.gdtracker.web;

import com.lapso.gdtracker.service.CommentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Editar y borrar los propios comentarios desde la ventana de un nivel. */
@RestController
@RequestMapping("/api/comentarios")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> edit(@PathVariable Long id, @RequestBody CommentEditRequest req, HttpSession session) {
        if (!SessionUtil.isEditor(session)) return forbidden("Inicia sesión para editar comentarios");
        return respond(commentService.edit(id, SessionUtil.currentUser(session), req.text()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        if (!SessionUtil.isEditor(session)) return forbidden("Inicia sesión para borrar comentarios");
        return respond(commentService.delete(id, SessionUtil.currentUser(session)));
    }

    private ResponseEntity<?> respond(CommentService.Result result) {
        return switch (result) {
            case OK -> ResponseEntity.ok(Map.of("ok", true));
            case NOT_FOUND -> ResponseEntity.status(404).body(Map.of("error", "El comentario ya no existe"));
            case FORBIDDEN -> forbidden("Solo puedes modificar tus propios comentarios");
            case INVALID -> ResponseEntity.badRequest()
                    .body(Map.of("error", "El comentario no puede estar vacío ni pasar de " + CommentService.MAX_LENGTH + " caracteres"));
        };
    }

    private ResponseEntity<?> forbidden(String message) {
        return ResponseEntity.status(403).body(Map.of("error", message));
    }
}
