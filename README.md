# Quarkus Snappy

[![Version](https://img.shields.io/maven-central/v/io.quarkiverse.snappy/quarkus-snappy?logo=apache-maven&style=flat-square)](https://search.maven.org/artifact/io.quarkiverse.snappy/quarkus-snappy)

Quarkus Snappy provides [Snappy](https://github.com/xerial/snappy-java) compression and decompression for Quarkus applications, bundling the native library so it also works in native executables without extra configuration.

## Installation

Add the extension to your project:

```xml
<dependency>
    <groupId>io.quarkiverse.snappy</groupId>
    <artifactId>quarkus-snappy</artifactId>
    <version>{project-version}</version>
</dependency>
```

## Compatibility

| Extension | Quarkus | Java | Branch |
|-----------|---------|------|--------|
| 0.3.x and later | 4.x | 21 | `main` |
| 0.2.x | 3.x (built against 3.40 LTS) | 17 | `3.x` |

## Usage

Once the extension is added, Snappy is automatically available in your application:

```java
import org.xerial.snappy.Snappy;

// Compress
byte[] compressed = Snappy.compress(data);

// Decompress
byte[] decompressed = Snappy.uncompress(compressed);
```

## When do you need it?

In JVM mode you do not: `snappy-java` loads its own native library. In a native executable Quarkus only wires it up for the Kafka client, behind `quarkus.kafka.snappy.enabled=true`. Use this extension when you call `Snappy` directly (or through another library) in a native executable, build native images in containers from a host with a different OS or libc, or need to extract the library outside a `noexec` temporary directory. If you only use Snappy through the Kafka client, the Kafka setting is enough. See the [documentation](https://docs.quarkiverse.io/quarkus-snappy/dev/) for details.

## Configuration

Snappy's own knobs are exposed as Quarkus configuration properties, honored in native executables as well:

```properties
# Disable the caching buffer pool used by the framed streams
quarkus.snappy.pool-disable=true

# Extract the bundled native library somewhere executable when /tmp is mounted noexec
quarkus.snappy.temp-dir=/var/tmp
```

## Documentation

Full documentation is available at <https://docs.quarkiverse.io/quarkus-snappy/dev/>.
