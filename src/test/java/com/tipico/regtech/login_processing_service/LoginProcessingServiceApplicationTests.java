package com.tipico.regtech.login_processing_service;

import com.tipico.regtech.login_processing_service.domain.RequestResult;
import com.tipico.regtech.login_processing_service.infra.kafka.consumer.CustomerLoginMessage;
import com.tipico.regtech.login_processing_service.domain.ClientType;
import com.tipico.regtech.login_processing_service.infra.jpa.LoginTrackingResultJpaRepository;


import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Properties;
import java.util.UUID;


import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import org.apache.kafka.common.serialization.StringDeserializer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;


@SpringBootTest
@Testcontainers
class LoginProcessingServiceApplicationTests {

	// Kafka Testcontainer
	static final KafkaContainer kafkaContainer =
			new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.5.0"));

	// Postgres Testcontainer
	static final PostgreSQLContainer<?> postgresContainer =
			new PostgreSQLContainer<>("postgres:16-alpine");

	// WireMock server for customer-tracking-service
	static final WireMockServer wireMockServer =
			new WireMockServer(WireMockConfiguration.options().dynamicPort());


	static {
		kafkaContainer.start();
		postgresContainer.start();
		wireMockServer.start();
	}

	@Autowired
	KafkaTemplate<String, CustomerLoginMessage> kafkaTemplate;

	@Autowired
	LoginTrackingResultJpaRepository loginTrackingResultJpaRepository;


	@DynamicPropertySource
	static void registerDynamicProperties(DynamicPropertyRegistry registry) {
		// Kafka bootstrap servers
		registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);

		// Datasource for Spring Data / JPA
		registry.add("spring.datasource.url", postgresContainer::getJdbcUrl);
		registry.add("spring.datasource.username", postgresContainer::getUsername);
		registry.add("spring.datasource.password", postgresContainer::getPassword);

		// Let Hibernate create/update schema automatically in the test DB
		registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");


