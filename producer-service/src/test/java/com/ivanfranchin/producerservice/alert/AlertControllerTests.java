package com.ivanfranchin.producerservice.alert;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.ivanfranchin.producerservice.alert.dto.CreateEarthquakeAlertRequest;
import com.ivanfranchin.producerservice.alert.dto.CreateWeatherAlertRequest;
import com.ivanfranchin.producerservice.alert.event.EarthquakeAlert;
import com.ivanfranchin.producerservice.alert.event.WeatherAlert;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(AlertController.class)
class AlertControllerTests {

  @Autowired private MockMvcTester mockMvc;

  @Autowired private JsonMapper jsonMapper;

  @MockitoBean private AlertEventEmitter alertEventEmitter;

  @Test
  void testCreateEarthquakeAlert() throws Exception {
    CreateEarthquakeAlertRequest request = new CreateEarthquakeAlertRequest(2.1, 1.0, -1.0);

    MvcTestResult result = post(BASE_URL + "/earthquake", request);
    assertThat(result).hasStatus(HttpStatus.CREATED);

    EarthquakeAlert response =
        jsonMapper.readValue(result.getResponse().getContentAsString(), EarthquakeAlert.class);
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.richterScale()).isEqualTo(request.richterScale());
    assertThat(response.epicenterLat()).isEqualTo(request.epicenterLat());
    assertThat(response.epicenterLon()).isEqualTo(request.epicenterLon());
    verify(alertEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateWeatherAlert() throws Exception {
    CreateWeatherAlertRequest request = new CreateWeatherAlertRequest("message");

    MvcTestResult result = post(BASE_URL + "/weather", request);
    assertThat(result).hasStatus(HttpStatus.CREATED);

    WeatherAlert response =
        jsonMapper.readValue(result.getResponse().getContentAsString(), WeatherAlert.class);
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.message()).isEqualTo(request.message());
    verify(alertEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateEarthquakeAlertWithInvalidRichterScale() throws Exception {
    CreateEarthquakeAlertRequest request = new CreateEarthquakeAlertRequest(0.5, 1.0, -1.0);

    MvcTestResult result = post(BASE_URL + "/earthquake", request);
    assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);

    verifyNoInteractions(alertEventEmitter);
  }

  @Test
  void testCreateEarthquakeAlertWithNullRichterScale() throws Exception {
    CreateEarthquakeAlertRequest request = new CreateEarthquakeAlertRequest(null, 1.0, -1.0);

    MvcTestResult result = post(BASE_URL + "/earthquake", request);
    assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);

    verifyNoInteractions(alertEventEmitter);
  }

  @Test
  void testCreateEarthquakeAlertWithNullEpicenterLat() throws Exception {
    CreateEarthquakeAlertRequest request = new CreateEarthquakeAlertRequest(2.1, null, -1.0);

    MvcTestResult result = post(BASE_URL + "/earthquake", request);
    assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);

    verifyNoInteractions(alertEventEmitter);
  }

  @Test
  void testCreateWeatherAlertWithBlankMessage() throws Exception {
    CreateWeatherAlertRequest request = new CreateWeatherAlertRequest(" ");

    MvcTestResult result = post(BASE_URL + "/weather", request);
    assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);

    verifyNoInteractions(alertEventEmitter);
  }

  private MvcTestResult post(String url, Object body) throws Exception {
    return mockMvc
        .post()
        .uri(url)
        .accept(MediaType.APPLICATION_JSON)
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonMapper.writeValueAsString(body))
        .exchange();
  }

  private static final String BASE_URL = "/api/alerts";
}
