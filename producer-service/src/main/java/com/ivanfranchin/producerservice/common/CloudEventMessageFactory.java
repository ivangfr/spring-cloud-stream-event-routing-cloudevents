package com.ivanfranchin.producerservice.common;

import org.springframework.cloud.function.cloudevent.CloudEventMessageBuilder;
import org.springframework.messaging.Message;

public final class CloudEventMessageFactory {

  private static final String PARTITION_KEY_HEADER = "partitionKey";

  private CloudEventMessageFactory() {}

  public static <T> Message<T> create(String partitionKey, T payload) {
    return CloudEventMessageBuilder.withData(payload)
        .setHeader(PARTITION_KEY_HEADER, partitionKey)
        .build();
  }
}
