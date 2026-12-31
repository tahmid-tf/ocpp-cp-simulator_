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

import de.rwth.idsg.steve.SteveException;
import de.rwth.idsg.steve.config.SignInStampFilter;
import de.rwth.idsg.steve.service.WebUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/**
 * The name and password for signing in to these pages
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/account")
public class AccountController {

    private final WebUserService webUserService;
    private final HttpSessionSecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    @GetMapping
    public String get(Model model, Principal principal) {
        model.addAttribute("username", principal.getName());
        model.addAttribute("minPasswordLength", WebUserService.MIN_PASSWORD_LENGTH);
        model.addAttribute("defaultPassword", webUserService.hasDefaultPassword(principal.getName()));
        return "account";
    }

    /**
     * Reads the parameters by itself, because Spring would remove spaces around them (GlobalControllerAdvice). The sign-in
     * does not do that with the password, so it would not accept such a password afterwards.
     */
    @PostMapping
    public String save(HttpServletRequest request, HttpServletResponse response, Principal principal, RedirectAttributes attributes) {
        try {
            String username = webUserService.changeSignIn(principal.getName(), request.getParameter("currentPassword"),
                request.getParameter("username"), request.getParameter("newPassword"), request.getParameter("repeatedPassword"));
            staySignedIn(username, request, response);
            attributes.addFlashAttribute("saved", "Saved. Use the new sign-in from now on. All other devices were signed out.");
        } catch (SteveException e) {
            attributes.addFlashAttribute("notSaved", e.getMessage());
        }
        return "redirect:/manager/account";
    }

    private void staySignedIn(String username, HttpServletRequest request, HttpServletResponse response) {
        var user = webUserService.loadUserByUsername(username);
        var authentication = UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
        authentication.eraseCredentials(); // sign-ins are stored in files, which must not contain the hash of the password

        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        request.changeSessionId();
        SignInStampFilter.setStamp(request.getSession(), webUserService.getSignInStamp(username));
        contextRepository.saveContext(context, request, response);
    }
}
