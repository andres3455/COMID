package com.comid.comid.users.service;

import com.comid.comid.common.exception.DuplicateResourceException;
import com.comid.comid.common.exception.ResourceNotFoundException;
import com.comid.comid.roles.Role;
import com.comid.comid.roles.dto.RoleResponse;
import com.comid.comid.roles.repository.RoleRepository;
import com.comid.comid.userrroles.UserRole;
import com.comid.comid.userrroles.repository.UserRoleRepository;
import com.comid.comid.users.User;
import com.comid.comid.users.dto.UserProfileCreationRequest;
import com.comid.comid.users.dto.UserProfileUpdateRequest;
import com.comid.comid.users.dto.UserRegistrationRequest;
import com.comid.comid.users.dto.UserResponse;
import com.comid.comid.users.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private static final String DEFAULT_ROLE = "BUYER";
    private static final String DEFAULT_STATUS = "ACTIVE";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponse registerUser(UserRegistrationRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String phone = normalizePhone(request.phone());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException(
                    "Ya existe una cuenta con ese correo electrónico");
        }

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException(
                    "Ya existe una cuenta con ese teléfono");
        }

        Role defaultRole = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el rol inicial: " + DEFAULT_ROLE));

        User user = User.create();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(phone);
        user.setStatus(DEFAULT_STATUS);
        user.setLanguage(request.language().trim());

        User savedUser = userRepository.save(user);

        UserRole userRole = new UserRole(savedUser, defaultRole);
        userRoleRepository.save(userRole);

        return toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el usuario con ID: " + id));

        return toResponse(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getProfileImageUrl(),
                user.getStatus(),
                user.getLanguage(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

    private UserResponse mapToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getProfileImageUrl(),
                user.getStatus(),
                user.getLanguage(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }

        return phone.trim();
    }

    @Override
    @Transactional
    public UserResponse createProfileForAuthenticatedUser(
            UUID authUserId,
            String email,
            UserProfileCreationRequest request) {

        // 1. Validate identity information
        if (authUserId == null) {
            throw new IllegalArgumentException(
                    "Supabase Auth user ID is required");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated user email is required");
        }

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        // 2. Idempotency: return existing profile if already linked
        var existingUser = userRepository.findByAuthUserId(authUserId);

        if (existingUser.isPresent()) {
            return mapToResponse(existingUser.get());
        }

        // 3. Check email uniqueness
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException(
                    "Email is already registered in COMID");
        }

        // 4. Normalize phone
        String phone = request.phone();

        if (phone != null && phone.isBlank()) {
            phone = null;
        }

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException(
                    "Phone number is already registered");
        }

        // 5. Get default BUYER role
        Role defaultRole = roleRepository.findByName("BUYER")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Default BUYER role was not found"));

        // 6. Create COMID profile
        User user = User.create();

        user.setAuthUserId(authUserId);
        user.setEmail(normalizedEmail);

        // Password is managed by Supabase Auth
        user.setPasswordHash(null);

        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(phone);
        user.setProfileImageUrl(request.profileImageUrl());
        user.setStatus("ACTIVE");
        user.setLanguage(request.language().trim());

        // 7. Save profile
        User savedUser = userRepository.save(user);

        // 8. Assign default BUYER role
        UserRole userRole = new UserRole(savedUser, defaultRole);

        userRoleRepository.save(userRole);

        // 9. Return public response
        return mapToResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findByAuthUserId(UUID authUserId) {

        User user = userRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el perfil del usuario autenticado"));

        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateAuthenticatedUserProfile(
            UUID authUserId,
            UserProfileUpdateRequest request) {

        // 1. Buscar el usuario autenticado
        User user = userRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el perfil del usuario autenticado"));

        // 2. Normalizar el teléfono
        String phone = request.phone();

        if (phone != null) {
            phone = phone.trim();

            if (phone.isEmpty()) {
                phone = null;
            }
        }

        // 3. Validar que el teléfono no pertenezca a otro usuario
        if (phone != null && !phone.equals(user.getPhone())) {

            if (userRepository.existsByPhone(phone)) {
                throw new DuplicateResourceException(
                        "El número de teléfono ya está registrado");
            }
        }

        // 4. Actualizar únicamente los campos permitidos
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(phone);
        user.setLanguage(request.language().trim());
        user.setProfileImageUrl(request.profileImageUrl());

        // 5. Persistir los cambios
        User updatedUser = userRepository.save(user);

        // 6. Devolver la información actualizada
        return mapToResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> findRolesByAuthUserId(UUID authUserId) {

        // 1. Buscar al usuario autenticado
        User user = userRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el perfil del usuario autenticado"));

        // 2. Consultar los roles asociados al usuario
        return userRoleRepository.findAllByUser_Id(user.getId())
                .stream()
                .map(userRole -> {
                    Role role = userRole.getRole();

                    return new RoleResponse(
                            role.getId(),
                            role.getName(),
                            role.getDescription());
                })
                .toList();
    }

}