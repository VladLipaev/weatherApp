package ru.itis.weatherapp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "verification_codes")
@Getter
@Setter
@NoArgsConstructor
public class VerificationCode {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String code;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private OffsetDateTime expiryDate;

    public VerificationCode(String code, User user, int expiryInMinutes) {
        this.code = code;
        this.user = user;
        this.expiryDate = OffsetDateTime.now().plusMinutes(expiryInMinutes);
    }

    public boolean isExpired() {
        return OffsetDateTime.now().isAfter(expiryDate);
    }
}