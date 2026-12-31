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

import de.rwth.idsg.steve.repository.dto.SessionQuery.Sort;
import de.rwth.idsg.steve.repository.dto.SessionQuery.State;
import de.rwth.idsg.steve.service.ChargePointService;
import de.rwth.idsg.steve.service.DashboardService;
import de.rwth.idsg.steve.service.EvConfigService;
import de.rwth.idsg.steve.web.dto.DashboardData;
import de.rwth.idsg.steve.web.dto.SessionPage;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;

/**
 * All sessions. The database filters and sorts them, so that the browser only gets one page at a time.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/sessions")
public class SessionsController {

    private final DashboardService dashboardService;
    private final ChargePointService chargePointService;
    private final EvConfigService evConfigService;

    @GetMapping
    public String get(Model model) {
        model.addAttribute("stations", chargePointService.getChargeBoxIds());
        model.addAttribute("connectorIds", dashboardService.getConnectors().stream()
            .map(DashboardData.Connector::connectorId).distinct().sorted().toList());
        model.addAttribute("cards", evConfigService.getCards());
        return "sessions";
    }

    @ResponseBody
    @GetMapping(value = "/data", produces = MediaType.APPLICATION_JSON_VALUE)
    public SessionPage getData(@RequestParam(required = false) String search,
                               @RequestParam(required = false) String chargeBoxId,
                               @RequestParam(required = false) Integer connectorId,
                               @RequestParam(required = false) String idTag,
                               @RequestParam(defaultValue = "All") State state,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                               @RequestParam(defaultValue = "Id") Sort sort,
                               @RequestParam(defaultValue = "true") boolean descending,
                               @RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "25") int pageSize) {
        return dashboardService.getSessions(search, chargeBoxId, connectorId, idTag, state, from, to, sort, descending, page, pageSize);
    }
}
