package com.ProManage.ProManage.Repository;

import com.ProManage.ProManage.Entity.PasswordResetToken;
import com.ProManage.ProManage.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUser(User user);
}
