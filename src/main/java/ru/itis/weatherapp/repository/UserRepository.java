package ru.itis.weatherapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itis.weatherapp.entity.Role;
import ru.itis.weatherapp.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByUsername(String username);

    @Query("SELECT c.id FROM User u JOIN u.cities c WHERE u.username = :username and c.enabled=true")
    List<UUID> findUserCitiesEnabledIdsByUsername(@Param("username") String username);

    @Query("SELECT u.username FROM User u JOIN u.cities c WHERE c.id = :cityId")
    List<String> findUsernamesByCityId(@Param("cityId") UUID cityId);

    @Query("select u.role from User u where u.username = :username")
    Role getRoleByUsername(String username);
}
