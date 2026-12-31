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
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Ends all sign-ins that were made before the name or password was changed. They last for hours and also survive restarts,
 * so without this, someone who knew the old password would stay signed in.
 */
@RequiredArgsConstructor
public class SignInStampFilter extends OncePerRequestFilter {

    private static final String ATTRIBUTE = "signInStamp";

    private final WebUserService webUserService;

    public static void setStamp(HttpSession session, String stamp) {
        session.setAttribute(ATTRIBUTE, stamp);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        HttpSession session = request.getSession(false);
        if (session != null && authentication != null && authentication.getPrincipal() instanceof UserDetails user) {
            String stamp = webUserService.getSignInStamp(user.getUsername());
            if (stamp == null || !stamp.equals(session.getAttribute(ATTRIBUTE))) {
                session.invalidate();
                SecurityContextHolder.clearContext(); // the next filter leads to the sign-in page
            }
        }
        chain.doFilter(request, response);
    }

    /** Continues with the page that was asked for before the sign-in */
    @RequiredArgsConstructor
    static class SuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

        private final WebUserService webUserService;

        @Override
        public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                            Authentication authentication) throws ServletException, IOException {
            setStamp(request.getSession(), webUserService.getSignInStamp(authentication.getName()));
            super.onAuthenticationSuccess(request, response, authentication);
        }
    }
}
