package com.swissre;

import static java.lang.Long.parseLong;
import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Utility class for reading employee data from CSV files.
 * Provides functionality to parse CSV data and convert it into Employee objects.
 */
public class CsvUtility {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private CsvUtility() {}

    private static final String COMMA_DELIMITER = ",";

    /**
     * Reads employee data from a CSV file in the resources folder.
     *
     * @param path The path to the CSV file relative to the resources folder
     * @return A list of Employee objects parsed from the CSV file
     * @throws RuntimeException if there is an error reading or parsing the file
     */
    public static List<Employee> readEmployees(String path) {
            var in = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);

            try (BufferedReader br = new BufferedReader(new InputStreamReader(in, UTF_8))) {

                return br.lines()
                .skip(1)
                .map(line -> line.split(COMMA_DELIMITER, 5))
                .map(CsvUtility::mapToEmployee)
                .toList()
            ;

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    /**
     * Maps an array of CSV values to an Employee object.
     *
     * @param values Array of strings containing employee data in the order:
     *               [id, firstName, lastName, salary, managerId]
     * @return An Employee object populated with the CSV data
     */
    private static Employee mapToEmployee(String[] values) {

        var id = parseLong(values[0]);
        var firstName = values[1];
        var lastName = values[2];
        var salary = new BigDecimal(values[3]);
        var managerIdString = values[4];
        var managerId = managerIdString.isBlank()
            ? Optional.<Long>empty()
            : Optional.of(parseLong(managerIdString))
        ;
        return new Employee(id, firstName, lastName, salary, managerId);
    }
}