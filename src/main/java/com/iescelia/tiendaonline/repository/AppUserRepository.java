package com.iescelia.tiendaonline.repository;
import com.iescelia.tiendaonline.entity.AppUser;
import com.iescelia.tiendaonline.enums.RoleName;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    //Busca al usuario para autenticarlo
    @EntityGraph(attributePaths = "roles") //Graph para que los usuarios y sus roles lleguen en una única consulta
    Optional<AppUser> findByUsername(String username); //Optional: El usuario puede o no existir

    //Comprueban si existe sin cargar nada
    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);
    
    //Importa RoleName. Cuenta los usuarios activos que tienen un rol, y nos dirá cuántos administradores quedan.
    long countByRolesNameAndEnabledTrue(RoleName name);
}
