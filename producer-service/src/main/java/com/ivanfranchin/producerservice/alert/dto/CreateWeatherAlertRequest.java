package com.ivanfranchin.producerservice.alert.dto;

import com.ivanfranchin.producerservice.alert.event.WeatherAlert;
import jakarta.validation.constraints.NotBlank;

public record CreateWeatherAlertRequest(@NotBlank String message) {

  public WeatherAlert toDomain(String id) {
    return new WeatherAlert(id, message);
  }
}
