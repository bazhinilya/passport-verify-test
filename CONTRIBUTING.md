# Contributing to Passport Verify Test

Thank you for your interest in contributing to Passport Verify Test! This document provides guidelines and instructions for contributing.

## Getting Started

1. Fork the repository
2. Clone your fork:
   ```bash
   git clone https://github.com/bazhinilya/passport-verify-test.git
   ```
3. Create a new branch:
   ```bash
   git checkout -b feature/your-feature-name
   ```

## Development Setup

1. Ensure you have **JDK 25** installed
2. Ensure you have **Kafka** running (local or remote)
3. Run the tests:
   ```bash
   ./gradlew test
   ```

## Code Style

- Follow Kotlin coding conventions (see [Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html))
- Use meaningful commit messages in present tense (e.g., "Add Kafka producer config")
- Keep pull requests focused on a single concern

## Pull Request Process

1. Update the README.md with details of changes if applicable
2. Update the .env.example if you change environment variables
3. Ensure all tests pass:
   ```bash
   ./gradlew test
   ```
4. Create a Pull Request with a clear description of the changes

## Reporting Issues

- Use the GitHub Issues tracker to report bugs
- Include steps to reproduce the issue
- Include your environment details (OS, JDK version, Kafka version)

## Code of Conduct

- Be respectful and inclusive
- Accept constructive criticism
- Focus on what is best for the community
