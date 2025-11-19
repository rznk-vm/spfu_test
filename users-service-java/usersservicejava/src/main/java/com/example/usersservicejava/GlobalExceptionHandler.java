package com.example.usersservicejava;

import com.example.usersservicejava.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Глобальний обробник винятків.
 * Перехоплює помилки валідації та логіки, щоб повернути зрозумілу відповідь клієнту.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Обробляє винятки валідації (@Valid).
     *
     * @param ex виняток, що містить інформацію про помилки валідації
     * @return відповідь зі статусом 400 та списком помилок (поле + повідомлення)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationException(MethodArgumentNotValidException ex) {
        List<Object> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> {
                    java.util.Map<String, String> err = new java.util.HashMap<>();
                    err.put("field", error.getField());
                    err.put("message", error.getDefaultMessage());
                    return err;
                })
                .collect(Collectors.toList());

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("errors", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Обробляє виняток, коли користувача не знайдено.
     *
     * @param ex виняток UserNotFoundException з повідомленням про відсутність користувача
     * @return відповідь зі статусом 400 та повідомленням у форматі JSON
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Object> handleUserNotFound(UserNotFoundException ex) {
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("status", HttpStatus.BAD_REQUEST.value());
        response.put("errors", List.of(java.util.Map.of(
                "field", "id",
                "message", ex.getMessage()
        )));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }


}
