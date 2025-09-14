package com.example.unitTesting;

import com.example.unitTesting.entity.Employee;
import com.example.unitTesting.repository.EmployeeRepository;
import com.example.unitTesting.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

	@Mock
	private EmployeeRepository repository;

	@InjectMocks
	private EmployeeServiceImpl service;

	private Employee employee;

	@BeforeEach
	void setUp() {
		employee = new Employee(1L, "John Doe", "IT", 5000.0);
	}

	@Test
	void createEmployee_validInput_success() {
		when(repository.save(employee)).thenReturn(employee);

		Employee saved = service.createEmployee(employee);

		assertNotNull(saved);
		assertEquals("John Doe", saved.getName());
		verify(repository, times(1)).save(employee);
	}

	@Test
	void createEmployee_nullName_throwsException() {
		employee.setName(null);

		assertThrows(IllegalArgumentException.class, () -> service.createEmployee(employee));
		verify(repository, never()).save(any());
	}

	@Test
	void getEmployeeById_validId_success() {
		when(repository.findById(1L)).thenReturn(Optional.of(employee));

		Employee found = service.getEmployeeById(1L);

		assertNotNull(found);
		assertEquals("John Doe", found.getName());
		verify(repository, times(1)).findById(1L);
	}

	@Test
	void getEmployeeById_invalidId_throwsException() {
		when(repository.findById(2L)).thenReturn(Optional.empty());

		assertThrows(NoSuchElementException.class, () -> service.getEmployeeById(2L));
	}

	@Test
	void updateEmployee_validId_success() {
		Employee updated = new Employee(1L, "Jane Smith", "HR", 6000.0);

		when(repository.findById(1L)).thenReturn(Optional.of(employee));
		when(repository.save(any(Employee.class))).thenReturn(updated);

		Employee result = service.updateEmployee(1L, updated);

		assertEquals("Jane Smith", result.getName());
		assertEquals("HR", result.getDepartment());
		assertEquals(6000.0, result.getSalary());
		verify(repository, times(1)).save(any(Employee.class));
	}

	@Test
	void updateEmployee_invalidId_throwsException() {
		Employee updated = new Employee(2L, "Jane Smith", "HR", 6000.0);

		when(repository.findById(2L)).thenReturn(Optional.empty());

		assertThrows(NoSuchElementException.class, () -> service.updateEmployee(2L, updated));
		verify(repository, never()).save(any());
	}

	@Test
	void deleteEmployee_validId_success() {
		when(repository.existsById(1L)).thenReturn(true);
		doNothing().when(repository).deleteById(1L);

		service.deleteEmployee(1L);

		verify(repository, times(1)).deleteById(1L);
	}

	@Test
	void deleteEmployee_invalidId_throwsException() {
		when(repository.existsById(2L)).thenReturn(false);

		assertThrows(NoSuchElementException.class, () -> service.deleteEmployee(2L));
		verify(repository, never()).deleteById(anyLong());
	}
}
