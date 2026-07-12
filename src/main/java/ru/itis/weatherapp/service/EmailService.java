package ru.itis.weatherapp.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    @Value("${spring.mail.username}")
    private String senderEmail;

    private final JavaMailSender mailSender;

    public void sendPasswordResetCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Код подтверждения для смены пароля");
        message.setText("Ваш 6-значный код для смены пароля: " + code + "\nКод действителен 10 минут.");
        message.setFrom(senderEmail);

        mailSender.send(message);
        log.info("Код смены пароля отправлен на {}", to);
    }

    public void sendNewPassword(String to, String newPassword) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Сброс пароля администратором");
        message.setText("Администратор сбросил ваш пароль.\nНовый пароль для входа: " + newPassword + "\nРекомендуем сменить его в профиле.");
        message.setFrom(senderEmail);
        mailSender.send(message);
    }

    public void sendRegistrationActivationCode(String to, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Подтверждение регистрации в WeatherApp");
        message.setText("Спасибо за регистрацию в нашем приложении!\n\n" +
                "Ваш 6-значный код подтверждения: " + code + "\n" +
                "Код действителен в течение 15 минут.\n\n" +
                "Если вы не запрашивали это письмо, просто проигнорируйте его.");
        message.setFrom(senderEmail);

        mailSender.send(message);
        log.info("Код подтверждения регистрации [{}] успешно отправлен на адрес {}", code, to);
    }
}