package com.klef.ms.sdp.configuration;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig
{
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Bean
    public JwtDecoder jwtDecoder()
    {
        SecretKey secretKey = new SecretKeySpec(
                jwtSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter()
    {
        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception
    {
        http
            .csrf(csrf -> csrf.disable())

            .formLogin(form -> form.disable())

            .httpBasic(httpBasic -> httpBasic.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public AuthService endpoints
                .requestMatchers(
                    "/auth/",
                    "/auth/test"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/auth/register",
                    "/auth/login"
                ).permitAll()

                // Swagger endpoints
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**",
                    "/auth-openapi",
                    "/content-openapi",
                    "/access-openapi",
                    "/usage-openapi"
                ).permitAll()

                // Auth Service
                .requestMatchers(
                    "/auth/displayall",
                    "/auth/display/**",
                    "/auth/update/**",
                    "/auth/delete/**"
                ).hasRole("ADMIN")

                // Internal Content Service endpoint
                .requestMatchers(
                    "/content/access/**"
                ).denyAll()

                // Content Service - Admin and Manager
                .requestMatchers(
                    HttpMethod.POST,
                    "/content/add"
                ).hasAnyRole("ADMIN", "MANAGER")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/content/update/**"
                ).hasAnyRole("ADMIN", "MANAGER")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/content/delete/**"
                ).hasRole("ADMIN")

                // Content Service - All authenticated roles
                .requestMatchers(
                    HttpMethod.GET,
                    "/content/**"
                ).hasAnyRole("ADMIN", "MANAGER", "USER")

                // Access Service - Read authorized content
                .requestMatchers(
                    HttpMethod.GET,
                    "/access/content/**"
                ).hasAnyRole("ADMIN", "MANAGER", "USER")

                // Access Service - Delete permission
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/access/delete/**"
                ).hasRole("ADMIN")

                // Access Service - Management operations
                .requestMatchers(
                    "/access/**"
                ).hasAnyRole("ADMIN", "MANAGER")
                
             // ScholarSphere AI Features

                .requestMatchers("/content/ai/**")
                .hasAnyRole("ADMIN", "MANAGER", "USER")

                // Internal Usage Service endpoint
                .requestMatchers(
                    "/usage/record"
                ).denyAll()

                // Usage Service - Delete record
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/usage/delete/**"
                ).hasRole("ADMIN")

                // Usage Service - Management operations
                .requestMatchers(
                    "/usage/**"
                ).hasAnyRole("ADMIN", "MANAGER")

                // Management endpoints
                .requestMatchers(
                    "/actuator/**"
                ).hasRole("ADMIN")

                // Reject unconfigured endpoints
                .anyRequest().denyAll()
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(
                        jwtAuthenticationConverter()
                    )
                )
            );

        return http.build();
    }
}