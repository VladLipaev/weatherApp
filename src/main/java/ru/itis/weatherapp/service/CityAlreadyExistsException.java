package ru.itis.weatherapp.service;

public class CityAlreadyExistsException extends Throwable {

    public CityAlreadyExistsException(String message) {
        super(message);
    }

    public CityAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
