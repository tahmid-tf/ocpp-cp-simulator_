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
package de.rwth.idsg.steve.web.controller;

import de.rwth.idsg.steve.config.ApiAuthenticationManager;
import de.rwth.idsg.steve.config.SecurityConfiguration;
import de.rwth.idsg.steve.config.SteveProperties;
import de.rwth.idsg.steve.repository.WebUserRepository;
import de.rwth.idsg.steve.service.WebUserService;
import jooq.steve.db.tables.records.WebUserRecord;
import org.jooq.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * With the real security configuration, but without a database
 */
@SpringJUnitWebConfig(AccountControllerTest.Config.class)
public class AccountControllerTest {

    private static final String OLD = "old password";
    private static final String NEW = " new password "; // the spaces belong to it

    @Autowired private WebApplicationContext context;
    @Autowired private PasswordEncoder encoder;
    @Autowired private Users users;

    private MockMvc mvc;

    @BeforeEach
    public void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        users.clear();
        addUser(1, "admin", OLD);
        addUser(2, "other", "other password");
    }

    @Test
    public void changesBothAndSignsOutOtherDevices() throws Exception {
        MockHttpSession mine = signIn("admin", OLD);
        MockHttpSession otherDevice = signIn("admin", OLD);
        MockHttpSession otherUser = signIn("other", "other password");

        assertNull(change(mine, OLD, "boss", NEW, NEW));

        assertTrue(isSignedIn(mine));
        assertTrue(!isSignedIn(otherDevice));
        assertTrue(isSignedIn(otherUser));
        assertNull(signIn("admin", OLD));
        assertNull(signIn("boss", OLD));
        assertTrue(isSignedIn(signIn("boss", NEW)));
    }

    @Test
    public void changesOnlyTheNameOrOnlyThePassword() throws Exception {
        MockHttpSession session = signIn("admin", OLD);
        assertNull(change(session, OLD, " boss ", "", ""));
        assertTrue(isSignedIn(signIn("boss", OLD)));

        assertNull(change(session, OLD, "boss", NEW, NEW)); // the same session goes on
        assertTrue(isSignedIn(signIn("boss", NEW)));
    }

    @Test
    public void refusesWithoutChangingAnything() throws Exception {
        MockHttpSession session = signIn("admin", OLD);
        assertRefused(session, "current password is wrong", "wrong", "boss", NEW, NEW);
        assertRefused(session, "current password is wrong", null, "boss", NEW, NEW);
        assertRefused(session, "not the same", OLD, "boss", NEW, "typo");
        assertRefused(session, "not the same", OLD, "boss", "", NEW);
        assertRefused(session, "at least 8", OLD, "admin", "1234567", "1234567");
        assertRefused(session, "too long", OLD, "admin", "x".repeat(73), "x".repeat(73));
        assertRefused(session, "same as the current", OLD, "admin", OLD, OLD);
        assertRefused(session, "already used", OLD, "other", "", "");
        assertRefused(session, "Enter a username", OLD, "  ", NEW, NEW);
        assertRefused(session, "Enter a new username", OLD, "admin", "", "");
        assertTrue(isSignedIn(session));
        assertTrue(isSignedIn(signIn("admin", OLD)));
    }

    @Test
    public void needsSignInAndCsrfToken() throws Exception {
        var signInPage = redirectedUrl("/manager/signin");
        mvc.perform(post("/manager/account").with(csrf()).param("currentPassword", OLD).param("username", "boss"))
            .andExpect(signInPage);
        // Spring takes a missing token for an expired session, and a wrong one for an attack
        mvc.perform(post("/manager/account").session(signIn("admin", OLD)).param("currentPassword", OLD).param("username", "boss"))
            .andExpect(signInPage);
        mvc.perform(post("/manager/account").session(signIn("admin", OLD)).with(csrf().useInvalidToken())
            .param("currentPassword", OLD).param("username", "boss")).andExpect(status().isForbidden());
        assertEquals("admin", users.get(1).getUsername());
    }

    @Test
    public void disabledUserIsSignedOut() throws Exception {
        MockHttpSession session = signIn("admin", OLD);
        users.get(1).setEnabled(false);
        assertTrue(!isSignedIn(session));
    }

    private void assertRefused(MockHttpSession session, String message, String current, String name, String password, String repeated) throws Exception {
        String actual = change(session, current, name, password, repeated);
        assertTrue(actual != null && actual.contains(message), actual);
        assertEquals("admin", users.get(1).getUsername());
        assertTrue(encoder.matches(OLD, users.get(1).getPassword()));
    }

    /** @return the error, or null if it was saved */
    private String change(MockHttpSession session, String current, String name, String password, String repeated) throws Exception {
        var request = post("/manager/account").session(session).with(csrf())
            .param("username", name).param("newPassword", password).param("repeatedPassword", repeated);
        if (current != null) {
            request.param("currentPassword", current);
        }
        var flash = mvc.perform(request).andExpect(status().is3xxRedirection()).andReturn().getFlashMap();
        assertEquals(1, flash.size());
        return (String) flash.get("notSaved");
    }

    /** @return null if the sign-in was refused */
    private MockHttpSession signIn(String name, String password) throws Exception {
        var result = mvc.perform(post("/manager/signin").with(csrf()).param("username", name).param("password", password)).andReturn();
        return result.getResponse().getRedirectedUrl().contains("error") ? null : (MockHttpSession) result.getRequest().getSession();
    }

    private boolean isSignedIn(MockHttpSession session) throws Exception {
        return mvc.perform(get("/manager/ping").session(session)).andReturn().getResponse().getStatus() == 200;
    }

    private void addUser(int pk, String name, String password) {
        users.put(pk, new WebUserRecord().setWebUserPk(pk).setUsername(name).setPassword(encoder.encode(password))
            .setEnabled(true).setAuthorities(JSON.json("[\"ADMIN\"]")));
    }

    @RestController
    static class PingController {
        @GetMapping("/manager/ping")
        public String ping() {
            return "ok";
        }
    }

    @Configuration
    @EnableWebMvc
    @Import({SecurityConfiguration.class, AccountController.class, PingController.class})
    static class Config {

        @Bean
        public Users users() {
            return new Users();
        }

        @Bean
        public WebUserService webUserService(Users users, PasswordEncoder encoder) {
            var repository = mock(WebUserRepository.class);
            when(repository.getUserCountWithAuthority(any())).thenReturn(1);
            when(repository.loadUserByUsername(any())).thenAnswer(i -> users.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(i.getArgument(0))).findFirst().orElse(null)); // like MySQL
            doAnswer(i -> users.get(i.<Integer>getArgument(0)).setUsername(i.getArgument(1)).setPassword(i.getArgument(2)))
                .when(repository).changeSignIn(anyInt(), anyString(), anyString());
            return new WebUserService(JsonMapper.builder().build(), repository, new SteveProperties(), encoder);
        }

        @Bean
        public ApiAuthenticationManager apiAuthenticationManager() {
            return mock(ApiAuthenticationManager.class);
        }
    }

    static class Users extends HashMap<Integer, WebUserRecord> {
    }
}
