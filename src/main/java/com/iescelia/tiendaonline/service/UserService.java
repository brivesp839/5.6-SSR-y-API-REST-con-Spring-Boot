package com.iescelia.tiendaonline.service;

import com.iescelia.tiendaonline.dto.RegisterForm;
import com.iescelia.tiendaonline.dto.UserResponse;
import com.iescelia.tiendaonline.entity.AppUser;
import com.iescelia.tiendaonline.entity.Role;
import com.iescelia.tiendaonline.enums.RoleName;
import com.iescelia.tiendaonline.exception.DuplicateResourceException;
import com.iescelia.tiendaonline.exception.InvalidOperationException;
import com.iescelia.tiendaonline.exception.ResourceNotFoundException;
import com.iescelia.tiendaonline.mapper.UserMapper;
import com.iescelia.tiendaonline.repository.AppUserRepository;
import com.iescelia.tiendaonline.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    @Transactional
    public UserResponse register(RegisterForm form) {
        if (userRepository.existsByUsernameIgnoreCase(form.getUsername())) {
            throw new DuplicateResourceException("El nombre de usuario ya está en uso");
        }
        if (userRepository.existsByEmailIgnoreCase(form.getEmail())) {
            throw new DuplicateResourceException("El email ya está registrado");
        }

        AppUser user = new AppUser();
        user.setUsername(form.getUsername());
        user.setEmail(form.getEmail());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.getRoles().add(getRoleOrThrow(RoleName.CLIENTE));

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse changeRoles(Long userId, Set<RoleName> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            throw new InvalidOperationException("El usuario debe tener al menos un rol");
        }

        AppUser user = getUserOrThrow(userId);
        if (!roleNames.contains(RoleName.ADMIN)) {
            ensureNotLastAdmin(user);
        }

        Set<Role> roles = roleNames.stream()
                .map(this::getRoleOrThrow)
                .collect(Collectors.toSet());
        user.getRoles().retainAll(roles);
        user.getRoles().addAll(roles);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse setEnabled(Long userId, boolean enabled) {
        AppUser user = getUserOrThrow(userId);
        if (!enabled) {
            ensureNotLastAdmin(user);
        }
        user.setEnabled(enabled);
        return userMapper.toResponse(userRepository.save(user));
    }

    private void ensureNotLastAdmin(AppUser user) {
        boolean activeAdmin = user.isEnabled() && user.getRoles().stream()
                .anyMatch(role -> role.getName() == RoleName.ADMIN);
        if (activeAdmin && userRepository.countByRolesNameAndEnabledTrue(RoleName.ADMIN) <= 1) {
            throw new InvalidOperationException(
                    "No se puede realizar la operación: es el único administrador activo");
        }
    }

    private AppUser getUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El usuario con id %d no existe".formatted(id)));
    }

    private Role getRoleOrThrow(RoleName name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new IllegalStateException(
                        "El rol %s no existe en la base de datos".formatted(name)));
    }
}
