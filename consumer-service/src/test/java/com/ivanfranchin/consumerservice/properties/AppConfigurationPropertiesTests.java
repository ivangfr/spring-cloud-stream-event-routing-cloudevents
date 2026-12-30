package com.ivanfranchin.consumerservice.properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    assertThat(appConfigurationProperties.routingMap())
        .containsExactlyInAnyOrderEntriesOf(
            Map.of(
                "com.ivanfranchin.producerservice.alert.event.EarthquakeAlert", "earthquakeAlert",
                "com.ivanfranchin.producerservice.alert.event.WeatherAlert", "weatherAlert",
                "com.ivanfranchin.producerservice.news.event.CNNNewsCreated", "cnnNewsCreated",
                "com.ivanfranchin.producerservice.news.event.DWNewsCreated", "dwNewsCreated",
                "com.ivanfranchin.producerservice.news.event.RAINewsCreated", "raiNewsCreated"));
  }

  @Test
  void testRoutingMapIsImmutable() {
    assertThatThrownBy(() -> appConfigurationProperties.routingMap().put("foo", "bar"))
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void testRoutingMapMustNotBeNullOrEmpty() {
    assertThatThrownBy(() -> new AppConfigurationProperties(null))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new AppConfigurationProperties(Map.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
