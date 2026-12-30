package com.ivanfranchin.producerservice.alert;

import static com.ivanfranchin.producerservice.CloudEventAssertions.PARTITION_KEY;
import static com.ivanfranchin.producerservice.CloudEventAssertions.assertCloudEvent;
import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.producerservice.ProducerServiceApplication;
import com.ivanfranchin.producerservice.alert.event.AlertEvent;
import com.ivanfranchin.producerservice.alert.event.EarthquakeAlert;
import com.ivanfranchin.producerservice.alert.event.WeatherAlert;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.OutputDestination;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(
    classes = ProducerServiceApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Import(TestChannelBinderConfiguration.class)
class AlertEventEmitterTests {

  @Autowired private AlertEventEmitter alertEventEmitter;

  @Autowired private JsonMapper jsonMapper;

  @Autowired private OutputDestination outputDestination;

  @Test
  void testSendEarthquakeAlert() {
    EarthquakeAlert earthquakeAlert = new EarthquakeAlert("id", 2.1, 1.0, -1.0);

    Message<AlertEvent> sentMessage = alertEventEmitter.send(earthquakeAlert.id(), earthquakeAlert);
    assertThat(sentMessage).isNotNull();
    assertThat(sentMessage.getPayload()).isEqualTo(earthquakeAlert);
    assertThat(sentMessage.getHeaders().get(PARTITION_KEY)).isEqualTo("id");

    Message<byte[]> outputMessage = outputDestination.receive(0, BINDING_NAME);
    assertCloudEvent(outputMessage, EarthquakeAlert.class, "id");

    EarthquakeAlert payload =
        jsonMapper.readValue(outputMessage.getPayload(), EarthquakeAlert.class);
    assertThat(payload).isEqualTo(earthquakeAlert);
  }

  @Test
  void testSendWeatherAlert() {
    WeatherAlert weatherAlert = new WeatherAlert("id", "message");

    Message<AlertEvent> sentMessage = alertEventEmitter.send(weatherAlert.id(), weatherAlert);
    assertThat(sentMessage).isNotNull();
    assertThat(sentMessage.getPayload()).isEqualTo(weatherAlert);
    assertThat(sentMessage.getHeaders().get(PARTITION_KEY)).isEqualTo("id");

    Message<byte[]> outputMessage = outputDestination.receive(0, BINDING_NAME);
    assertCloudEvent(outputMessage, WeatherAlert.class, "id");

    WeatherAlert payload = jsonMapper.readValue(outputMessage.getPayload(), WeatherAlert.class);
    assertThat(payload).isEqualTo(weatherAlert);
  }

  private static final String BINDING_NAME = "alert.events";
}
