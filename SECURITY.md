# Security Policy

## ⚠️ Important Security Notice

**This project is designed for educational and demonstration purposes.** Before deploying to production, you MUST implement additional security measures.

## Default Credentials

### Development Environment
The project ships with default credentials for **local development only**:

- **Database**: `pulsequeue` / `pulsequeue123`
- **JWT Secret**: `dev-secret-key-for-local-testing-only`

### ⚠️ NEVER use these defaults in production!

## Pre-Production Security Checklist

### 1. Secrets Management
- [ ] Generate strong JWT secret: `openssl rand -base64 32`
- [ ] Use strong database passwords (16+ characters, mixed case, numbers, symbols)
- [ ] Store secrets in environment variables or secret management service (AWS Secrets Manager, HashiCorp Vault)
- [ ] Never commit `.env` file to version control
- [ ] Rotate secrets regularly

### 2. Network Security
- [ ] Enable TLS/SSL for all service communication
- [ ] Use private networks for inter-service communication
- [ ] Configure firewall rules (only expose API Gateway publicly)
- [ ] Enable Redis authentication: `requirepass your-strong-password`
- [ ] Enable Kafka SASL/SSL authentication
- [ ] Use PostgreSQL SSL connections

### 3. Authentication & Authorization
- [ ] Implement token refresh mechanism
- [ ] Add token revocation/blacklisting
- [ ] Implement account lockout after failed login attempts
- [ ] Add multi-factor authentication (MFA)
- [ ] Implement API key rotation
- [ ] Add IP whitelisting for admin endpoints

### 4. API Security
- [ ] Implement request signing
- [ ] Add CORS configuration
- [ ] Enable CSRF protection where applicable
- [ ] Implement request size limits
- [ ] Add input sanitization
- [ ] Implement SQL injection prevention (already using JPA, but verify)
- [ ] Add XSS protection headers

### 5. Data Protection
- [ ] Encrypt sensitive data at rest
- [ ] Encrypt data in transit (TLS)
- [ ] Implement data retention policies
- [ ] Add audit logging for sensitive operations
- [ ] Implement PII data masking in logs
- [ ] Enable database encryption

### 6. Infrastructure Security
- [ ] Use managed services (RDS, ElastiCache, MSK) with security groups
- [ ] Enable VPC isolation
- [ ] Implement least privilege IAM roles
- [ ] Enable CloudWatch/monitoring alerts
- [ ] Set up automated security scanning
- [ ] Implement DDoS protection (CloudFlare, AWS Shield)
- [ ] Regular security patches and updates

### 7. Application Security
- [ ] Add rate limiting per user (currently per IP)
- [ ] Implement circuit breakers (Resilience4j)
- [ ] Add request validation
- [ ] Implement secure headers (HSTS, CSP, X-Frame-Options)
- [ ] Remove debug endpoints in production
- [ ] Disable Swagger UI in production (or add authentication)
- [ ] Remove stack traces from error responses

### 8. Monitoring & Incident Response
- [ ] Set up security monitoring and alerting
- [ ] Implement intrusion detection
- [ ] Create incident response plan
- [ ] Set up log aggregation and analysis
- [ ] Enable audit trails
- [ ] Regular security audits

## Known Security Limitations

### Current Implementation
1. **No TLS/SSL**: All communication is unencrypted
2. **Basic JWT**: No refresh tokens or revocation
3. **Simple Rate Limiting**: IP-based only, can be bypassed
4. **No Request Signing**: API requests are not signed
5. **Swagger Exposed**: API documentation publicly accessible
6. **No Input Sanitization**: Basic validation only
7. **Stack Traces in Errors**: Detailed errors exposed to clients
8. **No Audit Logging**: Limited tracking of sensitive operations

### Acceptable for:
- ✅ Local development
- ✅ Demos and interviews
- ✅ Learning and education
- ✅ Proof of concept

### NOT acceptable for:
- ❌ Production deployment
- ❌ Handling sensitive data
- ❌ Public-facing services
- ❌ Compliance-required environments (HIPAA, PCI-DSS, SOC 2)

## Reporting Security Issues

If you discover a security vulnerability, please:

1. **DO NOT** open a public issue
2. Email the maintainer directly (if this were a real project)
3. Provide detailed information about the vulnerability
4. Allow reasonable time for a fix before public disclosure

## Security Best Practices for Users

### Local Development
```bash
# 1. Copy environment template
cp .env.example .env

# 2. Generate secure JWT secret
openssl rand -base64 32

# 3. Update .env with generated secret
# Edit .env and replace JWT_SECRET value

# 4. Never commit .env file
git status  # Verify .env is gitignored
```

### Production Deployment
```bash
# Use environment variables from secure source
export JWT_SECRET=$(aws secretsmanager get-secret-value --secret-id jwt-secret --query SecretString --output text)
export POSTGRES_PASSWORD=$(aws secretsmanager get-secret-value --secret-id db-password --query SecretString --output text)

# Deploy with secrets from environment
docker-compose up -d
```

## Security Resources

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [Docker Security Best Practices](https://docs.docker.com/engine/security/)
- [Kubernetes Security](https://kubernetes.io/docs/concepts/security/)

## Compliance Considerations

This project does NOT include:
- GDPR compliance features (data portability, right to be forgotten)
- HIPAA compliance (encryption, audit trails, BAA)
- PCI-DSS compliance (card data handling)
- SOC 2 compliance (security controls, audit logs)

Implement these based on your specific requirements.

## License

This security policy is part of the PulseQueue project and is provided "as is" without warranty of any kind.
