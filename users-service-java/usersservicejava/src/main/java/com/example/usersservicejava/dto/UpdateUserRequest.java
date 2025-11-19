package com.example.usersservicejava.dto;

/**
 * DTO для часткового оновлення користувача (PUT).
 * Усі поля optional: якщо поле не передано (null) — не оновлюємо його.
 * Якщо поле передано і відрізняється від значення в БД — оновлюємо.
 */
public class UpdateUserRequest {
    private String username;      // optional
    private String phone;         // optional
    private String role;          // optional
    private AddressDto address;   // optional

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public AddressDto getAddress() { return address; }
    public void setAddress(AddressDto address) { this.address = address; }
}
