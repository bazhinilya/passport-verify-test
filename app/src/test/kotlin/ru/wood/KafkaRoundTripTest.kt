package ru.wood

import com.fasterxml.jackson.databind.ObjectMapper
import io.qameta.allure.Description
import io.qameta.allure.Step
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.serialization.StringDeserializer
import org.apache.kafka.common.serialization.StringSerializer
import org.awaitility.Awaitility
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import java.time.Duration
import java.util.UUID

/**
 * Kafka round-trip integration test.
 *
 * 1. Reads JSON payload from src/test/resources/messages/order-created.json.
 * 2. Publishes it to INPUT_TOPIC with a unique test key.
 * 3. Consumes from OUTPUT_TOPIC and verifies the processed payload matches.
 *
 * Environment variables (with defaults):
 *   KAFKA_BOOTSTRAP  – localhost:9092
 *   INPUT_TOPIC      – input-topic
 *   OUTPUT_TOPIC     – output-topic
 *
 * Note: without a running microservice that reads INPUT_TOPIC and writes
 * OUTPUT_TOPIC, the test will timeout in Awaitility — this is expected
 * negative-scenario behaviour. A full pass requires the processing service.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class KafkaRoundTripTest {

    private val objectMapper = ObjectMapper()

    private lateinit var bootstrapServers: String
    private lateinit var inputTopic: String
    private lateinit var outputTopic: String
    private lateinit var testKey: String
    private lateinit var payload: String

    @BeforeEach
    fun setUp() {
        bootstrapServers = System.getenv("KAFKA_BOOTSTRAP") ?: "localhost:9092"
        inputTopic = System.getenv("INPUT_TOPIC") ?: "input-topic"
        outputTopic = System.getenv("OUTPUT_TOPIC") ?: "output-topic"
        testKey = "test-${UUID.randomUUID()}"

        payload = javaClass.classLoader
            .getResourceAsStream("messages/order-created.json")
            .use { stream -> stream!!.readAllBytes().toString(Charsets.UTF_8) }

        objectMapper.readTree(payload)
    }

    @Test
    @DisplayName("Kafka round-trip: produce to input topic, consume from output topic")
    @Description("Verifies that a message produced to INPUT_TOPIC is consumed from OUTPUT_TOPIC with all fields intact")
    fun roundTrip() {
        val producer = createProducer()
        val consumer = createConsumer()

        consumer.subscribe(listOf(outputTopic))
        waitForAssignment(consumer)

        produceMessage(producer)
        verifyMessage(consumer)
    }

    @Step("Create Kafka producer with bootstrap servers: {bootstrapServers}")
    private fun createProducer(): KafkaProducer<String, String> {
        val props = java.util.Properties().apply {
            setProperty(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers)
            setProperty(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer::class.java.name)
            setProperty(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer::class.java.name)
        }
        return KafkaProducer<String, String>(props)
    }

    @Step("Create Kafka consumer for output topic: {outputTopic}")
    private fun createConsumer(): KafkaConsumer<String, String> {
        val props = java.util.Properties().apply {
            setProperty(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers)
            setProperty(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer::class.java.name)
            setProperty(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer::class.java.name)
            setProperty(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest")
            setProperty(ConsumerConfig.GROUP_ID_CONFIG, "kafka-roundtrip-${UUID.randomUUID()}")
        }
        return KafkaConsumer<String, String>(props)
    }

    @Step("Wait for consumer partition assignment")
    private fun waitForAssignment(consumer: KafkaConsumer<String, String>) {
        while (consumer.assignment().isEmpty()) {
            consumer.poll(Duration.ofMillis(500))
        }
    }

    @Step("Send message with key: {testKey} to topic: {inputTopic}")
    private fun produceMessage(producer: KafkaProducer<String, String>) {
        producer.send(ProducerRecord(inputTopic, testKey, payload)).get()
    }

    @Step("Verify message from output topic: {outputTopic}")
    private fun verifyMessage(consumer: KafkaConsumer<String, String>) {
        Awaitility.await()
            .atMost(Duration.ofSeconds(30))
            .pollInterval(Duration.ofMillis(500))
            .untilAsserted {
                val records = consumer.poll(Duration.ofMillis(2000))
                val found = records.iterator().asSequence<ConsumerRecord<String, String>>()
                    .filter { record -> record.key() == testKey }
                    .toList()

                assertNotNull(found.firstOrNull(), "No record with key $testKey found in $outputTopic")

                val responseNode = objectMapper.readTree(found.first().value())
                val expectedNode = objectMapper.readTree(payload)

                assertEquals(
                    expectedNode.get("orderId").asText(),
                    responseNode.get("orderId").asText(),
                    "orderId should match"
                )
                assertEquals(
                    expectedNode.get("customerName").asText(),
                    responseNode.get("customerName").asText(),
                    "customerName should match"
                )
                assertEquals(
                    expectedNode.get("amount").asDouble(),
                    responseNode.get("amount").asDouble(),
                    "amount should match"
                )
                assertEquals(
                    expectedNode.get("currency").asText(),
                    responseNode.get("currency").asText(),
                    "currency should match"
                )
            }
    }
}