		// Base URL for tracking service (will be used by RestTrackingClient)
		registry.add("app.tracking-service.base-url",
				() -> "http://localhost:" + wireMockServer.port());

	}

	@Test
	void contextLoadsWithContainers() {
		// If this test passes, it proves Kafka + Postgres + Spring context start correctly.
	}

	@Test
	void wireMockServerIsRunning() {
		assertTrue(wireMockServer.isRunning(), "WireMock server should be running in tests");
	}

	@Test
	void wireMockStubReturns200() throws Exception {
		// Arrange: define a stub for the tracking endpoint
		String customerId = "11111111-1111-1111-1111-111111111111";

		wireMockServer.stubFor(post(urlEqualTo("/v1/api/trackLogin/" + customerId))
				.willReturn(aResponse()
						.withStatus(200)));

		// Act: call WireMock using HttpClient
		HttpClient client = HttpClient.newHttpClient();
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("http://localhost:" + wireMockServer.port()
						+ "/v1/api/trackLogin/" + customerId))
				.POST(HttpRequest.BodyPublishers.noBody())
				.build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		// Assert
		assertTrue(response.statusCode() == 200, "Expected HTTP 200 from WireMock stub");
	}

	@Test
	void customerLoginEvent_happyPath_persistsResultInDb() throws Exception {
		// Arrange
		String customerId = "33333333-3333-3333-3333-333333333333";
		String messageId = "44444444-4444-4444-4444-444444444444";

		wireMockServer.stubFor(post(urlEqualTo("/v1/api/trackLogin/" + customerId))
				.willReturn(aResponse().withStatus(200)));

		CustomerLoginMessage message = new CustomerLoginMessage(
				UUID.fromString(messageId),
				UUID.fromString(customerId),
				"abhay",
				ClientType.WEB,
				Instant.now(),
				"127.0.0.1"
		);

		// Clean slate
		loginTrackingResultJpaRepository.deleteAll();

		// Act: send to Kafka
		kafkaTemplate.send("customer-login", message);

		// Give async processing some time
		Thread.sleep(3000);

		// Assert: DB has a row for this messageId with SUCCESSFUL result
		var all = loginTrackingResultJpaRepository.findAll();
		assertFalse(all.isEmpty(), "Expected at least one LoginTrackingResultEntity in DB");

		UUID expectedMessageId = UUID.fromString(messageId);
		UUID expectedCustomerId = UUID.fromString(customerId);

		var optionalEntity = all.stream()
				.filter(e -> expectedMessageId.equals(e.getMessageId()))
				.findFirst();

		assertTrue(optionalEntity.isPresent(), "Expected a row for messageId " + messageId);

		var entity = optionalEntity.get();

		// Check customerId
		assertEquals(expectedCustomerId, entity.getCustomerId(), "customerId should match");

		// Check requestResult is SUCCESSFUL
		RequestResult storedResult = entity.getRequestResult();
		assertNotNull(storedResult, "requestResult should not be null");
		assertEquals(RequestResult.SUCCESSFUL, storedResult,
				"requestResult should be SUCCESSFUL");
	}

	@Test
	void customerLoginEvent_whenTrackingFails_persistsUnsuccessfulResultInDb() throws Exception {
		// Arrange
		String customerId = "99999999-9999-9999-9999-999999999999";
		String messageId = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";

		// WireMock: always return 500 for this customerId
		wireMockServer.stubFor(post(urlEqualTo("/v1/api/trackLogin/" + customerId))
				.willReturn(aResponse().withStatus(500)));

		CustomerLoginMessage message = new CustomerLoginMessage(
				UUID.fromString(messageId),
				UUID.fromString(customerId),
				"mathur",
				ClientType.WEB,
				Instant.now(),
				"192.168.0.10"
		);

		// Clean slate
		loginTrackingResultJpaRepository.deleteAll();

		// Act: send to Kafka
		kafkaTemplate.send("customer-login", message);

		// Give async processing time (retries + writing to DB)
		Thread.sleep(4000);

		// Assert: DB has a row for this messageId with UNSUCCESSFUL result
		var all = loginTrackingResultJpaRepository.findAll();
		assertFalse(all.isEmpty(), "Expected at least one LoginTrackingResultEntity in DB");

		UUID expectedMessageId = UUID.fromString(messageId);

		var optionalEntity = all.stream()
				.filter(e -> expectedMessageId.equals(e.getMessageId()))
				.findFirst();

		assertTrue(optionalEntity.isPresent(), "Expected a row for messageId " + messageId);

		var entity = optionalEntity.get();

		// Check requestResult is UNSUCCESSFUL
		RequestResult storedResult = entity.getRequestResult();
		assertNotNull(storedResult, "requestResult should not be null");
		assertEquals(RequestResult.UNSUCCESSFUL, storedResult,
				"requestResult should be UNSUCCESSFUL when tracking fails");
	}

	@Test
	void customerLoginEvent_happyPath_emitsTrackingResultOnKafka() throws Exception {
		// Arrange
		String customerId = "55555555-5555-5555-5555-555555555555";
		String messageId = "66666666-6666-6666-6666-666666666666";

		// WireMock: tracking service returns 200 OK
		wireMockServer.stubFor(post(urlEqualTo("/v1/api/trackLogin/" + customerId))
				.willReturn(aResponse().withStatus(200)));

		CustomerLoginMessage message = new CustomerLoginMessage(
				UUID.fromString(messageId),
				UUID.fromString(customerId),
				"producer-test-user",
				ClientType.WEB,
				Instant.now(),
				"10.0.0.1"
		);

		// Optional: clean DB to avoid noise
		loginTrackingResultJpaRepository.deleteAll();

		// Act: send input message to customer-login topic
		kafkaTemplate.send("customer-login", message);

		// Assert: read the output event from Kafka for this messageId
		JsonNode event = readTrackingResultEventFromKafka(messageId);

		assertEquals(messageId, event.get("messageId").asText(), "messageId should match");
		assertEquals(customerId, event.get("customerId").asText(), "customerId should match");

		String requestResultText = event.get("requestResult").asText();
		assertTrue("SUCCESSFUL".equalsIgnoreCase(requestResultText),
				"requestResult should be SUCCESSFUL but was: " + requestResultText);
	}


	@AfterAll
	static void tearDown() {
		wireMockServer.stop();
	}

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	private JsonNode readTrackingResultEventFromKafka(String expectedMessageId) throws Exception {
		Properties props = new Properties();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers());
		props.put(ConsumerConfig.GROUP_ID_CONFIG, "test-output-consumer-group-" + expectedMessageId);
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
		props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");

		try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)) {
			consumer.subscribe(Collections.singletonList("login-tracking-result"));

			ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(8));
			assertFalse(records.isEmpty(), "Expected at least one message on 'login-tracking-result' topic");

			JsonNode matching = null;

			for (ConsumerRecord<String, String> record : records) {
				String value = record.value();
				if (value == null) {
					continue;
				}

				JsonNode root = OBJECT_MAPPER.readTree(value);
				JsonNode messageIdNode = root.get("messageId");

				if (messageIdNode != null && expectedMessageId.equals(messageIdNode.asText())) {
					matching = root;
					break;
				}
			}

			assertNotNull(matching, "Expected a Kafka record with messageId " + expectedMessageId
					+ " on 'login-tracking-result' topic");

			return matching;
		}
	}

}

