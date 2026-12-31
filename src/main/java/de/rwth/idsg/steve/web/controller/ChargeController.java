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
import de.rwth.idsg.steve.service.ChargePasswordService;
import de.rwth.idsg.steve.web.dto.ChargePageData;
import de.rwth.idsg.steve.web.dto.ChargeReply;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.function.Supplier;

/**
 * Open to everyone in the network, without signing in. Every start needs the password for charging. The browser that
 * started a session can stop it without the password.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/charge")
public class ChargeController {

    private final ChargePasswordService chargePasswordService;

    @GetMapping
    public String get() {
        return "charge";
    }

    @ResponseBody
    @GetMapping(value = "/data", produces = MediaType.APPLICATION_JSON_VALUE)
    public ChargePageData getData() {
        return chargePasswordService.getData();
    }

    @ResponseBody
    @PostMapping(value = "/start", produces = MediaType.APPLICATION_JSON_VALUE)
    public ChargeReply start(@RequestParam(required = false) String password, @RequestParam(required = false) String chargeBoxId,
                                @RequestParam(required = false) Integer connectorId, HttpServletRequest request) {
        return reply(() -> chargePasswordService.start(request.getRemoteAddr(), password, chargeBoxId, connectorId));
    }

    @ResponseBody
    @PostMapping(value = "/stop", produces = MediaType.APPLICATION_JSON_VALUE)
    public ChargeReply stop(@RequestParam(required = false) String password, @RequestParam(required = false) String stopToken,
                            @RequestParam(required = false) String chargeBoxId, @RequestParam(required = false) Integer connectorId,
                            HttpServletRequest request) {
        return reply(() -> chargePasswordService.stop(request.getRemoteAddr(), password, stopToken, chargeBoxId, connectorId));
    }

    private static ChargeReply reply(Supplier<ChargeReply> action) {
        try {
            return action.get();
        } catch (SteveException e) {
            return ChargeReply.error(e.getMessage());
        }
    }
}
