package com.ivanfranchin.producerservice.alert;

import com.ivanfranchin.producerservice.alert.event.AlertEvent;
import com.ivanfranchin.producerservice.common.CloudEventMessageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
public class AlertEventEmitter {

  private static final Logger log = LoggerFactory.getLogger(AlertEventEmitter.class);
  private static final String BINDING_NAME = "alert-out-0";

  private final StreamBridge streamBridge;
  private final String alertKafkaTopic;

  public AlertEventEmitter(
      StreamBridge streamBridge,
      @Value("${spring.cloud.stream.bindings.alert-out-0.destination}") String alertKafkaTopic) {
    this.streamBridge = streamBridge;
    this.alertKafkaTopic = alertKafkaTopic;
  }

  public Message<AlertEvent> send(String key, AlertEvent alertEvent) {
    Message<AlertEvent> message = CloudEventMessageFactory.create(key, alertEvent);

    if (!streamBridge.send(BINDING_NAME, message)) {
      log.error("Failed to send message '{}' to topic '{}'", message, alertKafkaTopic);
      throw new IllegalStateException("Failed to send message to topic " + alertKafkaTopic);
    }
    log.info("Sent message '{}' to topic '{}'", message, alertKafkaTopic);
    return message;
  }
}
