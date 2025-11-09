package com.swissre;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link CsvUtility}.
 * Tests the functionality of reading and parsing employee data from CSV files.
 */
class CsvUtilityTest {

    /**
     * Tests that the CSV file is correctly parsed and all employee data is properly loaded.
     * Verifies:
     * - All employees are loaded
     * - CEO status is correctly determined
     * - Employee attributes (name, salary, manager) are properly set
     * - Manager relationships are correctly established
     */
    @Test
    @DisplayName("test CSV parsing")
    void testReadEmployees_whenParsingCsv_allEntriesShouldBeReadWithCorrectOrder() {
        // Act
        var employees = CsvUtility.readEmployees("employees.csv");
        // Assert
        assertEquals(12, employees.size(), "Should load all 12 employees");

        var alice = employees.get(0);
        var bob = employees.get(1);

        assertTrue(alice.isCeo(), "Alice should be CEO (no managerId)");
        assertEquals(alice.lastName(), "CEO", "Alice's last name should be CEO");
        assertEquals(alice.salary(), new BigDecimal(1_000_000), "Alice's salary should be 1 million");
        assertFalse(bob.isCeo(), "Bob should not be CEO");
        assertTrue(bob.managerId().isPresent(), "Bob should have a managerId");
        assertEquals(1L, bob.managerId().get(), "Bob's managerId should be 1 (Alice)");
    }
}
