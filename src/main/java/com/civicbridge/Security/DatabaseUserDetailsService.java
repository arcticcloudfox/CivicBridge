package com.civicbridge.Security;

import com.civicbridge.models.User;
import com.civicbridge.models.data.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/** Uses the same users table and BCrypt password hashes as signup. */
@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    private final UserRepo userRepo;

    public DatabaseUserDetailsService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));

        String role = user.getUserRole();
        if (role == null || role.isBlank()) {
            throw new UsernameNotFoundException("Account has no assigned role");
        }
        role = role.trim().toUpperCase(Locale.ROOT);
        if (role.startsWith("ROLE_")) role = role.substring(5);

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getUsername())
            .password(user.getPassword()) // bcrypt hash saved by Grace's signup code
            .authorities("ROLE_" + role)
            .disabled(!user.isActive())
            .build();
    }
}
