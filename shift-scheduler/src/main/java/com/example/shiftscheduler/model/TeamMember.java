package com.example.shiftscheduler.model;

import java.util.UUID;
import java.util.Objects;

/**
 * Represents a team member in the shift scheduler system.
 * Each team member has a unique ID, a name, and an assigned role.
 * This class is immutable.
 */
public class TeamMember {
    private final UUID id;
    private final String name;
    private final Role role;

    /**
     * Constructs a new TeamMember.
     *
     * @param id The unique identifier for the team member. Must not be null.
     * @param name The name of the team member. Must not be null.
     * @param role The role of the team member. Must not be null.
     */
    public TeamMember(UUID id, String name, Role role) {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(role, "role must not be null");
        this.id = id;
        this.name = name;
        this.role = role;
    }

    /**
     * Gets the unique identifier of the team member.
     * @return The UUID of the team member.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Gets the name of the team member.
     * @return The name of the team member.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the role of the team member.
     * @return The role of the team member.
     */
    public Role getRole() {
        return role;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * Equality is determined solely based on the {@code id} field.
     *
     * @param o The reference object with which to compare.
     * @return {@code true} if this object is the same as the obj argument;
     *         {@code false} otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TeamMember that = (TeamMember) o;
        return Objects.equals(id, that.id);
    }

    /**
     * Returns a hash code value for the object.
     * The hash code is based solely on the {@code id} field.
     *
     * @return A hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a string representation of the team member.
     *
     * @return A string representation containing the id, name, and role of the team member.
     */
    @Override
    public String toString() {
        return "TeamMember{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", role=" + role +
                '}';
    }
}
