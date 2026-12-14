package io.quarkiverse.snappy.it.kafka;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.apache.kafka.common.compress.Compression;
import org.apache.kafka.common.record.RecordBatch;
import org.apache.kafka.common.utils.BufferSupplier;
import org.apache.kafka.common.utils.ByteBufferOutputStream;
import org.xerial.snappy.Snappy;

/**
 * Exercises both consumers of snappy-java in one application: the Kafka client's own snappy codec,
 * enabled by {@code quarkus.kafka.snappy.enabled}, and direct use of {@link Snappy}, which relies on
 * this extension.
 */
@Path("/kafka-snappy")
public class KafkaSnappyResource {

    private static final byte[] PAYLOAD = "kafka and quarkus-snappy share one library".repeat(50)
            .getBytes(StandardCharsets.UTF_8);

    @GET
    @Path("/kafka-codec")
    @Produces(MediaType.TEXT_PLAIN)
    public String kafkaCodecRoundTrip() throws IOException {
        Compression snappy = Compression.snappy().build();
        ByteBufferOutputStream buffer = new ByteBufferOutputStream(PAYLOAD.length);
        try (OutputStream out = snappy.wrapForOutput(buffer, RecordBatch.CURRENT_MAGIC_VALUE)) {
            out.write(PAYLOAD);
        }
        ByteBuffer compressed = buffer.buffer();
        compressed.flip();
        try (InputStream in = snappy.wrapForInput(compressed, RecordBatch.CURRENT_MAGIC_VALUE, BufferSupplier.NO_CACHING)) {
            return Arrays.equals(PAYLOAD, in.readAllBytes()) ? "ok" : "mismatch";
        }
    }

    @GET
    @Path("/direct")
    @Produces(MediaType.TEXT_PLAIN)
    public String directRoundTrip() throws IOException {
        byte[] restored = Snappy.uncompress(Snappy.compress(PAYLOAD));
        return Arrays.equals(PAYLOAD, restored) ? "ok" : "mismatch";
    }
}
