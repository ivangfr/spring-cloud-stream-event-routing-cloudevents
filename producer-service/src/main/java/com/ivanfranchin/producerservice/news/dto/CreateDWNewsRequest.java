package com.ivanfranchin.producerservice.news.dto;

import com.ivanfranchin.producerservice.news.event.DWNewsCreated;
import jakarta.validation.constraints.NotBlank;

public record CreateDWNewsRequest(@NotBlank String titel) {

  public DWNewsCreated toDomain(String id) {
    return new DWNewsCreated(id, titel);
  }
}
