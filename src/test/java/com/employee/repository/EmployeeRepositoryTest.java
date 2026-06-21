package com.employee.repository;

import com.employee.model.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @Test
    void findByEmail_ShouldReturnEmployee() {
        Employee emp = repository.save(new Employee("Test", "test@example.com", "pass", "USER"));
        Optional<Employee> found = repository.findByEmail("test@example.com");
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test");
    }

    @Test
    void existsByEmail_ShouldReturnTrueForExisting() {
        repository.save(new Employee("Test", "test@example.com", "pass", "USER"));
        assertThat(repository.existsByEmail("test@example.com")).isTrue();
    }
}