package ru.ifmo.se.common.person

/**
 * Roles of a person, shared by all services: the access token carries the role by its name, and the services
 * check it with [ru.ifmo.se.common.security.RequiresRole]. A new role is added here, then in the `person_role` type
 * of the database.
 */
enum class PersonRole {
    CANDIDATE,
    HR,
    TEAM_LEAD,
    DEVELOPER,
    MANAGER,
    ADMIN,
}
