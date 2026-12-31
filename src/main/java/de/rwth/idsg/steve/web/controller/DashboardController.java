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

import de.rwth.idsg.steve.service.CardLogService;
import de.rwth.idsg.steve.service.ChargePointService;
import de.rwth.idsg.steve.service.DashboardService;
import de.rwth.idsg.steve.web.dto.DashboardData;
import de.rwth.idsg.steve.web.dto.DashboardLive;
import de.rwth.idsg.steve.web.dto.Statistics;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final CardLogService cardLogService;
    private final ChargePointService chargePointService;

    @GetMapping
    public String get() {
        return "dashboard";
    }

    @ResponseBody
    @GetMapping(value = "/data", produces = MediaType.APPLICATION_JSON_VALUE)
    public DashboardData getData() {
        return dashboardService.getData();
    }

    /** The figures of SteVe's former page "Home" */
    @ResponseBody
    @GetMapping(value = "/overview", produces = MediaType.APPLICATION_JSON_VALUE)
    public Statistics getOverview() {
        return chargePointService.getStats();
    }

    @ResponseBody
    @GetMapping(value = "/live", produces = MediaType.APPLICATION_JSON_VALUE)
    public DashboardLive getLive() {
        return new DashboardLive(cardLogService.getLog().entries(),
            chargePointService.getChargeBoxIdsOfConnectedJsonStations().stream().sorted().toList());
    }
}
