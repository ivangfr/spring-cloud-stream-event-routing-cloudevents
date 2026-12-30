package com.ivanfranchin.producerservice.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.ivanfranchin.producerservice.news.dto.CreateCNNNewsRequest;
import com.ivanfranchin.producerservice.news.dto.CreateDWNewsRequest;
import com.ivanfranchin.producerservice.news.dto.CreateRAINewsRequest;
import com.ivanfranchin.producerservice.news.event.CNNNewsCreated;
import com.ivanfranchin.producerservice.news.event.DWNewsCreated;
import com.ivanfranchin.producerservice.news.event.RAINewsCreated;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.json.JsonMapper;

@WebMvcTest(NewsController.class)
class NewsControllerTests {

  @Autowired private MockMvcTester mockMvc;

  @Autowired private JsonMapper jsonMapper;

  @MockitoBean private NewsEventEmitter newsEventEmitter;

  @Test
  void testCreateCNNNews() throws Exception {
    CreateCNNNewsRequest request = new CreateCNNNewsRequest("title");

    MvcTestResult result = post(BASE_URL + "/cnn", request);
    assertThat(result).hasStatus(HttpStatus.CREATED);

    CNNNewsCreated response =
        jsonMapper.readValue(result.getResponse().getContentAsString(), CNNNewsCreated.class);
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.title()).isEqualTo(request.title());
    verify(newsEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateDWNews() throws Exception {
    CreateDWNewsRequest request = new CreateDWNewsRequest("titel");

    MvcTestResult result = post(BASE_URL + "/dw", request);
    assertThat(result).hasStatus(HttpStatus.CREATED);

    DWNewsCreated response =
        jsonMapper.readValue(result.getResponse().getContentAsString(), DWNewsCreated.class);
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.titel()).isEqualTo(request.titel());
    verify(newsEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateRAINews() throws Exception {
    CreateRAINewsRequest request = new CreateRAINewsRequest("titolo");

    MvcTestResult result = post(BASE_URL + "/rai", request);
    assertThat(result).hasStatus(HttpStatus.CREATED);

    RAINewsCreated response =
        jsonMapper.readValue(result.getResponse().getContentAsString(), RAINewsCreated.class);
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.titolo()).isEqualTo(request.titolo());
    verify(newsEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateCNNNewsWithBlankTitle() throws Exception {
    CreateCNNNewsRequest request = new CreateCNNNewsRequest(" ");

    MvcTestResult result = post(BASE_URL + "/cnn", request);
    assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);

    verifyNoInteractions(newsEventEmitter);
  }

  @Test
  void testCreateDWNewsWithBlankTitel() throws Exception {
    CreateDWNewsRequest request = new CreateDWNewsRequest(" ");

    MvcTestResult result = post(BASE_URL + "/dw", request);
    assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);

    verifyNoInteractions(newsEventEmitter);
  }

  @Test
  void testCreateRAINewsWithBlankTitolo() throws Exception {
    CreateRAINewsRequest request = new CreateRAINewsRequest(" ");

    MvcTestResult result = post(BASE_URL + "/rai", request);
    assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);

    verifyNoInteractions(newsEventEmitter);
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

  private static final String BASE_URL = "/api/news";
}
