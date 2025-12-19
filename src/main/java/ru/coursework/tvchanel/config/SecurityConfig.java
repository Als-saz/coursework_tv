package ru.coursework.tvchanel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import ru.coursework.tvchanel.service.UserService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/about", "/login", "/css/**", "/images/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/broadcasts/**", "/programs/**").permitAll()
                        .requestMatchers("/reports/**", "/finance/**", "/admin/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers("/adblocks/**").hasAnyAuthority("ROLE_EDITOR", "ROLE_ADMIN")
                        .requestMatchers("/audience/**").hasAnyAuthority("ROLE_EDITOR", "ROLE_ADMIN")
                        .requestMatchers("/broadcasts/new", "/broadcasts/*/edit", "/broadcasts/*/delete").hasAnyAuthority("ROLE_EDITOR", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/broadcasts/**").hasAnyAuthority("ROLE_EDITOR", "ROLE_ADMIN")
                        .requestMatchers("/programs/new", "/programs/*/edit", "/programs/*/delete").hasAnyAuthority("ROLE_EDITOR", "ROLE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/programs").hasAnyAuthority("ROLE_EDITOR", "ROLE_ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll())
                .authenticationProvider(authenticationProvider())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
