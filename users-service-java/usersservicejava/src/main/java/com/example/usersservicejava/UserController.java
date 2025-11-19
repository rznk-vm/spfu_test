package com.example.usersservicejava;

import com.example.usersservicejava.dto.CreateUserRequest;
import com.example.usersservicejava.dto.PagedUserResponse;
import com.example.usersservicejava.dto.UpdateUserRequest;
import com.example.usersservicejava.dto.UserResponse;
import com.example.usersservicejava.service.UserService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /api/users
     * Отримує список усіх користувачів.
     *
     * @return список усіх користувачів у вигляді DTO
     */
    @GetMapping
    public List<UserResponse> getAll() {
        return userService.getAll();
    }

    /**
     * GET /api/users?username=...
     * Повертає користувача за його username.
     *
     * @param username ім’я користувача для пошуку
     * @return 200 OK з DTO, якщо знайдено; 404 Not Found, якщо користувача немає
     */   
    @GetMapping(params = "username")
    public ResponseEntity<UserResponse> getByUsername(@RequestParam String username) {
        return userService.getByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/users?page=...&size=...
     * Отримує список користувачів з пагінацією.
     * Якщо параметри не передані → page=0, size=10.
     *
     * @param page номер сторінки
     * @param size кількість користувачів на сторінці
     * @return DTO з користувачами, номером сторінки та кількістю сторінок
     */
    @GetMapping(params = {"page", "size"})
    public PagedUserResponse getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userService.getAllPaged(page, size);
    }

     /**
     * POST /api/users
     * Створює нового користувача з роллю.
     *
     * @param request DTO з даними користувача (username, phone, role, address)
     * @return 200 OK з DTO створеного користувача
     */
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(userService.create(request));
    }

    /**
     * DELETE /api/users/{id}
     * Видаляє користувача за його id.
     *
     * @param id ідентифікатор користувача
     * @return 204 No Content, якщо видалено; 400 Bad Request, якщо користувача немає
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PUT /api/users/{id}
     * Оновлює дані користувача за його id.
     *
     * @param id ідентифікатор користувача
     * @param request DTO з новими даними користувача
     * @return 200 OK з оновленим DTO; 400 Bad Request, якщо користувача не знайдено
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }    


}
