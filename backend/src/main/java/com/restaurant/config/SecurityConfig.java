package com.restaurant.config;

import com.restaurant.security.JwtAuthFilter; import org.springframework.context.annotation.*; import org.springframework.http.HttpMethod; import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.http.SessionCreationPolicy; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.web.*; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/** Configures stateless JWT authentication, role authorization and secure HTTP headers. */
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 private final JwtAuthFilter jwtFilter; public SecurityConfig(JwtAuthFilter jwtFilter){this.jwtFilter=jwtFilter;}
 /** Creates the stateless API security chain. */
 @Bean SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{return http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).headers(h->h.frameOptions(f->f.deny()).contentTypeOptions(c->{}).httpStrictTransportSecurity(x->x.includeSubDomains(true).maxAgeInSeconds(31536000))).authorizeHttpRequests(a->a.requestMatchers("/api/auth/login","/actuator/health/**","/v3/api-docs/**","/swagger-ui/**","/swagger-ui.html").permitAll().requestMatchers(HttpMethod.OPTIONS,"/**").permitAll().requestMatchers("/api/admin/**").hasAuthority("ROLE_ADMIN").requestMatchers("/api/kitchen/orders/**").hasAnyAuthority("ROLE_ADMIN","ROLE_COOK","ROLE_WAITER").requestMatchers("/api/kitchen/**").hasAnyAuthority("ROLE_ADMIN","ROLE_COOK").requestMatchers("/api/**").authenticated().anyRequest().permitAll()).addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class).build();}
 /** Provides BCrypt password hashing. */
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
}
