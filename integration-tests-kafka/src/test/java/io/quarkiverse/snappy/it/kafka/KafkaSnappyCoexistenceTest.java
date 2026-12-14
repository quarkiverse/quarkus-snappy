package io.quarkiverse.snappy.it.kafka;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

/**
 * Core's Kafka client and this extension each load {@code libsnappyjava} on their own. Both are
 * active here, so this guards against one loader breaking the other in the same application, in JVM
 * and native mode.
 */
@QuarkusTest
public class KafkaSnappyCoexistenceTest {

    @Test
    public void kafkaCodecWorksNextToTheExtension() {
        given().when().get("/kafka-snappy/kafka-codec").then().statusCode(200).body(is("ok"));
    }

    @Test
    public void directSnappyWorksNextToKafka() {
        given().when().get("/kafka-snappy/direct").then().statusCode(200).body(is("ok"));
    }
}
