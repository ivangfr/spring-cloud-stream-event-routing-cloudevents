package com.ivanfranchin.consumerservice.properties;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppConfigurationProperties(Map<String, String> routingMap) {

  public AppConfigurationProperties {
    if (routingMap == null || routingMap.isEmpty()) {
      throw new IllegalArgumentException("app.routing-map must not be null or empty");
    }
    routingMap = Map.copyOf(routingMap);
  }
}
