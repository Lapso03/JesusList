package com.lapso.gdtracker.web;

/** "date": yyyy-MM-dd (o yyyy-MM-ddTHH:mm). Vacio o null = quitar la fecha. */
public record CompletionDateRequest(String username, String date) {
}
