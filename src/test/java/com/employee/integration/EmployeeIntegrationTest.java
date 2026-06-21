package com.employee.integration;

import com.employee.config.TestcontainersConfig;
import com.employee.dto.EmployeeDto;
import com.employee.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = TestcontainersConfig.Initializer.class)
class EmployeeIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private RestTemplate restTemplate;
    private String baseUrl;
    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        baseUrl = "http://localhost:" + port + "/api/employees";
        adminToken = jwtTokenProvider.createToken("admin@example.com", List.of("ROLE_ADMIN"));
        userToken = jwtTokenProvider.createToken("user@example.com", List.of("ROLE_USER"));
    }

    @Test
    void adminCanCreateAndGetEmployee() {
        EmployeeDto dto = new EmployeeDto();
        dto.setName("IntegrationTest");
        dto.setEmail("integration@example.com");
        dto.setPassword("secret");
        dto.setRole("USER");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(adminToken);
        HttpEntity<EmployeeDto> request = new HttpEntity<>(dto, headers);

        ResponseEntity<String> createResponse = restTemplate.exchange(baseUrl, HttpMethod.POST, request, String.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<String> getAll = restTemplate.exchange(baseUrl, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        assertThat(getAll.getStatusCode()).isOk();
        assertThat(getAll.getBody()).contains("integration@example.com");
    }

    @Test
    void userCannotCreateEmployee() {
        EmployeeDto dto = new EmployeeDto();
        dto.setName("No");
        dto.setEmail("no@example.com");
        dto.setPassword("p");
        dto.setRole("USER");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(userToken);
        HttpEntity<EmployeeDto> request = new HttpEntity<>(dto, headers);

        ResponseEntity<String> response = restTemplate.exchange(baseUrl, HttpMethod.POST, request, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }
}