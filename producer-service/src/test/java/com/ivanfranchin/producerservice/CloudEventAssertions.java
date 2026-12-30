package com.ivanfranchin.producerservice;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import org.springframework.cloud.function.cloudevent.CloudEventMessageUtils;
import org.springframework.http.MediaType;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;

public final class CloudEventAssertions {

  public static final String PARTITION_KEY = "partitionKey";
  private static final String VERSION_1_0 = "1.0";
  private static final URI SOURCE_URI = URI.create("https://spring.io/");

  private CloudEventAssertions() {}

  public static void assertCloudEvent(
      Message<?> message, Class<?> expectedType, String expectedPartitionKey) {
    MessageHeaders headers = message.getHeaders();
    assertThat(headers.get(MessageHeaders.CONTENT_TYPE))
        .isEqualTo(MediaType.APPLICATION_JSON_VALUE);
    assertThat(headers.get(PARTITION_KEY)).isEqualTo(expectedPartitionKey);
    assertThat(CloudEventMessageUtils.getSource(message)).isEqualTo(SOURCE_URI);
    assertThat(CloudEventMessageUtils.getSpecVersion(message)).isEqualTo(VERSION_1_0);
    assertThat(CloudEventMessageUtils.getType(message)).isEqualTo(expectedType.getName());
    assertThat(CloudEventMessageUtils.getId(message)).isNotBlank();
  }
}
