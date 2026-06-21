package com.employee.controller;

import com.employee.dto.EmployeeDto;
import com.employee.model.Employee;
import com.employee.security.JwtTokenProvider;
import com.employee.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "ADMIN")
    void createEmployee_AsAdmin_ShouldReturnCreated() throws Exception {
        EmployeeDto dto = new EmployeeDto();
        dto.setName("New");
        dto.setEmail("new@example.com");
        dto.setPassword("pass");
        dto.setRole("USER");

        Employee saved = new Employee("New", "new@example.com", "pass", "USER");
        saved.setId(1L);
        when(employeeService.createEmployee(any())).thenReturn(saved);

        mockMvc.perform(post("/api/employees")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("new@example.com"));
    }

    @Test
    @WithMockUser(roles = "USER")
    void createEmployee_AsUser_ShouldBeForbidden() throws Exception {
        EmployeeDto dto = new EmployeeDto();
        dto.setName("X");
        dto.setEmail("x@x.com");
        dto.setPassword("p");
        dto.setRole("USER");

        mockMvc.perform(post("/api/employees")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAllEmployees_ShouldReturnList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(new Employee("A", "a@a", "p", "USER")));
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }
}