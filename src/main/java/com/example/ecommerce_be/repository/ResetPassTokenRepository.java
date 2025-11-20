package com.example.ecommerce_be.repository;


import com.example.ecommerce_be.model.ResetPassToken;
import com.example.ecommerce_be.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface ResetPassTokenRepository extends JpaRepository<ResetPassToken, Long> {
    Optional<ResetPassToken> findByToken(String token);

    Optional<ResetPassToken> findByUser(User user);
}
