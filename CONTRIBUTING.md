# Contributing to PulseQueue

## Development Setup

1. Fork the repository
2. Clone your fork: `git clone https://github.com/yourusername/pulsequeue.git`
3. Create a feature branch: `git checkout -b feature/your-feature-name`
4. Make your changes
5. Run tests: `mvn test`
6. Commit with clear messages: `git commit -m "Add feature X"`
7. Push to your fork: `git push origin feature/your-feature-name`
8. Create a Pull Request

## Code Style

- Follow Java naming conventions
- Use Lombok for boilerplate reduction
- Write meaningful variable and method names
- Add JavaDoc for public APIs
- Keep methods focused and small
- Use Spring Boot best practices

## Testing

- Write unit tests for business logic
- Use Mockito for mocking dependencies
- Aim for >80% code coverage
- Add integration tests for critical flows
- Test failure scenarios

## Commit Messages

Format: `[Component] Brief description`

Examples:
- `[Job Service] Add idempotency key validation`
- `[Worker] Implement exponential backoff retry`
- `[AI] Improve failure classification accuracy`
- `[Docs] Update architecture diagram`

## Pull Request Guidelines

- Keep PRs focused on a single feature/fix
- Update documentation if needed
- Add tests for new functionality
- Ensure all tests pass
- Update CHANGELOG.md

## Areas for Contribution

### High Priority
- Add Resilience4j circuit breakers
- Implement distributed tracing (OpenTelemetry)
- Add comprehensive integration tests
- Improve AI classification with ML models
- Add Kubernetes deployment manifests

### Medium Priority
- Add job priority support
- Implement job dependencies (DAG)
- Add webhook notifications
- Improve observability dashboards
- Add rate limiting per user tier

### Low Priority
- Add GraphQL API
- Implement job templates
- Add job scheduling UI
- Support multiple queue backends
- Add job result caching

## Questions?

Open an issue for discussion before starting major changes.
