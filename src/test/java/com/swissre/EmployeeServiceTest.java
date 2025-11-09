package com.swissre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link EmployeeService}.
 * Tests the core functionality of employee analysis including:
 * - Reporting chain length analysis
 * - Overpaid employee detection
 * - Underpaid employee detection
 */
class EmployeeServiceTest {

    private static List<Employee> employees;
    private static EmployeeService service;

    /**
     * Sets up the test environment by loading test data and initializing the service.
     * This method runs once before all test methods.
     */
    @BeforeAll
    static void setup() {
        employees = CsvUtility.readEmployees("employees.csv");
        service = new EmployeeService();
    }

    /**
     * Tests the identification of employees with long reporting chains.
     * Verifies that employees with more than 4 levels in their reporting chain
     * are correctly identified.
     */
    @Test
    @DisplayName("test Long Reporting Chain")
    void testGetEmplyeesWithLongReportingChain_ifChainIsLongerThan4_shouldBeListed() {
        // Act
        var result = service.getEmployeesWithLongReporitingChain(employees);
        var ids = extractEmployeeIds(result);
        // Assert
        assertEquals(1, ids.size(), "Only one employee should have long chain");
        assertTrue(ids.contains(6L), "Frank (id=6) should be the one");
    }

    /**
     * Tests the identification of overpaid employees.
     * Verifies that employees whose salary is more than 150% of their subordinates'
     * average salary are correctly identified.
     */
    @Test
    @DisplayName("test Overpaid Employees")
    void testGetOverpaidEmployees_ifAnEmployeeIsOverpayed_shouldBeListed() {
        // Act
        var result = service.getOverpaidEmployees(employees);
        var ids = extractEmployeeIds(result);
        // Assert
        var expected = Set.of(1L, 2L, 7L);
        assertEquals(expected, Set.copyOf(ids), "Overpaid employees should match expected IDs");
    }

    /**
     * Tests the identification of underpaid employees.
     * Verifies that employees whose salary is less than 120% of their subordinates'
     * average salary are correctly identified.
     */
    @Test
    @DisplayName("test Underpaid Employees")
    void testGetUnderpaidEmployees_ifAnEmployeeIsUnderpayed_shouldBeListed() {
        // Act
        var result = service.getUnderpaidEmployees(employees);
        var ids = extractEmployeeIds(result);
        // Assert
        var expected = Set.of(3L, 4L, 5L, 10L);
        assertEquals(expected, Set.copyOf(ids), "Underpaid employees should match expected IDs");
    }

    // ----------------------------------------------------------------
    // Helper: extract employee.id() from private record return types
    // ----------------------------------------------------------------
    /**
     * Helper method to extract a list of employee IDs from a list of record objects.
     *
     * @param results List of record objects containing employee information
     * @return List of employee IDs
     */
    private static List<Long> extractEmployeeIds(List<?> results) {
        return results.stream()
            .map(EmployeeServiceTest::extractEmployeeId)
            .toList()
        ;
    }

    /**
     * Extracts the employee ID from a record object using reflection.
     * This method handles the private record types returned by EmployeeService methods.
     *
     * @param recordInstance The record object containing employee information
     * @return The employee's ID
     * @throws RuntimeException if reflection operations fail
     */
    private static Long extractEmployeeId(Object recordInstance) {
        try {
            var employeeMethod = recordInstance.getClass().getDeclaredMethod("employee");
            employeeMethod.setAccessible(true);
            var employeeObj = employeeMethod.invoke(recordInstance);

            var idMethod = employeeObj.getClass().getDeclaredMethod("id");
            return (Long) idMethod.invoke(employeeObj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to extract employee ID via reflection", e);
        }
    }
}
