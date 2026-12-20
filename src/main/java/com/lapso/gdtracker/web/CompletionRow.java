package com.lapso.gdtracker.web;

import com.lapso.gdtracker.model.AppUser;
import com.lapso.gdtracker.model.Progress;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Una fila del bloque "Completado por" de la ventana de un nivel. */
public record CompletionRow(String username, int percentage, boolean completed, LocalDateTime completedAt, boolean first) {

    /**
     * Una fila por usuario. Orden: primero los que lo han completado (el mas antiguo arriba, los que no
     * tienen fecha despues) y luego el resto por porcentaje. "first" solo se marca cuando de verdad se
     * puede afirmar quien fue el primero: lo han completado al menos dos, todos con fecha y sin empate.
     */
    public static List<CompletionRow> from(List<AppUser> users, List<Progress> progress) {
        Map<String, Progress> byUser = new HashMap<>();
        for (Progress p : progress) {
            byUser.put(p.getUser().getUsername(), p);
        }

        List<CompletionRow> rows = new ArrayList<>();
        for (AppUser u : users) {
            Progress p = byUser.get(u.getUsername());
            int percentage = p == null ? 0 : p.getPercentage();
            boolean completed = p != null && p.isCompleted();
            rows.add(new CompletionRow(u.getUsername(), percentage, completed, completed ? p.getCompletedAt() : null, false));
        }

        rows.sort(Comparator
                .comparing((CompletionRow r) -> !r.completed())
                .thenComparing(CompletionRow::completedAt, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Comparator.comparingInt(CompletionRow::percentage).reversed())
                .thenComparing(CompletionRow::username));

        List<CompletionRow> completedRows = rows.stream().filter(CompletionRow::completed).toList();
        if (completedRows.size() >= 2 && completedRows.stream().allMatch(r -> r.completedAt() != null)) {
            LocalDateTime earliest = completedRows.get(0).completedAt();
            long tied = completedRows.stream().filter(r -> r.completedAt().equals(earliest)).count();
            if (tied == 1) {
                CompletionRow winner = rows.get(0);
                rows.set(0, new CompletionRow(winner.username(), winner.percentage(), true, winner.completedAt(), true));
            }
        }
        return rows;
    }
}
