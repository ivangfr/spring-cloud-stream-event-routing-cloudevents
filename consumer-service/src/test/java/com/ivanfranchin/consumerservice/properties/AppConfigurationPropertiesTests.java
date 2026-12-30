package com.ivanfranchin.consumerservice.properties;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.consumerservice.ConsumerServiceApplication;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.stream.binder.test.TestChannelBinderConfiguration;
import org.springframework.context.annotation.Import;

@SpringBootTest(
    classes = ConsumerServiceApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = "spring.jmx.enabled=false")
@Import(TestChannelBinderConfiguration.class)
class AppConfigurationPropertiesTests {

  @Autowired private AppConfigurationProperties appConfigurationProperties;

  @Test
  void testRoutingMapBinding() {
    assertThat(appConfigurationProperties.getRoutingMap())
        .containsExactlyInAnyOrderEntriesOf(
            Map.of(
                "com.ivanfranchin.producerservice.alert.event.EarthquakeAlert", "earthquakeAlert",
                "com.ivanfranchin.producerservice.alert.event.WeatherAlert", "weatherAlert",
                "com.ivanfranchin.producerservice.news.event.CNNNewsCreated", "cnnNewsCreated",
                "com.ivanfranchin.producerservice.news.event.DWNewsCreated", "dwNewsCreated",
                "com.ivanfranchin.producerservice.news.event.RAINewsCreated", "raiNewsCreated"));
  }
}
