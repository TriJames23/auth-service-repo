package com.betatrem.auth_application.command.create_role;

import com.betatrem.auth_application.port.out.IRoleRepository;
import com.betatrem.shared_kernel_application.abstractions.mediatr.api.ICommandHandler;
import com.betatrem.shared_kernel_application.common.models.results.Result;

public final class CreateRoleHandlerFactory {
    private CreateRoleHandlerFactory() {}

    public static ICommandHandler<CreateRoleCommand, Result<CreateRoleResult>> create(IRoleRepository roleRepository) {
        return new CreateRoleCommandHandler(roleRepository, new CreateRoleValidator());
    }
}
