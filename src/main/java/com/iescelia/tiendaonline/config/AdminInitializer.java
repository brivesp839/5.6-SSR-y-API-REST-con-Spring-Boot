package com.iescelia.tiendaonline.config;

import com.iescelia.tiendaonline.entity.AppUser;
import com.iescelia.tiendaonline.entity.Role;
import com.iescelia.tiendaonline.enums.RoleName;
import com.iescelia.tiendaonline.repository.AppUserRepository;
import com.iescelia.tiendaonline.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.countByRolesNameAndEnabledTrue(RoleName.ADMIN) > 0) {
            return;
        }

        Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                .orElseThrow(() -> new IllegalStateException("El rol ADMIN no existe"));

        AppUser admin = new AppUser();
        admin.setUsername(adminProperties.username());
        admin.setEmail(adminProperties.email());
        admin.setPassword(passwordEncoder.encode(adminProperties.password()));
        admin.getRoles().add(adminRole);
        userRepository.save(admin);
    }
}
