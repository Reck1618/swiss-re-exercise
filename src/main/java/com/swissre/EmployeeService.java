package com.swissre;

import static java.math.RoundingMode.HALF_UP;
import static java.util.Collections.emptyList;

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service class for analyzing employee data and organizational structure.
 * Provides functionality to:
 * - Identify employees with long reporting chains
 * - Find underpaid employees relative to their subordinates
 * - Find overpaid employees relative to their subordinates
 */
public class EmployeeService {

    /**
     * Record that pairs an employee with the length of their reporting chain.
     */
    private static record ReportingChainLength(Employee employee, int reportingChainLength) {}


    /**
     * Record that pairs an employee with their list of direct subordinates.
     */
    private static record Subordinates(Employee employee, List<Employee> subordinates) {}

    /**
     * Record that pairs an employee with their manager.
     */
    private static record Manager(Employee employee, Employee manager) {}

    /**
     * Record that pairs an employee with their salary difference from the average of their subordinates.
     */
    private static record SalaryDifference(Employee employee, BigDecimal salaryDifference) {}

    private enum SalaryCriteria {
        OVERPAID(OVERPAID_COMPENSATION_FACTOR),
        UNDERPAID(UNDERPAID_COMPENSATION_FACTOR),
        ;

        final BigDecimal compensationFactor;

        SalaryCriteria(BigDecimal compensationFactor) {
            this.compensationFactor = compensationFactor;
        }
    }

    private static final BigDecimal OVERPAID_COMPENSATION_FACTOR = new BigDecimal("1.50"); // 50% over average

    private static final BigDecimal UNDERPAID_COMPENSATION_FACTOR = new BigDecimal("1.20"); // 20% over average

    private static final int LONG_LINE_MIN_DEPTH = 5;

    /**
     * Identifies employees who are underpaid relative to their subordinates.
     * An employee is considered underpaid if their salary is less than 120% of the average
     * salary of their direct subordinates.
     *
     * @param employees List of all employees in the organization
     * @return List of underpaid employees and their salary differences
     */
    public List<SalaryDifference> getUnderpaidEmployees(List<Employee> employees) {
        return getEmployeesWithSalaryCriteria(employees, SalaryCriteria.UNDERPAID);
    }

    /**
     * Identifies employees who are overpaid relative to their subordinates.
     * An employee is considered overpaid if their salary is more than 150% of the average
     * salary of their direct subordinates.
     *
     * @param employees List of all employees in the organization
     * @return List of overpaid employees and their salary differences
     */
    public List<SalaryDifference> getOverpaidEmployees(List<Employee> employees) {
        return getEmployeesWithSalaryCriteria(employees, SalaryCriteria.OVERPAID);
    }

    /**
     * Identifies employees who are part of a long reporting chain.
     * A reporting chain is considered long if it has 5 or more levels between
     * the employee and the CEO.
     *
     * @param employees List of all employees in the organization
     * @return List of employees with their reporting chain lengths that meet the criteria
     */
    public List<ReportingChainLength> getEmployeesWithLongReporitingChain(List<Employee> employees) {
        var heirarchyDepthMap = buildHeirarchyDepthMap(employees);

        return employees.stream()
            .map(employee -> new ReportingChainLength(employee, heirarchyDepthMap.get(employee.id())))
            .filter(empWithDepth -> empWithDepth.reportingChainLength() >= LONG_LINE_MIN_DEPTH)
            .toList()
        ;
    }

    /**
     * Helper method to find employees based on salary criteria relative to their subordinates.
     *
     * @param employees List of all employees
     * @param criteria The salary criteria to apply (OVERPAID or UNDERPAID)
     * @return List of employees meeting the specified salary criteria
     */
    private List<SalaryDifference> getEmployeesWithSalaryCriteria(List<Employee> employees, SalaryCriteria criteria) {
        var subordinateMap = buildSubordinateMap(employees);

        return employees.stream()
            .<SalaryDifference>mapMulti((employee, consumer) -> {
                var subordinates = subordinateMap.getOrDefault(employee.id(), emptyList());

                if (subordinates.isEmpty()) return;

                var averageSubordinateSalary = getAverageSalary(subordinates);
                var threshold = averageSubordinateSalary.multiply(criteria.compensationFactor);
                var salary = employee.salary();

                var qualified = switch (criteria) {
                    case UNDERPAID -> salary.compareTo(threshold) < 0;
                    case OVERPAID -> salary.compareTo(threshold) > 0;
                };

                if (qualified) {
                    consumer.accept(new SalaryDifference(employee, salary.subtract(averageSubordinateSalary)));
                }

            }).toList()
        ;
    }

