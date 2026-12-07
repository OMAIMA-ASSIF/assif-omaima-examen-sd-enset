package net.omaima.virementserivce.web;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.messaging.RemoteExceptionDescription;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class,
            CompletionException.class,
            CommandExecutionException.class
    })
    public ResponseEntity<Map<String, String>> handle(Exception ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        String message = cause.getMessage();
        if (cause == ex && ex instanceof CommandExecutionException commandException) {
            RemoteExceptionDescription details =
                    commandException.<RemoteExceptionDescription>getDetails().orElse(null);
            if (details != null && !details.getDescriptions().isEmpty()) {
                message = details.getDescriptions().get(0);
            }
        }
        if (message == null) {
            message = ex.getMessage();
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erreur", message));
    }
}
