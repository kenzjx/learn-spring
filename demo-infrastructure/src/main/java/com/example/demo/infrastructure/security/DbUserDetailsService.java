package com.example.demo.infrastructure.security;

import com.example.demo.infrastructure.persistence.entity.AppUserEntity;
import com.example.demo.infrastructure.persistence.entity.PolicyEntity;
import com.example.demo.infrastructure.persistence.entity.RoleEntity;
import com.example.demo.infrastructure.persistence.jpa.AppUserJpaRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Load user từ DB (User, Role, Policy) – authorities = ROLE_xxx + policy code (employees:read, ...).
 */
@Service
public class DbUserDetailsService implements UserDetailsService {

    private final AppUserJpaRepository userRepository;

    public DbUserDetailsService(AppUserJpaRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUserEntity u = userRepository.findByUsernameWithRolesAndPolicies(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        Collection<GrantedAuthority> authorities = Stream.concat(
                u.getRoles().stream().map(RoleEntity::getCode).map(r -> "ROLE_" + r).map(SimpleGrantedAuthority::new),
                u.getRoles().stream().flatMap(r -> r.getPolicies().stream()).map(PolicyEntity::getCode).map(SimpleGrantedAuthority::new)
        ).collect(Collectors.toSet());
        return User.builder()
                .username(u.getUsername())
                .password(u.getPasswordHash())
                .disabled(!u.isEnabled())
                .authorities(authorities)
                .build();
    }
}
