package com.lapso.gdtracker.service.sync;

/** Datos de un nivel de Geometry Dash obtenidos de GDBrowser a partir de su ID. */
public record GdLevelInfo(long id, String name, String author, String difficulty, Integer stars, boolean platformer) {
}
