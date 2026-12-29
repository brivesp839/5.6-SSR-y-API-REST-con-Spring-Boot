package com.iescelia.tiendaonline.mapper;

import com.iescelia.tiendaonline.dto.UserResponse;
import com.iescelia.tiendaonline.entity.AppUser;
import com.iescelia.tiendaonline.entity.Role;
import org.springframework.stereotype.Component;

import com.iescelia.tiendaonline.enums.RoleName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class UserMapper {

    public UserResponse toResponse(AppUser user) {
        List<RoleName> roles = new ArrayList<>();

        //Hago un bucle para que no me salte el warning de Null
        
        for (Role role : user.getRoles()) {
            roles.add(role.getName());
        }
        Collections.sort(roles);

        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.isEnabled(),
            roles
        );
    }
}
