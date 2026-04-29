package com.ship.management.config;

import com.ship.management.entity.Role;
import com.ship.management.entity.User;
import com.ship.management.repository.RoleRepository;
import com.ship.management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (!roleRepository.existsByName("ADMIN")) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("管理员角色");
            roleRepository.save(adminRole);
        }

        if (!roleRepository.existsByName("USER")) {
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("普通用户角色");
            roleRepository.save(userRole);
        }

        if (!roleRepository.existsByName("MANAGER")) {
            Role managerRole = new Role();
            managerRole.setName("MANAGER");
            managerRole.setDescription("经理角色");
            roleRepository.save(managerRole);
        }

        if (!userRepository.existsByUsername("admin")) {
            User adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setRealName("系统管理员");
            adminUser.setEmail("admin@ship.com");
            adminUser.setPhone("13800000000");
            adminUser.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("Role ADMIN not found"));
            roles.add(adminRole);
            adminUser.setRoles(roles);

            userRepository.save(adminUser);
        }

        if (!userRepository.existsByUsername("user")) {
            User normalUser = new User();
            normalUser.setUsername("user");
            normalUser.setPassword(passwordEncoder.encode("user123"));
            normalUser.setRealName("普通用户");
            normalUser.setEmail("user@ship.com");
            normalUser.setPhone("13800000001");
            normalUser.setEnabled(true);

            Set<Role> roles = new HashSet<>();
            Role userRole = roleRepository.findByName("USER")
                    .orElseThrow(() -> new RuntimeException("Role USER not found"));
            roles.add(userRole);
            normalUser.setRoles(roles);

            userRepository.save(normalUser);
        }
    }
}