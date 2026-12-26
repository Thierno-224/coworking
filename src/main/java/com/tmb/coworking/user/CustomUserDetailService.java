package com.tmb.coworking.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService {
    private final UserRepository users;

    @Override
    public Account loadUserByUsername(String username) {
        Users user = users.findByUsername(username);
        if (user == null) throw new UsernameNotFoundException("Compte introuvable.");
        return new Account(user);
    }

    public Account loadById(Long id) {
        return users.findById(id).map(Account::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable."));
    }

    @Getter
    public static final class Account extends User {
        private final Long id;

        Account(Users user) {
            super(user.getUsername(), user.getPassword(), List.of(new SimpleGrantedAuthority(user.getRole())));
            this.id = user.getId();
        }
    }
}
