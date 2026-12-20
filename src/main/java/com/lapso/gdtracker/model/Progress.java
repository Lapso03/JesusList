package com.lapso.gdtracker.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "progress", uniqueConstraints = @UniqueConstraint(columnNames = {"level_id", "user_id"}))
public class Progress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "level_id")
    private Level level;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    /** 0-100. En Platformer solo se usan 0 o 100 (no completado / completado). */
    @Column(nullable = false)
    private int percentage;

    /**
     * Cuando se completo el nivel por primera vez (hora de España). Null = no completado, o completado
     * antes de que existiera este dato (se puede apuntar a mano desde la ventana del nivel).
     */
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected Progress() {
    }

    public Progress(Level level, AppUser user, int percentage) {
        this.level = level;
        this.user = user;
        this.percentage = percentage;
    }

    public boolean isCompleted() {
        return percentage >= 100;
    }

    public Long getId() {
        return id;
    }

    public Level getLevel() {
        return level;
    }

    public AppUser getUser() {
        return user;
    }

    public int getPercentage() {
        return percentage;
    }

    /**
     * Cambia el porcentaje. Al pasar de "no completado" a 100% se apunta la fecha, salvo que ya hubiera
     * una: asi, si alguien desmarca un nivel por error y lo vuelve a marcar, no pierde la fecha real en
     * que se lo paso (y tampoco se inventa una fecha para completados antiguos al guardar otra vez el 100).
     */
    public void setPercentage(int percentage) {
        boolean wasCompleted = this.percentage >= 100;
        this.percentage = Math.max(0, Math.min(100, percentage));
        if (!wasCompleted && this.percentage >= 100 && completedAt == null) {
            completedAt = LocalDateTime.now(LevelLogEntry.ZONE);
        }
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
