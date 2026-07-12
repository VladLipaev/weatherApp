package ru.itis.weatherapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itis.weatherapp.entity.VerificationCode;
import java.util.Optional;
import java.util.UUID;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, UUID> {
    Optional<VerificationCode> findByCode(String code);
    void deleteByUser(ru.itis.weatherapp.entity.User user);
}