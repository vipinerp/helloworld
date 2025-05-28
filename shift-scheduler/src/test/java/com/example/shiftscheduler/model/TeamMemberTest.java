package com.example.shiftscheduler.model;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class TeamMemberTest {

    @Test
    void testConstructorAndGetters() {
        UUID id = UUID.randomUUID();
        String name = "Test Member";
        Role role = Role.SENIOR;
        TeamMember member = new TeamMember(id, name, role);

        assertEquals(id, member.getId(), "ID should match constructor argument.");
        assertEquals(name, member.getName(), "Name should match constructor argument.");
        assertEquals(role, member.getRole(), "Role should match constructor argument.");
    }

    @Test
    void testEqualsAndHashCode() {
        UUID id1 = UUID.randomUUID();
        TeamMember member1 = new TeamMember(id1, "Member One", Role.SENIOR);
        TeamMember member1Again = new TeamMember(id1, "Member One Duplicate", Role.JUNIOR); // Same ID, different attributes

        UUID id2 = UUID.randomUUID();
        TeamMember member2 = new TeamMember(id2, "Member Two", Role.JUNIOR);
        TeamMember member3 = new TeamMember(id1, "Member One", Role.SENIOR); // For equality check by content if ID was not final

        // Test reflexivity
        assertEquals(member1, member1, "A member should be equal to itself.");

        // Test symmetry: member1 equals member1Again because only ID is used in equals
        assertEquals(member1, member1Again, "Members with the same ID should be equal.");
        assertEquals(member1Again, member1, "Members with the same ID should be equal (symmetry).");

        // Test inequality
        assertNotEquals(member1, member2, "Members with different IDs should not be equal.");
        assertNotEquals(member2, member1, "Members with different IDs should not be equal (symmetry).");

        // Test null inequality
        assertNotEquals(member1, null, "A member should not be equal to null.");

        // Test with different class
        assertNotEquals(member1, new Object(), "A member should not be equal to an object of a different class.");
        
        // Test hash code consistency
        assertEquals(member1.hashCode(), member1Again.hashCode(), "Hash codes should be the same for members with the same ID.");
        
        // Test hash code difference for different IDs
        assertNotEquals(member1.hashCode(), member2.hashCode(), "Hash codes should be different for members with different IDs (highly likely).");
    }

    @Test
    void testToString() {
        UUID id = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        TeamMember member = new TeamMember(id, "Test Member", Role.INTERN);
        String expectedString = "TeamMember{id=123e4567-e89b-12d3-a456-426614174000, name='Test Member', role=INTERN}";
        assertEquals(expectedString, member.toString(), "toString output should match expected format.");
    }
}
