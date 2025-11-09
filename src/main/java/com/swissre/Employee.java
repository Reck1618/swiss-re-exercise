package com.swissre;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Record representing an employee in the organization.
 * Contains basic employee information including their position in the organizational hierarchy.
 */
public record Employee(
    long id,
    String firstName,
    String lastName,
    BigDecimal salary,
    Optional<Long> managerId
) {
    /**
     * Checks if this employee is a CEO.
     * An employee is considered a CEO if they don't have a manager (managerId is empty).
     *
     * @return true if the employee is a CEO, false otherwise
     */
    public boolean isCeo() {
        return managerId.isEmpty();
    }
}
