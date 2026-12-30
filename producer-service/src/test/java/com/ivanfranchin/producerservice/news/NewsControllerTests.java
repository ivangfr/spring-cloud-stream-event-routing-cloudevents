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
@WebFluxTest(NewsController.class)
class NewsControllerTests {

  @Autowired private WebTestClient webTestClient;

  @MockitoBean private NewsEventEmitter newsEventEmitter;

  @Test
  void testCreateCNNNews() {
    CreateCNNNewsRequest request = new CreateCNNNewsRequest("title");
    AtomicReference<CNNNewsCreated> responseRef = new AtomicReference<>();

    webTestClient
        .post()
        .uri(BASE_URL + "/cnn")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateCNNNewsRequest.class)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(CNNNewsCreated.class)
        .value(responseRef::set);

    CNNNewsCreated response = responseRef.get();
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.title()).isEqualTo(request.title());
    verify(newsEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateDWNews() {
    CreateDWNewsRequest request = new CreateDWNewsRequest("titel");
    AtomicReference<DWNewsCreated> responseRef = new AtomicReference<>();

    webTestClient
        .post()
        .uri(BASE_URL + "/dw")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateDWNewsRequest.class)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(DWNewsCreated.class)
        .value(responseRef::set);

    DWNewsCreated response = responseRef.get();
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.titel()).isEqualTo(request.titel());
    verify(newsEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateRAINews() {
    CreateRAINewsRequest request = new CreateRAINewsRequest("titolo");
    AtomicReference<RAINewsCreated> responseRef = new AtomicReference<>();

    webTestClient
        .post()
        .uri(BASE_URL + "/rai")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateRAINewsRequest.class)
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody(RAINewsCreated.class)
        .value(responseRef::set);

    RAINewsCreated response = responseRef.get();
    assertThat(response).isNotNull();
    assertThat(response.id()).isNotBlank();
    assertThat(response.titolo()).isEqualTo(request.titolo());
    verify(newsEventEmitter).send(response.id(), response);
  }

  @Test
  void testCreateCNNNewsWithBlankTitle() {
    CreateCNNNewsRequest request = new CreateCNNNewsRequest(" ");

    webTestClient
        .post()
        .uri(BASE_URL + "/cnn")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateCNNNewsRequest.class)
        .exchange()
        .expectStatus()
        .isBadRequest();

    verifyNoInteractions(newsEventEmitter);
  }

  @Test
  void testCreateDWNewsWithBlankTitel() {
    CreateDWNewsRequest request = new CreateDWNewsRequest(" ");

    webTestClient
        .post()
        .uri(BASE_URL + "/dw")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateDWNewsRequest.class)
        .exchange()
        .expectStatus()
        .isBadRequest();

    verifyNoInteractions(newsEventEmitter);
  }

  @Test
  void testCreateRAINewsWithBlankTitolo() {
    CreateRAINewsRequest request = new CreateRAINewsRequest(" ");

    webTestClient
        .post()
        .uri(BASE_URL + "/rai")
        .accept(MediaType.APPLICATION_JSON)
        .body(Mono.just(request), CreateRAINewsRequest.class)
        .exchange()
        .expectStatus()
        .isBadRequest();

    verifyNoInteractions(newsEventEmitter);
  }

  private static final String BASE_URL = "/api/news";
}
