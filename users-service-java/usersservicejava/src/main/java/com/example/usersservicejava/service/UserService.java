package com.example.usersservicejava.service;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.example.usersservicejava.exception.UserNotFoundException;
import com.example.usersservicejava.dto.AddressDto;
import com.example.usersservicejava.dto.CreateUserRequest;
import com.example.usersservicejava.dto.PagedUserResponse;
import com.example.usersservicejava.dto.UserResponse;
import com.example.usersservicejava.dto.UpdateUserRequest;
import com.example.usersservicejava.entity.User;
import com.example.usersservicejava.entity.Role;
import com.example.usersservicejava.repository.UserRepository;
import com.example.usersservicejava.repository.RoleRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    /**
    * Отримує список усіх користувачів.
    *
    * @return список користувачів у вигляді DTO
    */
    public List<UserResponse> getAll() {
        log.info("Отримання списку всіх користувачів");
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Створює нового користувача з роллю.
     *
     * @param request DTO з даними користувача (username, phone, role, address)
     * @return DTO створеного користувача
     */
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        log.info("Створення нового користувача: username={}, phone={}, role={}",
            request.getUsername(), request.getPhone(), request.getRole());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());

        if (request.getAddress() != null) {
            log.debug("Адреса передана: living={}, registration={}",
                request.getAddress().getLiving(), request.getAddress().getRegistration());

            user.setAddressLiving(request.getAddress().getLiving());
            user.setAddressRegistration(request.getAddress().getRegistration());
        }

        userRepository.save(user);
        log.info("Користувача збережено з id={}", user.getId());

        Role role = new Role();
        role.setRole(request.getRole());
        role.setUser(user);
        roleRepository.save(role);
        log.info("Створено нову роль '{}' для користувача id={}", role.getRole(), user.getId());
        log.info("Роль '{}' прив’язано до користувача id={}", role.getRole(), user.getId());

        user.setRoles(List.of(role));

        return toResponse(user);
    }

    /**
     * Видаляє користувача за його id.
     *
     * @param id ідентифікатор користувача
     * @throws UserNotFoundException якщо користувача не знайдено
     */
    public void deleteUser(Long id) {
        log.info("Спроба видалити користувача з id={}", id);
        if (!userRepository.existsById(id)) {
            log.warn("Користувача з id={} не знайдено", id);
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
        log.info("Користувача з id={} успішно видалено", id);
    }
   
    /**
     * Оновлює дані користувача за його id.
     *
     * @param id ідентифікатор користувача
     * @param request DTO з новими даними користувача
     * @return DTO з оновленими даними користувача
     * @throws UserNotFoundException якщо користувача не знайдено
     */
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        log.info("Оновлення користувача з id={}", id);
        log.debug("Дані для оновлення: username={}, phone={}, role={}, address={}",
                request.getUsername(), request.getPhone(), request.getRole(), request.getAddress());
        
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Користувача з id={} не знайдено", id);
                return new UserNotFoundException(id);
            });

        // username
        if (request.getUsername() != null && !request.getUsername().equals(user.getUsername())) {
            user.setUsername(request.getUsername());
        }

        // phone
        if (request.getPhone() != null && !request.getPhone().equals(user.getPhone())) {
            user.setPhone(request.getPhone());
        }

        // address
        if (request.getAddress() != null) {
            if (request.getAddress().getLiving() != null &&
                    !request.getAddress().getLiving().equals(user.getAddressLiving())) {
                user.setAddressLiving(request.getAddress().getLiving());
            }
            if (request.getAddress().getRegistration() != null &&
                    !request.getAddress().getRegistration().equals(user.getAddressRegistration())) {
                user.setAddressRegistration(request.getAddress().getRegistration());
            }
        }

        userRepository.save(user);

        // role
        String newRole = request.getRole();
        if (newRole != null) {
            List<Role> roles = roleRepository.findByUserId(user.getId());
            if (!roles.isEmpty()) {
                Role role = roles.get(0);
                if (!newRole.equals(role.getRole())) {
                    role.setRole(newRole);
                    roleRepository.save(role);
                    user.setRoles(List.of(role));
                }
            } else {
                Role role = new Role();                
                role.setRole(newRole);
                role.setUser(user);
                log.info("Створено нову роль '{}' для користувача id={}", newRole, user.getId());
                roleRepository.save(role);
                user.setRoles(List.of(role));
            }
        }

        return toResponse(user);
    }

    /**
     * Шукає користувача за username.
     *
     * @param username ім’я користувача для пошуку
     * @return Optional з DTO користувача, якщо знайдено; порожній Optional, якщо ні
     */
    public Optional<UserResponse> getByUsername(String username) {
        log.info("Пошук користувача за username: {}", username);
        return userRepository.findByUsername(username)
                .map(this::toResponse);
    }

    
    /**
     * Допоміжний метод для перетворення Entity User → DTO UserResponse.
     * Використовується у всіх методах, які повертають дані користувача.
     */
    private UserResponse toResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setPhone(user.getPhone());

        AddressDto address = new AddressDto();
        address.setLiving(user.getAddressLiving());
        address.setRegistration(user.getAddressRegistration());
        dto.setAddress(address);

        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            dto.setRole(user.getRoles().get(0).getRole());
        }

        return dto;
    }

    /**
     * Отримує список користувачів з пагінацією.
     *
     * @param page номер сторінки (0 = перша сторінка)
     * @param size кількість користувачів на сторінці
     * @return DTO з користувачами, номером сторінки та кількістю сторінок
     */
    public PagedUserResponse getAllPaged(int page, int size) {
        log.info("Отримання користувачів з пагінацією: page={}, size={}", page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findAll(pageable);

        List<UserResponse> users = userPage.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        PagedUserResponse response = new PagedUserResponse();
        response.setUsers(users);
        response.setPage(userPage.getNumber());
        response.setTotalPages(userPage.getTotalPages());

        return response;
    }

}
