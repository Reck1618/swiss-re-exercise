package com.swissre;

/**
 * Main application class that demonstrates the usage of employee data analysis.
 * This class reads employee data from a CSV file and performs various analyses
 * using the EmployeeService.
 */
public class App {
    /**
     * Main entry point of the application.
     * Reads employee data from CSV and performs analysis for:
     * - Employees with long reporting chains
     * - Underpaid employees
     * - Overpaid employees
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        var path = "employees.csv";
        var employees = CsvUtility.readEmployees(path);
        var employeeService = new EmployeeService();
        var employeesWithLongReportingChain = employeeService.getEmployeesWithLongReporitingChain(employees);
        var underpaidEmployees = employeeService.getUnderpaidEmployees(employees);
        var overpaidEmployees = employeeService.getOverpaidEmployees(employees);

        System.out.println("employees with long reporting chain: " + employeesWithLongReportingChain);
        System.out.println("underpaid employees: " + underpaidEmployees);
        System.out.println("overpaid employees: " + overpaidEmployees);
    }
}