    /**
     * Calculates the average salary of a list of employees.
     *
     * @param employees List of employees to calculate average salary for
     * @return The average salary rounded to 2 decimal places, or zero if the list is empty
     */
    private BigDecimal getAverageSalary(List<Employee> employees) {
        if (employees.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return employees.stream()
            .map(Employee::salary)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(employees.size()), 2, HALF_UP)
        ;
    }


    /**
     * Builds a map of employee IDs to their depth in the organizational hierarchy.
     * Uses breadth-first search starting from the CEO(s) to calculate depths.
     *
     * @param employees List of all employees
     * @return Map of employee IDs to their hierarchy depth (0 for CEO)
     */
    private Map<Long, Integer> buildHeirarchyDepthMap(List<Employee> employees) {

        var subordinateMap = buildSubordinateMap(employees);
        var heirarchyDepthMap = new HashMap<Long, Integer>();
        var queue = new ArrayDeque<Employee>();
        var ceos = getCeos(employees);

        ceos.forEach(ceo -> {
            heirarchyDepthMap.put(ceo.id(), 0);
            queue.offer(ceo);
        });

        while (!queue.isEmpty()) {
            var manager = queue.poll();
            var managerDepth = heirarchyDepthMap.getOrDefault(manager.id(), 0);
            var subordinates = subordinateMap.getOrDefault(manager.id(), emptyList());

            subordinates.forEach(subordinate -> {
                heirarchyDepthMap.put(subordinate.id(), managerDepth + 1);
                queue.offer(subordinate);
            });
        }

        return heirarchyDepthMap;
    }

    /**
     * Creates a mapping of manager IDs to their direct subordinates.
     *
     * @param employees List of all employees
     * @return Map of manager IDs to their list of direct subordinates
     */
    private Map<Long, List<Employee>> buildSubordinateMap(List<Employee> employees) {

        var managerMap = buildManagerMap(employees);

        var subordinateMap = employees.stream()
            .collect(Collectors.toMap(Function.identity(), employee -> new ArrayList<Employee>()))
        ;

        employees.forEach(employee ->
            Optional.ofNullable(managerMap.get(employee.id()))
                .ifPresent(manager -> subordinateMap.get(manager).add(employee))
        );

        return subordinateMap.entrySet().stream()
            .map(entry -> new Subordinates(entry.getKey(), List.copyOf(entry.getValue())))
            .collect(Collectors.toMap(emp -> emp.employee().id(), Subordinates::subordinates))
        ;
    }

    /**
     * Creates a mapping of employee IDs to their managers.
     *
     * @param employees List of all employees
     * @return Map of employee IDs to their manager
     */
    private Map<Long, Employee> buildManagerMap(List<Employee> employees) {

        var employeeMap = buildEmployeeMap(employees);
        return employees.stream()
            .<Manager>mapMulti((employee, consumer) ->
                employee.managerId()
                .map(employeeMap::get)
                .map(manager -> new Manager(employee, manager))
                .ifPresent(consumer)
            )
            .collect(Collectors.toMap(emp -> emp.employee().id(), Manager::manager))
        ;
    }

    /**
     * Creates a mapping of employee IDs to Employee objects for quick lookup.
     *
     * @param employees List of all employees
     * @return Map of employee IDs to Employee objects
     */
    private Map<Long, Employee> buildEmployeeMap(List<Employee> employees) {
        return employees.stream()
            .collect(Collectors.toMap(Employee::id, Function.identity()))
        ;
    }

    /**
     * Finds all CEOs in the organization (employees with no manager).
     *
     * @param employees List of all employees
     * @return List of employees who are CEOs
     */
    private List<Employee> getCeos(List<Employee> employees) {
        return employees.stream()
            .filter(Employee::isCeo)
            .toList()
        ;
    }
}