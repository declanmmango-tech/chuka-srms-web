package com.chuka.srmsweb;

import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String sql = "SELECT username, password_hash, role, linked_student_id FROM users WHERE username = ?";

        List<UserDetails> users = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new SrmsUserDetails(
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getString("linked_student_id")
                ),
                username
        );

        if (users.isEmpty()) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        return users.get(0);
    }

    /** Custom UserDetails that also stores the linked student ID */
    public static class SrmsUserDetails implements UserDetails {

        private final String username;
        private final String password;
        private final String role;
        private final String linkedStudentId;

        public SrmsUserDetails(String username, String password, String role, String linkedStudentId) {
            this.username = username;
            this.password = password;
            this.role = role;
            this.linkedStudentId = linkedStudentId;
        }

        public String getRole() { return role; }
        public String getLinkedStudentId() { return linkedStudentId; }

        @Override public Collection<? extends GrantedAuthority> getAuthorities() {
            return List.of(new SimpleGrantedAuthority("ROLE_" + role));
        }
        @Override public String getPassword() { return password; }
        @Override public String getUsername() { return username; }

        @Override public boolean isAccountNonExpired()     { return true; }
        @Override public boolean isAccountNonLocked()      { return true; }
        @Override public boolean isCredentialsNonExpired() { return true; }
        @Override public boolean isEnabled()               { return true; }
    }
}