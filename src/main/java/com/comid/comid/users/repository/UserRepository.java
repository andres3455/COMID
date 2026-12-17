package com.comid.comid.users.repository;

import com.comid.comid.users.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);
    
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    Optional<User> findByAuthUserId(UUID authUserId);

    boolean existsByAuthUserId(UUID authUserId);

}
