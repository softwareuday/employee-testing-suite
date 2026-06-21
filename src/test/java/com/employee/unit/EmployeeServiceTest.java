package com.employee.unit;

import com.employee.dto.EmployeeDto;
import com.employee.model.Employee;
import com.employee.repository.EmployeeRepository;
import com.employee.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeService service;

    private EmployeeDto validDto;
    private Employee employee;

    @BeforeEach
    void setUp() {
        validDto = new EmployeeDto();
        validDto.setName("John");
        validDto.setEmail("john@example.com");
        validDto.setPassword("pass");
        validDto.setRole("USER");

        employee = new Employee("John", "john@example.com", "pass", "USER");
        employee.setId(1L);
    }

    @Test
    void createEmployee_ShouldReturnSavedEmployee() {
        when(repository.existsByEmail(validDto.getEmail())).thenReturn(false);
        when(repository.save(any(Employee.class))).thenReturn(employee);

        Employee created = service.createEmployee(validDto);
        assertThat(created).isNotNull();
        assertThat(created.getEmail()).isEqualTo(validDto.getEmail());
        verify(repository, times(1)).save(any(Employee.class));
    }

    @Test
    void createEmployee_ShouldThrowWhenEmailExists() {
        when(repository.existsByEmail(validDto.getEmail())).thenReturn(true);
        assertThatThrownBy(() -> service.createEmployee(validDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email already exists");
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        Employee found = service.getEmployeeById(1L);
        assertThat(found).isEqualTo(employee);
    }

    @Test
    void getEmployeeById_ShouldThrowWhenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getEmployeeById(99L))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void updateEmployee_ShouldUpdateAndReturn() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        when(repository.save(any(Employee.class))).thenReturn(employee);
        EmployeeDto updateDto = new EmployeeDto();
        updateDto.setName("Johnny");
        updateDto.setEmail("johnny@example.com");
        updateDto.setPassword("newpass");
        updateDto.setRole("ADMIN");
        Employee updated = service.updateEmployee(1L, updateDto);
        assertThat(updated.getName()).isEqualTo("Johnny");
        verify(repository).save(any(Employee.class));
    }

    @Test
    void deleteEmployee_ShouldCallRepositoryDelete() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        service.deleteEmployee(1L);
        verify(repository).delete(employee);
    }
}