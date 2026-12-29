
package com.furnikart.user.repository;

import com.furnikart.user.entity.Login;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoginRepository
        extends JpaRepository<Login, Long> {

    Optional<Login> findByEmail(String email);

    boolean existsByEmail(String email);
}
