package com.lapso.gdtracker.service;

import com.lapso.gdtracker.model.LevelComment;
import com.lapso.gdtracker.repository.LevelCommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Editar y borrar comentarios. Solo su autor puede tocar un comentario. */
@Service
public class CommentService {

    /** Igual que la longitud de la columna en la base de datos. */
    public static final int MAX_LENGTH = 1000;

    public enum Result { OK, NOT_FOUND, FORBIDDEN, INVALID }

    private final LevelCommentRepository commentRepository;

    public CommentService(LevelCommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    @Transactional
    public Result edit(Long commentId, String username, String newText) {
        LevelComment comment = commentRepository.findById(commentId).orElse(null);
        if (comment == null) return Result.NOT_FOUND;
        if (!comment.getUser().getUsername().equals(username)) return Result.FORBIDDEN;

        String text = newText == null ? "" : newText.trim();
        if (text.isEmpty() || text.length() > MAX_LENGTH) return Result.INVALID;

        // Si no ha cambiado nada no se marca como editado.
        if (!text.equals(comment.getText())) {
            comment.edit(text);
            commentRepository.save(comment);
        }
        return Result.OK;
    }

    @Transactional
    public Result delete(Long commentId, String username) {
        LevelComment comment = commentRepository.findById(commentId).orElse(null);
        if (comment == null) return Result.NOT_FOUND;
        if (!comment.getUser().getUsername().equals(username)) return Result.FORBIDDEN;

        commentRepository.delete(comment);
        return Result.OK;
    }
}
