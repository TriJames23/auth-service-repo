package com.betatrem.auth_infrastructure_web.controllers.dto;

public record CreateRoleHttpRequest(
    String name,
    String description
) {
}
