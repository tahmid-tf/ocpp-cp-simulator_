/*
 * SteVe - SteckdosenVerwaltung - https://github.com/steve-community/steve
 * Copyright (C) 2013-2026 SteVe Community Team
 * All Rights Reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package de.rwth.idsg.steve.config;

import de.rwth.idsg.steve.service.WebUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

/**
 * @author Sevket Goekay <sevketgokay@gmail.com>
 * @since 07.01.2015
 */
@Slf4j
@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    /**
     * Password encoding changed with spring-security 5.0.0. We either have to use a prefix before the password to
     * indicate which actual encoder {@link DelegatingPasswordEncoder} should use [1, 2] or specify the encoder as we do.
     *
     * [1] https://spring.io/blog/2017/11/01/spring-security-5-0-0-rc1-released#password-storage-format
     * [2] {@link PasswordEncoderFactories#createDelegatingPasswordEncoder()}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, WebUserService webUserService) throws Exception {
        final String prefix = SteveProperties.SPRING_MANAGER_MAPPING;

        return http
            .authorizeHttpRequests(
                req -> req
                    .requestMatchers(
                        "/", // we have RootRedirectController to redirect "/" to "/manager"
                        "/static/**",
                        SteveProperties.CXF_MAPPING + "/**",
                        WebSocketConfiguration.PATH_INFIX + "**"
                    ).permitAll()
                    .requestMatchers(prefix + "/**").hasAuthority("ADMIN")
            )
            // SOAP stations are making POST calls for communication. even though the following path is permitted for
            // all access, there is a global default behaviour from spring security: enable CSRF for all POSTs.
            // we need to disable CSRF for SOAP paths explicitly.
            .csrf(c -> c.ignoringRequestMatchers(SteveProperties.CXF_MAPPING + "/**"))
            .sessionManagement(req -> req.invalidSessionUrl(prefix + "/signin"))
            .formLogin(req -> req.loginPage(prefix + "/signin").permitAll()
                .successHandler(new SignInStampFilter.SuccessHandler(webUserService)))
            .addFilterBefore(new SignInStampFilter(webUserService), AuthorizationFilter.class)
            .logout(req -> req.logoutUrl(prefix + "/signout"))
            .build();
    }

    /**
     * The page "Charge" is open to everyone, its actions need the password for charging. It has no sign-in and no session,
     * so there is nothing that CSRF could misuse. The static files belong to it, because a browser with an expired
     * sign-in would otherwise get the sign-in page instead of them.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain chargePageFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/charge", "/charge/**", "/static/**")
            .csrf(k -> k.disable())
            .sessionManagement(k -> k.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(k -> k.anyRequest().permitAll())
            .build();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiKeyFilterChain(HttpSecurity http, ApiAuthenticationManager apiAuthenticationManager) throws Exception {
        return http.securityMatcher(SteveProperties.API_MAPPING + "/**")
            .csrf(k -> k.disable())
            .sessionManagement(k -> k.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilter(new BasicAuthenticationFilter(apiAuthenticationManager, apiAuthenticationManager))
            .authorizeHttpRequests(k -> k.anyRequest().authenticated())
            .build();
    }
}
