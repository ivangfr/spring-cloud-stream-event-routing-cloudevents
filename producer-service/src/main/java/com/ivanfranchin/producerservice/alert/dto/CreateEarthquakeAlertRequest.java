package com.ivanfranchin.producerservice.alert.dto;

import com.ivanfranchin.producerservice.alert.event.EarthquakeAlert;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateEarthquakeAlertRequest(
    @NotNull @DecimalMin(value = "1.0") Double richterScale,
    @NotNull Double epicenterLat,
    @NotNull Double epicenterLon) {

  public EarthquakeAlert toDomain(String id) {
    return new EarthquakeAlert(id, richterScale, epicenterLat, epicenterLon);
  }
}
