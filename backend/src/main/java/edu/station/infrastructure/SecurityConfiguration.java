package edu.station.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {
    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.ignoringRequestMatchers("/ws/**", "/soap/**"))
                .authorizeHttpRequests(auth -> auth.requestMatchers("/ws/**").permitAll().requestMatchers("/soap/**").authenticated()
                        .requestMatchers(HttpMethod.GET,"/api/sensors","/api/sensors/*","/api/sensors/*/measurements/latest","/api/measurements","/api/stats","/api/exports/**").authenticated()
                        .requestMatchers("/api/**").hasRole("ADMIN").anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults()).build();
    }
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService users(PasswordEncoder encoder,
            @Value("${SECURITY_ADMIN_PASSWORD:}") String adminPassword,
            @Value("${SECURITY_METEOROLOGUE_PASSWORD:}") String meteoPassword,
            @Value("${SECURITY_ETUDIANT_PASSWORD:}") String studentPassword) {
        if (adminPassword.isBlank() || meteoPassword.isBlank() || studentPassword.isBlank())
            throw new IllegalStateException("Définir SECURITY_ADMIN_PASSWORD, SECURITY_METEOROLOGUE_PASSWORD et SECURITY_ETUDIANT_PASSWORD");
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode(adminPassword)).roles("ADMIN").build(),
                User.withUsername("meteorologue").password(encoder.encode(meteoPassword)).roles("METEOROLOGUE").build(),
                User.withUsername("etudiant").password(encoder.encode(studentPassword)).roles("ETUDIANT").build());
    }
}
