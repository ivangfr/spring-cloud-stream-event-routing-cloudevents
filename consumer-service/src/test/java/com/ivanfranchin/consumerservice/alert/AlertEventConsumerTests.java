package com.ivanfranchin.consumerservice.alert;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.consumerservice.ConsumerServiceApplication;
import com.ivanfranchin.consumerservice.alert.event.AlertEvent;
import com.ivanfranchin.consumerservice.alert.event.EarthquakeAlert;
import com.ivanfranchin.consumerservice.alert.event.WeatherAlert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.cloud.function.cloudevent.CloudEventMessageBuilder;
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
class AlertEventConsumerTests {

  @Autowired private InputDestination inputDestination;

  @Test
  void testEarthquakeAlert(CapturedOutput output) {
    AlertEvent alertEvent = new EarthquakeAlert("id", 2.1, 1.0, -1.0);
    Message<AlertEvent> alertEventMessage =
        CloudEventMessageBuilder.withData(alertEvent)
            .setType("com.ivanfranchin.producerservice.alert.event.EarthquakeAlert")
            .setHeader(PARTITION_KEY, "id")
            .build();

    inputDestination.send(alertEventMessage, DESTINATION_NAME);

    assertThat(output).contains("Received Earthquake alert!");
    assertThat(output)
        .contains(
            "PAYLOAD: EarthquakeAlert[id=id, richterScale=2.1, epicenterLat=1.0, epicenterLon=-1.0]");
    assertThat(output).doesNotContain("Received unknown event!");
  }

  @Test
  void testWeatherAlert(CapturedOutput output) {
    AlertEvent alertEvent = new WeatherAlert("id", "message");
    Message<AlertEvent> alertEventMessage =
        CloudEventMessageBuilder.withData(alertEvent)
            .setType("com.ivanfranchin.producerservice.alert.event.WeatherAlert")
            .setHeader(PARTITION_KEY, "id")
            .build();

    inputDestination.send(alertEventMessage, DESTINATION_NAME);

    assertThat(output).contains("Received Weather alert!");
    assertThat(output).contains("PAYLOAD: WeatherAlert[id=id, message=message]");
    assertThat(output).doesNotContain("Received unknown event!");
  }

  private static final String DESTINATION_NAME = "alert.events";
  private static final String PARTITION_KEY = "partitionKey";
}
