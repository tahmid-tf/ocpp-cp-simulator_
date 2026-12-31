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
// One row of a table of sessions, for the pages "Dashboard" and "Sessions". Text from the server is never inserted as HTML.
(function () {
    "use strict";

    var NONE = "—";
    var SVG = "http://www.w3.org/2000/svg";
    var ICONS = {bolt: "M13 3 5 14h6l-1 7 8-11h-6Z", cross: "M6 6l12 12M18 6 6 18"};

    function el(tag, className, text) {
        var node = document.createElement(tag);
        if (className) { node.className = className; }
        if (text !== undefined && text !== null) { node.textContent = text; }
        return node;
    }

    function chip(kind, iconName, text) {
        var node = el("span", "chip " + kind);
        var icon = document.createElementNS(SVG, "svg"), path = document.createElementNS(SVG, "path");
        icon.setAttribute("viewBox", "0 0 24 24");
        icon.setAttribute("class", "icon");
        icon.setAttribute("aria-hidden", "true");
        path.setAttribute("d", ICONS[iconName]);
        icon.appendChild(path);
        node.append(icon, text);
        return node;
    }

    function number(value) {
        if (value === null || value === undefined) { return NONE; }
        return Number(value).toLocaleString("en-US", {minimumFractionDigits: 2, maximumFractionDigits: 2});
    }

    function duration(seconds) {
        if (seconds === null || seconds === undefined) { return NONE; }
        var minutes = Math.floor(seconds / 60);
        return minutes < 1 ? seconds + " s" : (minutes >= 60 ? Math.floor(minutes / 60) + " h " : "") + (minutes % 60) + " min";
    }

    window.evSessionRow = function (s, transactionUrl) {
        var tr = el("tr");
        var link = el("a", null, s.transactionId);
        link.href = transactionUrl + s.transactionId;
        var id = el("td");
        id.appendChild(link);

        // Stations use 0 for the station as a whole. Z1 also sends it for sessions that it started while it was offline.
        var place = el("td", null, s.connectorId > 0 ? "Connector " + s.connectorId : "Unknown");
        place.appendChild(el("div", "soft", s.chargeBoxId));

        var stopped = el("td", null, s.stoppedAt);
        if (!s.stoppedAt) { stopped.appendChild(chip("info", "bolt", "Active")); }

        var refused = s.stopReason === "DeAuthorized" && s.energy !== null && Number(s.energy) === 0;
        var reason = el("td", null, refused ? null : s.stopReason || NONE);
        if (refused) { reason.appendChild(chip("bad", "cross", "Card refused")); }

        tr.append(id, place, el("td", null, s.idTag), el("td", null, s.startedAt), stopped,
            el("td", "num", duration(s.durationSeconds)), el("td", "num", number(s.energy)), el("td", "num", number(s.cost)), reason);
        return tr;
    };
})();
