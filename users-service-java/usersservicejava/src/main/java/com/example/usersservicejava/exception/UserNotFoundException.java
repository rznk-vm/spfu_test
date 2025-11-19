package com.example.usersservicejava.exception;


public class UserNotFoundException extends RuntimeException {
    /**
     * Створює виняток для випадку, коли користувача з вказаним id немає.
     *
     * @param id ідентифікатор користувача
     */
    public UserNotFoundException(Long id) {
        super("Користувача з id " + id + " не знайдено");
    }
}
