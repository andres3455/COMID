package com.comid.comid.users.service;

import com.comid.comid.common.exception.DuplicateResourceException;
import com.comid.comid.common.exception.ResourceNotFoundException;
import com.comid.comid.roles.Role;
import com.comid.comid.roles.repository.RoleRepository;
import com.comid.comid.userrroles.UserRole;
import com.comid.comid.userrroles.repository.UserRoleRepository;
import com.comid.comid.users.User;
import com.comid.comid.users.dto.UserRegistrationRequest;
import com.comid.comid.users.dto.UserResponse;
import com.comid.comid.users.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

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
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional 
    public UserResponse registerUser (UserRegistrationRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String phone = normalizePhone(request.phone());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException(
                    "Ya existe una cuenta con ese correo electrónico"
            );
        }

        if (phone != null && userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException(
                    "Ya existe una cuenta con ese teléfono"
            );
        }

        Role defaultRole = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontró el rol inicial: " + DEFAULT_ROLE
                ));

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
                        "No se encontró el usuario con ID: " + id
                ));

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
                user.getUpdatedAt()
        );
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }

        return phone.trim();
    }
}