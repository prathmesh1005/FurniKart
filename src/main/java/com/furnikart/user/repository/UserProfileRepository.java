
package com.furnikart.user.repository;

import com.furnikart.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository
        extends JpaRepository<UserProfile, Long> {

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndUserIdNot(
            String phone,
            Long userId
    );
}
