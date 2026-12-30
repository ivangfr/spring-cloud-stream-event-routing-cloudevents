package com.ivanfranchin.consumerservice.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.consumerservice.ConsumerServiceApplication;
import com.ivanfranchin.consumerservice.properties.AppConfigurationProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.cloud.function.cloudevent.CloudEventMessageBuilder;
import org.springframework.cloud.function.context.MessageRoutingCallback;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(
    classes = ConsumerServiceApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = "spring.jmx.enabled=false")
@Import(TestChannelBinderConfiguration.class)
class MessageRoutingConfigTests {

  @Autowired private InputDestination inputDestination;

  @Autowired private MessageRoutingCallback messageRoutingCallback;

  @Autowired private AppConfigurationProperties appConfigurationProperties;

  @Test
  void testRoutingKnownEvents() {
    assertThat(appConfigurationProperties.routingMap()).hasSize(5);

    appConfigurationProperties
        .routingMap()
        .forEach((eventType, expectedFunction) -> {
          Message<String> message =
              CloudEventMessageBuilder.withData("payload").setType(eventType).build();
          assertThat(messageRoutingCallback.routingResult(message)).isEqualTo(expectedFunction);
        });
  }

  @Test
  void testRoutingUnknownEvent() {
    Message<String> message =
        CloudEventMessageBuilder.withData("payload").setType(UNKNOWN_EVENT_TYPE).build();

    assertThat(messageRoutingCallback.routingResult(message)).isEqualTo("unknownEvent");
  }

  @Test
  void testRoutingMessageWithoutType() {
    Message<String> message = CloudEventMessageBuilder.withData("payload").build();

    assertThat(messageRoutingCallback.routingResult(message)).isEqualTo("unknownEvent");
  }

  @Test
  void testUnknownEvent(CapturedOutput output) {
    Message<String> alertEventMessage =
        CloudEventMessageBuilder.withData("Unknown Event")
            .setType(UNKNOWN_EVENT_TYPE)
            .setHeader(PARTITION_KEY, "id")
            .build();

    inputDestination.send(alertEventMessage, DESTINATION_NAME);

    assertThat(output).contains("Received unknown event!");
    assertThat(output).contains("Unknown Event");
  }

  private static final String DESTINATION_NAME = "news.events";
  private static final String PARTITION_KEY = "partitionKey";
  private static final String UNKNOWN_EVENT_TYPE = "com.ivanfranchin.producerservice.UnknownEvent";
}
