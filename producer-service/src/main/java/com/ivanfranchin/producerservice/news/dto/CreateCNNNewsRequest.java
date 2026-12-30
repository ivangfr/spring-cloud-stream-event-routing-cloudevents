package com.ivanfranchin.producerservice.news.dto;

import com.ivanfranchin.producerservice.news.event.CNNNewsCreated;
import jakarta.validation.constraints.NotBlank;

public record CreateCNNNewsRequest(@NotBlank String title) {

  public CNNNewsCreated toDomain(String id) {
    return new CNNNewsCreated(id, title);
  }
}
