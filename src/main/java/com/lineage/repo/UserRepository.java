package com.lineage.repo;

import com.lineage.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByPhone(String phone);

    Optional<User> findByGoogleSub(String googleSub);

    Optional<User> findByFacebookId(String facebookId);

    Optional<User> findByGuestDeviceId(String guestDeviceId);
}
