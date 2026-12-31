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
import de.rwth.idsg.steve.service.ChargePointService;
import de.rwth.idsg.steve.service.DashboardService;
import de.rwth.idsg.steve.service.EvConfigService;
import de.rwth.idsg.steve.service.OcppTagService;
import de.rwth.idsg.steve.service.TariffService;
import de.rwth.idsg.steve.web.dto.EvCommandReply;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.joda.time.DateTime;
import org.joda.time.IllegalInstantException;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.IntSupplier;

/**
 * Cards and prices are only in SteVe, their forms redirect back to the page. Everything under /command goes to the
 * station. It answers later, so the page asks for the reply with the returned task id.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/manager/evConfig")
public class EvConfigController {

    private final EvConfigService evConfigService;
    private final TariffService tariffService;
    private final DashboardService dashboardService;
    private final OcppTagService ocppTagService;
    private final ChargePasswordService chargePasswordService;
    private final ChargePointService chargePointService;

    @GetMapping
    public String get(@RequestParam(required = false) String chargeBoxId, Model model) {
        List<String> stations = chargePointService.getChargeBoxIds();
        String selected = stations.contains(chargeBoxId) ? chargeBoxId : (stations.isEmpty() ? null : stations.getFirst());

        model.addAttribute("stations", stations);
        model.addAttribute("station", selected == null ? null : evConfigService.getStation(selected));
        model.addAttribute("reservations", selected == null ? List.of() : evConfigService.getReservations(selected));
        model.addAttribute("activeTransactions", selected == null ? List.of() : evConfigService.getActiveTransactionIds(selected));

        model.addAttribute("cards", evConfigService.getCards());
        model.addAttribute("usableCards", evConfigService.getUsableCards());
        model.addAttribute("unknownCards", ocppTagService.getUnknownOcppTags());

        DateTime now = DateTime.now();
        var tariffs = tariffService.getTariffs();
        model.addAttribute("tariffs", tariffs.reversed());
        model.addAttribute("currentTariff", TariffService.findAt(tariffs, now));
        model.addAttribute("currency", tariffService.getCurrency());

        model.addAttribute("passwordEnabled", chargePasswordService.isEnabled());
        model.addAttribute("minPasswordLength", ChargePasswordService.MIN_LENGTH);

        model.addAttribute("now", now);
        model.addAttribute("times", dashboardService);
        model.addAttribute("minAmpere", EvConfigService.MIN_AMPERE);
        model.addAttribute("maxAmpere", EvConfigService.MAX_AMPERE);
        model.addAttribute("minMinutes", EvConfigService.MIN_RESERVATION_MINUTES);
        model.addAttribute("maxMinutes", EvConfigService.MAX_RESERVATION_MINUTES);
        return "evConfig";
    }

    // -------------------------------------------------------------------------
    // Cards
    // -------------------------------------------------------------------------

    @PostMapping("/cards/add")
    public String addCard(@RequestParam(required = false) String idTag, @RequestParam(required = false) String note,
                          @RequestParam(required = false) String expiryDate,
                          @RequestParam(required = false) String chargeBoxId, RedirectAttributes attributes) {
        return save("cards", "Card saved", chargeBoxId, attributes, () -> evConfigService.addCard(idTag, note, endOfDay(expiryDate)));
    }

    @PostMapping("/cards/block")
    public String blockCard(@RequestParam int ocppTagPk, @RequestParam boolean blocked,
                            @RequestParam(required = false) String chargeBoxId, RedirectAttributes attributes) {
        return save("cards", blocked ? "Card blocked" : "Card unblocked", chargeBoxId, attributes,
            () -> evConfigService.setCardBlocked(ocppTagPk, blocked));
    }

    @PostMapping("/cards/delete")
    public String deleteCard(@RequestParam int ocppTagPk,
                             @RequestParam(required = false) String chargeBoxId, RedirectAttributes attributes) {
        return save("cards", "Card deleted", chargeBoxId, attributes, () -> evConfigService.deleteCard(ocppTagPk));
    }

    // -------------------------------------------------------------------------
    // Charging with a password
    // -------------------------------------------------------------------------

    @PostMapping("/password/set")
    public String setPassword(@RequestParam(required = false) String password,
                              @RequestParam(required = false) String chargeBoxId, RedirectAttributes attributes) {
        return save("password", "Password for charging saved", chargeBoxId, attributes, () -> chargePasswordService.setPassword(password));
    }

    @PostMapping("/password/off")
    public String turnPasswordOff(@RequestParam(required = false) String chargeBoxId, RedirectAttributes attributes) {
        return save("password", "Charging with a password is turned off", chargeBoxId, attributes, chargePasswordService::turnOff);
    }

    // -------------------------------------------------------------------------
    // Prices
    // -------------------------------------------------------------------------

    @PostMapping("/prices/add")
    public String addPrice(@RequestParam(required = false) String price, @RequestParam(required = false) String serviceFee,
                           @RequestParam(required = false) String validFrom,
                           @RequestParam(required = false) String chargeBoxId, RedirectAttributes attributes) {
        return save("prices", "Price saved", chargeBoxId, attributes,
            () -> tariffService.add(number(price), number(serviceFee), dateTime(validFrom)));
    }

    @PostMapping("/prices/delete")
    public String deletePrice(@RequestParam int id,
                              @RequestParam(required = false) String chargeBoxId, RedirectAttributes attributes) {
        return save("prices", "Price deleted", chargeBoxId, attributes, () -> tariffService.deleteUpcoming(id));
    }

    // -------------------------------------------------------------------------
    // Commands for the station
    // -------------------------------------------------------------------------

    @ResponseBody
    @GetMapping("/command/{taskId}")
    public EvCommandReply getReply(@PathVariable int taskId) {
        try {
            return evConfigService.getReply(taskId);
        } catch (SteveException e) {
            return EvCommandReply.error("SteVe does not know this command any more");
        }
    }

    @ResponseBody
    @PostMapping("/command/sendCards")
    public EvCommandReply sendCards(@RequestParam String chargeBoxId) {
        return send(() -> evConfigService.sendCards(chargeBoxId));
    }

    @ResponseBody
    @PostMapping("/command/readSettings")
    public EvCommandReply readSettings(@RequestParam String chargeBoxId) {
        return send(() -> evConfigService.readSettings(chargeBoxId));
    }

    @ResponseBody
    @PostMapping("/command/changeSetting")
    public EvCommandReply changeSetting(@RequestParam String chargeBoxId, @RequestParam String key,
                                        @RequestParam(required = false) String value) {
        return send(() -> evConfigService.changeSetting(chargeBoxId, key, value));
    }

    @ResponseBody
    @PostMapping("/command/setLimit")
    public EvCommandReply setLimit(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer connectorId,
                                   @RequestParam(required = false) Integer ampere) {
        return send(() -> evConfigService.setCurrentLimit(chargeBoxId, connectorId, ampere));
    }

    @ResponseBody
    @PostMapping("/command/removeLimit")
    public EvCommandReply removeLimit(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer connectorId) {
        return send(() -> evConfigService.removeCurrentLimit(chargeBoxId, connectorId));
    }

    @ResponseBody
    @PostMapping("/command/reserve")
    public EvCommandReply reserve(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer connectorId,
                                  @RequestParam(required = false) String idTag, @RequestParam(required = false) Integer minutes) {
        return send(() -> evConfigService.reserve(chargeBoxId, connectorId, idTag, minutes));
    }

    @ResponseBody
    @PostMapping("/command/cancelReservation")
    public EvCommandReply cancelReservation(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer reservationId) {
        return send(() -> evConfigService.cancelReservation(chargeBoxId, reservationId));
    }

    @ResponseBody
    @PostMapping("/command/start")
    public EvCommandReply start(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer connectorId,
                                @RequestParam(required = false) String idTag) {
        return send(() -> evConfigService.start(chargeBoxId, connectorId, idTag));
    }

    @ResponseBody
    @PostMapping("/command/stop")
    public EvCommandReply stop(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer transactionId) {
        return send(() -> evConfigService.stop(chargeBoxId, transactionId));
    }

    @ResponseBody
    @PostMapping("/command/unlock")
    public EvCommandReply unlock(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer connectorId) {
        return send(() -> evConfigService.unlock(chargeBoxId, connectorId));
    }

    @ResponseBody
    @PostMapping("/command/availability")
    public EvCommandReply availability(@RequestParam String chargeBoxId, @RequestParam(required = false) Integer connectorId,
                                       @RequestParam boolean available) {
        return send(() -> evConfigService.changeAvailability(chargeBoxId, connectorId, available));
    }

    @ResponseBody
    @PostMapping("/command/restart")
    public EvCommandReply restart(@RequestParam String chargeBoxId) {
        return send(() -> evConfigService.restart(chargeBoxId));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static EvCommandReply send(IntSupplier command) {
        try {
            return EvCommandReply.sent(command.getAsInt());
        } catch (SteveException e) {
            log.warn("Command was not sent: {}", e.getMessage());
            return EvCommandReply.error(e.getMessage());
        }
    }

    private static String save(String section, String success, @Nullable String chargeBoxId,
                               RedirectAttributes attributes, Runnable action) {
        try {
            action.run();
            attributes.addFlashAttribute("saved", success);
        } catch (SteveException e) {
            log.warn("Not saved: {}", e.getMessage());
            attributes.addFlashAttribute("notSaved", e.getMessage());
        }
        if (chargeBoxId != null) {
            attributes.addAttribute("chargeBoxId", chargeBoxId);
        }
        return "redirect:/manager/evConfig#" + section;
    }

    @Nullable
    private static BigDecimal number(@Nullable String input) {
        try {
            return input == null ? null : new BigDecimal(input);
        } catch (NumberFormatException e) {
            throw new SteveException.BadRequest("Enter prices as numbers, for example 12.50");
        }
    }

    /** From the browser, in the time zone of the dashboard */
    @Nullable
    private DateTime dateTime(@Nullable String input) {
        try {
            return input == null ? null : LocalDateTime.parse(input).toDateTime(dashboardService.getTimeZone());
        } catch (IllegalInstantException e) {
            throw new SteveException.BadRequest("This time does not exist because of daylight saving");
        } catch (IllegalArgumentException e) {
            throw new SteveException.BadRequest("Invalid date");
        }
    }

    /** A card is valid until the end of its last day */
    @Nullable
    private DateTime endOfDay(@Nullable String input) {
        try {
            return input == null ? null : LocalDate.parse(input).plusDays(1).toDateTimeAtStartOfDay(dashboardService.getTimeZone()).minusSeconds(1);
        } catch (IllegalArgumentException e) {
            throw new SteveException.BadRequest("Invalid date");
        }
    }
}
