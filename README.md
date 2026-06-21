# 🧪 Employee Management Testing Suite

A comprehensive test portfolio for a Spring Boot REST API with JWT auth and RBAC.

## Testing Layers

| Layer | Technique |
|-------|-----------|
| Unit | JUnit 5 + Mockito |
| Repository | @DataJpaTest |
| Controller | @WebMvcTest + MockMvc |
| Integration | @SpringBootTest + Testcontainers |
| Security | @WithMockUser, JWT token testing |

