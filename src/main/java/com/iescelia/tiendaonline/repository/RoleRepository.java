package com.iescelia.tiendaonline.repository;
import com.iescelia.tiendaonline.entity.Role;
import com.iescelia.tiendaonline.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
