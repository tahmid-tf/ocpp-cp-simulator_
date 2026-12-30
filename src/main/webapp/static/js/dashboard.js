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
// Everything from the server is inserted with textContent, never as HTML: card IDs and errors come from stations.
(function () {
    "use strict";

    var REFRESH_MS = 10000;
    var CARDS_REFRESH_MS = 2000;
    var NONE = "—";
    var root = document.getElementById("dashboard");
    var lastCharts = null;
    var data = null;

    function byId(id) { return document.getElementById(id); }

    function el(tag, className, text) {
        var node = document.createElement(tag);
        if (className) { node.className = className; }
        if (text !== undefined && text !== null) { node.textContent = text; }
        return node;
    }

    function svg(tag, attributes) {
        var node = document.createElementNS("http://www.w3.org/2000/svg", tag);
        Object.keys(attributes).forEach(function (k) { node.setAttribute(k, attributes[k]); });
        return node;
    }

    function number(value, digits) {
        if (value === null || value === undefined) { return NONE; }
        return Number(value).toLocaleString("en-US", {minimumFractionDigits: digits, maximumFractionDigits: digits});
    }

    function duration(seconds) {
        if (seconds === null || seconds === undefined) { return NONE; }
        var minutes = Math.floor(seconds / 60);
        return minutes < 1 ? seconds + " s" : (minutes >= 60 ? Math.floor(minutes / 60) + " h " : "") + (minutes % 60) + " min";
    }

    function money(value) {
        return value === null || value === undefined ? NONE : data.currency + " " + number(value, 2);
    }

    // ---------------------------------------------------------------------
    // Tiles
    // ---------------------------------------------------------------------

    function tile(name, value, unit, extra) {
        var node = el("div", "tile");
        node.appendChild(el("div", "name", name));
        var v = el("div", "value", value);
        if (unit) { v.appendChild(el("span", "unit", " " + unit)); }
        node.appendChild(v);
        if (extra) { node.appendChild(el("div", "extra", extra)); }
        return node;
    }

    function renderTiles() {
        var s = data.summary;
        var revenue;
        if (s.revenueMonth !== null) {
            revenue = tile("Revenue this month", number(s.revenueMonth, 2), data.currency,
                s.unpricedMonth > 0 ? s.unpricedMonth + " session(s) without a cost not included" : null);
        } else if (data.priceSet) {
            revenue = tile("Revenue this month", s.sessionsMonth > 0 ? NONE : number(0, 2), data.currency,
                s.unpricedMonth > 0 ? s.unpricedMonth + " session(s) without a cost" : null);
        } else {
            revenue = tile("Revenue this month", NONE, null, "Price not set");
        }
        byId("tiles").replaceChildren(
            tile("Chargers online", s.chargersOnline + " / " + s.chargersTotal),
            tile("Active sessions", s.activeSessions),
            tile("Energy today", number(s.energyToday, 2), "kWh"),
            tile("Energy this month", number(s.energyMonth, 2), "kWh"),
            tile("Sessions this month", s.sessionsMonth),
            revenue
        );
    }

    // ---------------------------------------------------------------------
    // Connectors
    // ---------------------------------------------------------------------

    var STATUS = {
        Available: ["good", "✓"],
        Preparing: ["info", "…"],
        Charging: ["info", "⚡"],
        SuspendedEV: ["warn", "⏸"],
        SuspendedEVSE: ["warn", "⏸"],
        Finishing: ["info", "…"],
        Reserved: ["warn", "⏱"],
        Unavailable: ["", "–"],
        Faulted: ["bad", "✕"]
    };

    function phases(list, unit, digits) {
        if (!list || list.length === 0) { return NONE; }
        return list.map(function (p) { return (p.phase ? p.phase + " " : "") + number(p.value, digits); }).join(" · ") + " " + unit;
    }

    function connectorCard(c) {
        var card = el("div", "card");
        var head = el("div", "bar");
        head.appendChild(el("strong", null, c.chargeBoxId + " · Connector " + c.connectorId));
        var look = c.online ? (STATUS[c.status] || ["", "?"]) : ["bad", "✕"];
        head.appendChild(el("span", "chip " + look[0], look[1] + " " + (c.online ? c.status : "Offline")));
        card.appendChild(head);

        var dl = el("dl");
        function row(name, value) { dl.appendChild(el("dt", null, name)); dl.appendChild(el("dd", null, value)); }

        if (!c.online) { row("Last known status", c.status); }
        row("Status since", c.statusSince || NONE);
        if (c.errorCode && c.errorCode !== "NoError") { row("Error", c.errorCode); }

        var live = c.live;
        if (live) {
            row("Power", live.powerKw === null ? NONE : number(live.powerKw, 2) + " kW");
            row("Voltage", phases(live.voltage, "V", 0));
            row("Current", phases(live.current, "A", 1));
            if (live.currentOffered !== null) { row("Current offered", number(live.currentOffered, 1) + " A"); }
            if (live.stateOfCharge !== null) { row("Battery", number(live.stateOfCharge, 0) + " %"); }
            row("Energy", live.energy === null ? NONE : number(live.energy, 2) + " kWh");
            row("Cost so far", live.cost === null && !data.priceSet ? "Price not set" : money(live.cost));
            row("Started", live.startedAt);
            row("Duration", duration(live.durationSeconds));
            row("Card", live.idTag);
        } else {
            row("Session", "None");
        }
        card.appendChild(dl);

        if (live) {
            var age = live.readingAgeSeconds;
            var text = age === null ? "No readings for this session yet" : "Last reading " + duration(age) + " ago";
            var note = el("div", live.stale ? "note warn" : "soft", live.stale ? "⚠ " + text + ". The values may be out of date." : text);
            note.style.marginTop = "10px";
            card.appendChild(note);
        }
        return card;
    }

    function renderConnectors() {
        byId("connectors").replaceChildren.apply(byId("connectors"), data.connectors.map(connectorCard));
        byId("noConnectors").hidden = data.connectors.length > 0;
    }

    // ---------------------------------------------------------------------
    // Charts
    // ---------------------------------------------------------------------

    function axis(max) {
        var raw = max / 4;
        var power = Math.pow(10, Math.floor(Math.log10(raw)));
        var step = [1, 2, 5, 10].map(function (m) { return m * power; }).find(function (s) { return s >= raw; });
        var ticks = [];
        for (var i = 0; i * step < max + step * 0.999; i++) { ticks.push(i * step); }
        return {ticks: ticks, max: ticks[ticks.length - 1], digits: Math.max(0, -Math.floor(Math.log10(step)))};
    }

    var MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

    function dayLabel(date) { return Number(date.slice(8)) + " " + MONTHS[Number(date.slice(5, 7)) - 1]; }
    function monthLabel(date) { return MONTHS[Number(date.slice(5, 7)) - 1] + " " + date.slice(0, 4); }
    function shortMonth(date) { return MONTHS[Number(date.slice(5, 7)) - 1]; }

    function columns(box, buckets, longLabel, axisLabel, minLabelWidth) {
        var max = Math.max.apply(null, buckets.map(function (b) { return b.energy; }));
        if (!(max > 0)) {
            box.replaceChildren(el("div", "empty", "No energy recorded in this period yet."));
            return;
        }

        var width = Math.max(280, box.clientWidth), height = 210;
        var y = axis(max);
        var left = 14 + 7 * Math.max.apply(null, y.ticks.map(function (t) { return number(t, y.digits).length; }));
        var top = 10, bottom = 24, right = 4;
        var plotHeight = height - top - bottom, band = (width - left - right) / buckets.length;
        var thickness = Math.min(24, Math.max(2, band - 2));
        var every = Math.ceil(minLabelWidth / band);

        var chart = svg("svg", {viewBox: "0 0 " + width + " " + height, height: height, role: "group"});
        y.ticks.forEach(function (t) {
            var py = top + plotHeight * (1 - t / y.max);
            chart.appendChild(svg("line", {"class": "grid", x1: left, x2: width - right, y1: py, y2: py}));
            var label = svg("text", {x: left - 7, y: py + 4, "text-anchor": "end"});
            label.textContent = number(t, y.digits);
            chart.appendChild(label);
        });

        var tip = el("div", "tip");
        tip.hidden = true;

        buckets.forEach(function (b, i) {
            var center = left + band * (i + 0.5);
            var h = plotHeight * b.energy / y.max;
            var hit = svg("rect", {"class": "hit", x: left + band * i, y: top, width: band, height: plotHeight, tabindex: 0, role: "img",
                "aria-label": longLabel(b.label) + ": " + number(b.energy, 2) + " kWh, " + b.sessions + " sessions"});
            chart.appendChild(hit);
            if (h > 0) {
                var r = Math.min(4, thickness / 2, h), x = center - thickness / 2, base = top + plotHeight, tipY = base - h;
                chart.appendChild(svg("path", {"class": "column", "pointer-events": "none", d:
                    "M" + x + "," + base + "V" + (tipY + r) + "Q" + x + "," + tipY + " " + (x + r) + "," + tipY +
                    "H" + (x + thickness - r) + "Q" + (x + thickness) + "," + tipY + " " + (x + thickness) + "," + (tipY + r) + "V" + base + "Z"}));
            }
            // counted from the end, so that the current day or month always has a label
            if ((buckets.length - 1 - i) % every === 0) {
                var label = svg("text", {x: Math.min(center, width - 18), y: height - 6, "text-anchor": "middle"});
                label.textContent = axisLabel(b.label);
                chart.appendChild(label);
            }

            function show() {
                tip.replaceChildren(el("b", null, number(b.energy, 2) + " kWh"),
                    el("span", "soft", longLabel(b.label) + " · " + b.sessions + (b.sessions === 1 ? " session" : " sessions")));
                tip.hidden = false;
                var scale = box.clientWidth / width;
                tip.style.left = Math.max(0, Math.min(box.clientWidth - tip.offsetWidth, center * scale - tip.offsetWidth / 2)) + "px";
                tip.style.top = Math.max(0, top + plotHeight - h - tip.offsetHeight - 8) + "px";
            }
            function hide() { tip.hidden = true; }
            hit.addEventListener("mouseenter", show);
            hit.addEventListener("mouseleave", hide);
            hit.addEventListener("focus", show);
            hit.addEventListener("blur", hide);
        });
        box.replaceChildren(chart, tip);
    }

    function table(body, buckets, label) {
        body.replaceChildren.apply(body, buckets.slice().reverse().map(function (b) {
            var tr = el("tr");
            tr.appendChild(el("td", null, label(b.label)));
            tr.appendChild(el("td", "num", number(b.energy, 2)));
            tr.appendChild(el("td", "num", b.sessions));
            return tr;
        }));
    }

    function renderCharts(force) {
        var current = JSON.stringify([data.daily, data.monthly]);
        if (!force && current === lastCharts) { return; } // keeps an open tooltip
        lastCharts = current;
        columns(byId("daily"), data.daily, dayLabel, dayLabel, 52);
        columns(byId("monthly"), data.monthly, monthLabel, shortMonth, 34);
        table(byId("dailyTable"), data.daily, dayLabel);
        table(byId("monthlyTable"), data.monthly, monthLabel);
    }

    // ---------------------------------------------------------------------
    // Sessions
    // ---------------------------------------------------------------------

    function renderSessions() {
        byId("costHead").textContent = "Cost (" + data.currency + ")";
        byId("sessions").replaceChildren.apply(byId("sessions"), data.recentSessions.map(function (s) {
            var tr = el("tr");
            var link = el("a", null, s.transactionId);
            link.href = root.dataset.transactionUrl + s.transactionId;
            var id = el("td");
            id.appendChild(link);
            tr.appendChild(id);
            [s.chargeBoxId, s.connectorId, s.idTag, s.startedAt, s.stoppedAt || "Active"].forEach(function (v) { tr.appendChild(el("td", null, v)); });
            [duration(s.durationSeconds), number(s.energy, 2), number(s.cost, 2)].forEach(function (v) { tr.appendChild(el("td", "num", v)); });
            tr.appendChild(el("td", null, s.stopReason || NONE));
            return tr;
        }));
        byId("sessionsBox").hidden = data.recentSessions.length === 0;
        byId("noSessions").hidden = data.recentSessions.length > 0;
    }

    // ---------------------------------------------------------------------
    // Live card log
    // ---------------------------------------------------------------------

    var CARD_ACTIONS = {
        Read: ["", "Card read"],
        Checked: ["good", "✓ Card accepted"],
        ChargingStarted: ["info", "⚡ Charging started"],
        ChargingStopped: ["", "■ Charging stopped"]
    };
    var CARD_STATES = {
        Active: ["good", "✓ Registered"],
        Blocked: ["bad", "✕ Blocked"],
        Expired: ["warn", "⚠ Expired"],
        Unknown: ["warn", "⚠ Not registered"]
    };
    var lastCards = null;
    var lastCardId = null; // null until the first answer, so that old entries are not marked as new

    function renderCards(entries) {
        var newest = entries.length > 0 ? entries[0].id : 0;
        var current = JSON.stringify(entries); // the state of a card can change without a new entry
        if (current === lastCards) { return; }
        lastCards = current;
        byId("cardLog").replaceChildren.apply(byId("cardLog"), entries.map(function (e) {
            var tr = el("tr", lastCardId !== null && e.id > lastCardId ? "new" : null);
            function chip(look) {
                var td = el("td");
                td.appendChild(el("span", "chip " + look[0], look[1]));
                tr.appendChild(td);
            }
            tr.appendChild(el("td", null, e.time));
            chip(CARD_ACTIONS[e.action] || ["", e.action]);
            [e.idTag, e.note || NONE].forEach(function (v) { tr.appendChild(el("td", null, v)); });
            chip(CARD_STATES[e.cardState] || ["", e.cardState]);
            [e.chargeBoxId, e.connectorId === null ? NONE : e.connectorId].forEach(function (v) { tr.appendChild(el("td", null, v)); });
            return tr;
        }));
        byId("cardLogBox").hidden = entries.length === 0;
        byId("noCards").hidden = entries.length > 0;
        lastCardId = newest;
    }

    function refreshCards() {
        fetch(root.dataset.cardsUrl, {credentials: "same-origin", cache: "no-store", headers: {Accept: "application/json"}})
            .then(function (response) {
                if (response.redirected || !response.ok) { throw new Error("status " + response.status); }
                return response.json();
            })
            .then(function (log) {
                renderCards(log.entries);
                byId("cardLogState").textContent = !log.readerPort ? "" : log.readerConnected
                    ? "Debug cable (" + log.readerPort + "): connected. “Card read” only means that the charger read the card, not that it started charging."
                    : "⚠ Debug cable (" + log.readerPort + "): not available. Close Docklight and check the cable. Cards used for charging still appear.";
            })
            .catch(function () { byId("cardLogState").textContent = "⚠ The live log is not updating. Trying again."; })
            .finally(function () { setTimeout(refreshCards, CARDS_REFRESH_MS); });
    }

    // ---------------------------------------------------------------------
    // Refresh
    // ---------------------------------------------------------------------

    function render() {
        byId("loaded").hidden = false; // before the charts, they need the width
        byId("updated").textContent = "Updated " + data.generatedAt + " (" + data.timeZone + ")";
        renderTiles();
        renderConnectors();
        renderCharts(false);
        renderSessions();
    }

    function refresh() {
        fetch(root.dataset.url, {credentials: "same-origin", cache: "no-store", headers: {Accept: "application/json"}})
            .then(function (response) {
                if (response.redirected) { throw new Error("signedOut"); }
                if (!response.ok) { throw new Error("status " + response.status); }
                return response.json();
            })
            .then(function (json) {
                data = json;
                render();
                byId("connectionLost").hidden = true;
            })
            .catch(function (e) {
                byId("connectionLost").textContent = e.message === "signedOut"
                    ? "You are signed out. Reload the page to sign in again."
                    : "Connection to SteVe lost. " + (data ? "The values below are from " + data.generatedAt + "." : "Trying again.");
                byId("connectionLost").hidden = false;
            })
            .finally(function () { setTimeout(refresh, REFRESH_MS); });
    }

    var resizeTimer;
    window.addEventListener("resize", function () {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function () { if (data) { renderCharts(true); } }, 150);
    });

    refresh();
    refreshCards();
})();
