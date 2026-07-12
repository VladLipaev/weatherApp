package ru.itis.weatherapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itis.weatherapp.entity.City;
import ru.itis.weatherapp.listener.CityWeatherInfo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CityRepository extends JpaRepository<City, UUID> {


    @Modifying
    @Query(value = "insert into public.cities(id, city, country, latitude, longitude, enabled) values (:uuid, :city, :country, :latitude, :longitude, :enabled) on conflict do nothing", nativeQuery = true)
    int trySave(UUID uuid, String city, String country, BigDecimal latitude, BigDecimal longitude, Boolean enabled);

    Optional<City> findByLatitudeAndLongitude(BigDecimal latitude, BigDecimal longitude);

    @Modifying
    @Query("update City c set c.weatherInfo = :weatherInfo, c.updatedAt = :now where c.id = :uuid")
    void updateWeatherInfo(UUID uuid, CityWeatherInfo weatherInfo, OffsetDateTime now);

    @Query("SELECT c FROM City c WHERE c.enabled = true AND (c.updatedAt IS NULL OR c.updatedAt < :threshold)")
    List<City> findStaleCities(@Param("threshold") OffsetDateTime threshold);

    List<City> findAllByEnabledTrue();

    Optional<City> findByIdAndEnabled(UUID id, boolean enabled);
}
