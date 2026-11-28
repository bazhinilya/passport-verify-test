# Passport Verify Test

End-to-end integration test that verifies message flow through Kafka: produce to an input topic, consume from an output topic, and validate the processed payload.

## Tech Stack

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-purple.svg)](https://kotlinlang.org)
[![JDK](https://img.shields.io/badge/JDK-25-orange.svg)](https://jdk.java.net/25)
[![Kafka](https://img.shields.io/badge/Kafka-Client-brightgreen.svg)](https://kafka.apache.org)
[![JUnit 5](https://img.shields.io/badge/JUnit_5-6.0.1-red.svg)](https://junit.org/junit5/)
[![Allure](https://img.shields.io/badge/Allure-Report-blueviolet.svg)](https://docs.allure.io)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)

## Requirements

- **JDK 25**
- **Kafka** running and accessible (local or remote)

## Running the Test

```bash
./gradlew test
```

## Allure Report

Generate the Allure report after running tests:

```bash
./gradlew test
allure serve app/build/results/allure-results
```

Requires: [Allure CLI](https://docs.allure.io/en/docs/setup.html#command-line-interface)

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `KAFKA_BOOTSTRAP` | `localhost:9092` | Kafka bootstrap servers |
| `INPUT_TOPIC` | `input-topic` | Name of the input topic |
| `OUTPUT_TOPIC` | `output-topic` | Name of the output topic |

Example with custom values:

```bash
KAFKA_BOOTSTRAP=kafka-prod.internal:9092 \
INPUT_TOPIC=orders.in \
OUTPUT_TOPIC=orders.out \
./gradlew test
```

## Note

This test produces a message to `INPUT_TOPIC` and waits for the processed result in `OUTPUT_TOPIC`. Without a running service that reads from `INPUT_TOPIC` and writes to `OUTPUT_TOPIC`, the test will timeout in Awaitility (30s) — this is expected negative-scenario behaviour.

## Security

If you discover a security vulnerability, please see [SECURITY.md](SECURITY.md) for responsible disclosure guidelines.

## Contributing

Contributions are welcome! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines on how to get started.

## License

This project is licensed under the [GNU General Public License v3.0](LICENSE).
