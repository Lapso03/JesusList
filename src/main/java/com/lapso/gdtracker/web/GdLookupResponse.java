package com.lapso.gdtracker.web;

/**
 * Respuesta del autocompletado del panel de admin. "difficulty" ya viene con el formato de la lista
 * (en listas con dificultad, "Extreme Demon (Tier 24)" si GDDL lo conoce). "alreadyInListPosition" es la
 * posicion del nivel si ese ID de GD ya esta en la lista.
 */
public record GdLookupResponse(boolean found, String name, String author, String difficulty, Integer stars,
                               boolean platformer, Integer alreadyInListPosition) {

    public static GdLookupResponse notFound() {
        return new GdLookupResponse(false, null, null, null, null, false, null);
    }
}
