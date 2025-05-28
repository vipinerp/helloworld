package com.example.shiftscheduler.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void testEnumValues() {
        Role[] roles = Role.values();
        assertEquals(3, roles.length, "There should be 3 roles.");
        assertArrayEquals(new Role[]{Role.SENIOR, Role.JUNIOR, Role.INTERN}, roles, "Enum values should match expected roles.");
    }

    @Test
    void testEnumValueOf() {
        assertEquals(Role.SENIOR, Role.valueOf("SENIOR"));
        assertEquals(Role.JUNIOR, Role.valueOf("JUNIOR"));
        assertEquals(Role.INTERN, Role.valueOf("INTERN"));
    }
}
