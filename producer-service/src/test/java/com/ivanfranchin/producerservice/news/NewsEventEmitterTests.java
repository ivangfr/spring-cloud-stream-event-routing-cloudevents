package com.ivanfranchin.producerservice.news;

import static com.ivanfranchin.producerservice.CloudEventAssertions.PARTITION_KEY;
import static com.ivanfranchin.producerservice.CloudEventAssertions.assertCloudEvent;
import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.producerservice.ProducerServiceApplication;
import com.ivanfranchin.producerservice.news.event.CNNNewsCreated;
import com.ivanfranchin.producerservice.news.event.DWNewsCreated;
import com.ivanfranchin.producerservice.news.event.NewsEvent;
import com.ivanfranchin.producerservice.news.event.RAINewsCreated;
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
class NewsEventEmitterTests {

  @Autowired private OutputDestination outputDestination;

  @Autowired private NewsEventEmitter newsEventEmitter;

  @Autowired private JsonMapper jsonMapper;

  @Test
  void testSendCNNNewsCreated() {
    CNNNewsCreated cnnNewsCreated = new CNNNewsCreated("id", "title");

    Message<NewsEvent> sentMessage = newsEventEmitter.send(cnnNewsCreated.id(), cnnNewsCreated);
    assertThat(sentMessage).isNotNull();
    assertThat(sentMessage.getPayload()).isEqualTo(cnnNewsCreated);
    assertThat(sentMessage.getHeaders().get(PARTITION_KEY)).isEqualTo("id");

    Message<byte[]> outputMessage = outputDestination.receive(0, BINDING_NAME);
    assertCloudEvent(outputMessage, CNNNewsCreated.class, "id");

    CNNNewsCreated payload = jsonMapper.readValue(outputMessage.getPayload(), CNNNewsCreated.class);
    assertThat(payload).isEqualTo(cnnNewsCreated);
  }

  @Test
  void testSendDWNewsCreated() {
    DWNewsCreated dwNewsCreated = new DWNewsCreated("id", "titel");

    Message<NewsEvent> sentMessage = newsEventEmitter.send(dwNewsCreated.id(), dwNewsCreated);
    assertThat(sentMessage).isNotNull();
    assertThat(sentMessage.getPayload()).isEqualTo(dwNewsCreated);
    assertThat(sentMessage.getHeaders().get(PARTITION_KEY)).isEqualTo("id");

    Message<byte[]> outputMessage = outputDestination.receive(0, BINDING_NAME);
    assertCloudEvent(outputMessage, DWNewsCreated.class, "id");

    DWNewsCreated payload = jsonMapper.readValue(outputMessage.getPayload(), DWNewsCreated.class);
    assertThat(payload).isEqualTo(dwNewsCreated);
  }

  @Test
  void testSendRAINewsCreated() {
    RAINewsCreated raiNewsCreated = new RAINewsCreated("id", "titolo");

    Message<NewsEvent> sentMessage = newsEventEmitter.send(raiNewsCreated.id(), raiNewsCreated);
    assertThat(sentMessage).isNotNull();
    assertThat(sentMessage.getPayload()).isEqualTo(raiNewsCreated);
    assertThat(sentMessage.getHeaders().get(PARTITION_KEY)).isEqualTo("id");

    Message<byte[]> outputMessage = outputDestination.receive(0, BINDING_NAME);
    assertCloudEvent(outputMessage, RAINewsCreated.class, "id");

    RAINewsCreated payload = jsonMapper.readValue(outputMessage.getPayload(), RAINewsCreated.class);
    assertThat(payload).isEqualTo(raiNewsCreated);
  }

  private static final String BINDING_NAME = "news.events";
}
