package com.ivanfranchin.producerservice.news.dto;

import com.ivanfranchin.producerservice.news.event.RAINewsCreated;
import jakarta.validation.constraints.NotBlank;

public record CreateRAINewsRequest(@NotBlank String titolo) {

  public RAINewsCreated toDomain(String id) {
    return new RAINewsCreated(id, titolo);
  }
}
