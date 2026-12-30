package com.ivanfranchin.producerservice.news;

import com.ivanfranchin.producerservice.common.CloudEventMessageFactory;
import com.ivanfranchin.producerservice.news.event.NewsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component
public class NewsEventEmitter {

  private static final Logger log = LoggerFactory.getLogger(NewsEventEmitter.class);
  private static final String BINDING_NAME = "news-out-0";

  private final StreamBridge streamBridge;
  private final String newsKafkaTopic;

  public NewsEventEmitter(
      StreamBridge streamBridge,
      @Value("${spring.cloud.stream.bindings.news-out-0.destination}") String newsKafkaTopic) {
    this.streamBridge = streamBridge;
    this.newsKafkaTopic = newsKafkaTopic;
  }

  public Message<NewsEvent> send(String key, NewsEvent newsEvent) {
    Message<NewsEvent> message = CloudEventMessageFactory.create(key, newsEvent);

    if (!streamBridge.send(BINDING_NAME, message)) {
      log.error("Failed to send message '{}' to topic '{}'", message, newsKafkaTopic);
      throw new IllegalStateException("Failed to send message to topic " + newsKafkaTopic);
    }
    log.info("Sent message '{}' to topic '{}'", message, newsKafkaTopic);
    return message;
  }
}
