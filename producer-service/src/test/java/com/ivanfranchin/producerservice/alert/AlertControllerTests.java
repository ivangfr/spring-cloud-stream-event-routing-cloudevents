package com.ivanfranchin.producerservice.alert;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.ivanfranchin.producerservice.alert.dto.CreateEarthquakeAlertRequest;
import com.ivanfranchin.producerservice.alert.dto.CreateWeatherAlertRequest;
import com.ivanfranchin.producerservice.alert.event.EarthquakeAlert;
import com.ivanfranchin.producerservice.alert.event.WeatherAlert;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

@ExtendWith(SpringExtension.class)
@WebFluxTest(AlertController.class)
class AlertControllerTests {

  @Autowired private WebTestClient webTestClient;

  @MockitoBean private AlertEventEmitter alertEventEmitter;

  @Test
  void testCreateEarthquakeAlert() {
    CreateEarthquakeAlertRequest request = new CreateEarthquakeAlertRequest(2.1, 1.0, -1.0);
    AtomicReference<EarthquakeAlert> responseRef = new AtomicReference<>();

    webTestClient
        .post()
        .uri(BASE_URL + "/earthquake")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateEarthquakeAlertRequest.class)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(EarthquakeAlert.class)
        .value(responseRef::set);

    EarthquakeAlert response = responseRef.get();
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.richterScale()).isEqualTo(request.richterScale());
    assertThat(response.epicenterLat()).isEqualTo(request.epicenterLat());
    assertThat(response.epicenterLon()).isEqualTo(request.epicenterLon());
    verify(alertEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateWeatherAlert() {
    CreateWeatherAlertRequest request = new CreateWeatherAlertRequest("message");
    AtomicReference<WeatherAlert> responseRef = new AtomicReference<>();

    webTestClient
        .post()
        .uri(BASE_URL + "/weather")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateWeatherAlertRequest.class)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(WeatherAlert.class)
        .value(responseRef::set);

    WeatherAlert response = responseRef.get();
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.message()).isEqualTo(request.message());
    verify(alertEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateEarthquakeAlertWithInvalidRichterScale() {
    CreateEarthquakeAlertRequest request = new CreateEarthquakeAlertRequest(0.5, 1.0, -1.0);

    webTestClient
        .post()
        .uri(BASE_URL + "/earthquake")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateEarthquakeAlertRequest.class)
        .exchange()
        .expectStatus()
        .isBadRequest();

    verifyNoInteractions(alertEventEmitter);
  }

  @Test
  void testCreateEarthquakeAlertWithNullEpicenterLat() {
    CreateEarthquakeAlertRequest request = new CreateEarthquakeAlertRequest(2.1, null, -1.0);

    webTestClient
        .post()
        .uri(BASE_URL + "/earthquake")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateEarthquakeAlertRequest.class)
        .exchange()
        .expectStatus()
        .isBadRequest();

    verifyNoInteractions(alertEventEmitter);
  }

  @Test
  void testCreateWeatherAlertWithBlankMessage() {
    CreateWeatherAlertRequest request = new CreateWeatherAlertRequest(" ");

    webTestClient
        .post()
        .uri(BASE_URL + "/weather")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateWeatherAlertRequest.class)
        .exchange()
        .expectStatus()
        .isBadRequest();

    verifyNoInteractions(alertEventEmitter);
  }

  private static final String BASE_URL = "/api/alerts";
}
