package com.polycafe.api.repository;

import com.polycafe.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    boolean existsByEmail(String email);
    
    java.util.List<User> findByRoleIn(java.util.List<com.polycafe.api.entity.Role> roles);
    java.util.List<User> findByRole(com.polycafe.api.entity.Role role);
}
