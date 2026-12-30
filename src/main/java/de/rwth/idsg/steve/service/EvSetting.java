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
package de.rwth.idsg.steve.service;

import de.rwth.idsg.steve.SteveException;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * The only settings that can be changed on the page "EV Configuration". The names are the configuration keys of the
 * station. Never add AuthorizationKey here: stations can report it in plain text and the page would show it.
 */
@Getter
public enum EvSetting {

    MeterValueSampleInterval("Seconds between readings while charging", 10, 900),
    ConnectionTimeOut("Seconds to plug in the car after a card was accepted", 30, 600),
    LocalAuthorizeOffline("Accept known cards while SteVe is unreachable"),
    LocalAuthListEnabled("Use the offline card list"),
    QRCode1("QR code text of connector 1 (gun A)", 200),
    QRCode2("QR code text of connector 2 (gun B)", 200);

    private final String label;
    private final Type type;
    private final int min;
    private final int max;

    EvSetting(String label, int min, int max) {
        this.label = label;
        this.type = Type.NUMBER;
        this.min = min;
        this.max = max;
    }

    EvSetting(String label) {
        this.label = label;
        this.type = Type.BOOLEAN;
        this.min = 0;
        this.max = 0;
    }

    EvSetting(String label, int maxLength) {
        this.label = label;
        this.type = Type.TEXT;
        this.min = 0;
        this.max = maxLength;
    }

    /**
     * QR codes are an extension of the manufacturer
     */
    public boolean isStandardKey() {
        return type != Type.TEXT;
    }

    public static EvSetting fromKey(@Nullable String key) {
        for (EvSetting setting : values()) {
            if (setting.name().equals(key)) {
                return setting;
            }
        }
        throw new SteveException.BadRequest("This setting cannot be changed here");
    }

    /**
     * @return the value to send
     */
    public String check(@Nullable String input) {
        String value = Objects.requireNonNullElse(input, "").trim();
        boolean valid = switch (type) {
            case NUMBER -> value.matches("\\d{1,6}") && Integer.parseInt(value) >= min && Integer.parseInt(value) <= max;
            case BOOLEAN -> "true".equals(value) || "false".equals(value);
            case TEXT -> value.length() <= max && value.chars().noneMatch(Character::isISOControl);
        };
        if (!valid) {
            throw new SteveException.BadRequest(switch (type) {
                case NUMBER -> "The value must be a whole number between " + min + " and " + max;
                case BOOLEAN -> "The value must be true or false";
                case TEXT -> "The text can have at most " + max + " characters";
            });
        }
        return value;
    }

    public enum Type {
        NUMBER, BOOLEAN, TEXT
    }
}
