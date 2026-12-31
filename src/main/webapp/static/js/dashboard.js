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
    var LIVE_REFRESH_MS = 2000;
    var NONE = "—";
    var root = document.getElementById("dashboard");
    var lastCharts = null;
    var data = null;
    var lost = false; // no connection to SteVe
    var period = "daily";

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

    // Outlines on a 24 x 24 grid
    var ICONS = {
        alert: "M12 4 2.8 19.5h18.4ZM12 10v4.5M12 17v.2",
        battery: "M3 8h15v8H3ZM21 11v2",
        bolt: "M13 3 5 14h6l-1 7 8-11h-6Z",
        calendar: "M4 6h16v14H4ZM4 10h16M8 3v4M16 3v4",
        card: "M3 6h18v12H3ZM3 10h18M7 14.5h4",
        check: "M5 12.5 10 17.5 19.5 7",
        clock: "M12 3.5a8.5 8.5 0 1 0 .01 0M12 7.5V12l3 2",
        cross: "M6 6l12 12M18 6 6 18",
        dots: "M6 12h.1M12 12h.1M18 12h.1",
        link: "M10 14a4 4 0 0 0 5.700 0l3-3a4 4 0 0 0-5.700-5.700l-1 1M14 10a4 4 0 0 0-5.700 0l-3 3a4 4 0 0 0 5.700 5.700l1-1",
        list: "M9 6h11M9 12h11M9 18h11M4.5 6h.1M4.5 12h.1M4.5 18h.1",
        minus: "M6 12h12",
        money: "M3 6h18v12H3ZM12 9.5a2.5 2.5 0 1 0 .01 0M6.5 12h.1M17.5 12h.1",
        pause: "M9 6v12M15 6v12",
        plug: "M9 3v5M15 3v5M6 8h12v3a6 6 0 0 1-12 0ZM12 17v4",
        pulse: "M3 12h4l3-7 4 14 3-7h4",
        question: "M9 9a3 3 0 1 1 4.5 2.6c-1 .6-1.5 1.2-1.5 2.4M12 17.5v.2",
        station: "M5 21V4h9v17M3 21h13M7.5 8h4M14 12h2.5v5a1.5 1.5 0 0 0 3 0V9l-2.5-2.5",
        stop: "M7 7h10v10H7Z",
        user: "M12 4a4 4 0 1 0 .01 0M4.500 20a7.500 7.500 0 0 1 15 0"
    };

    function icon(name) {
        var node = svg("svg", {viewBox: "0 0 24 24", "class": "icon", "aria-hidden": "true"});
        node.appendChild(svg("path", {d: ICONS[name]}));
        return node;
    }

    function badge(name, kind) {
        var node = el("span", "badge " + kind);
        node.appendChild(icon(name));
        return node;
    }

    function chip(look) {
        var node = el("span", "chip " + look[0]);
        node.appendChild(icon(look[1]));
        node.appendChild(document.createTextNode(look[2]));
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

    // Stations use 0 for the station as a whole. Z1 also sends it for sessions that it started while it was offline.
    function connectorName(id) { return id > 0 ? "Connector " + id : "Connector unknown"; }

    function money(value) {
        return value === null || value === undefined ? NONE : data.currency + " " + number(value, 2);
    }

    // ---------------------------------------------------------------------
    // Tiles
    // ---------------------------------------------------------------------

    function tile(iconName, name, value, unit, extra) {
        var node = el("div", "tile");
        var head = el("div", "name", name);
        head.appendChild(badge(iconName, "info"));
        node.appendChild(head);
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
            revenue = tile("money", "Revenue this month", number(s.revenueMonth, 2), data.currency,
                s.unpricedMonth > 0 ? s.unpricedMonth + " session(s) without a cost not included" : null);
        } else if (data.priceSet) {
            revenue = tile("money", "Revenue this month", s.sessionsMonth > 0 ? NONE : number(0, 2), data.currency,
                s.unpricedMonth > 0 ? s.unpricedMonth + " session(s) without a cost" : null);
        } else {
            revenue = tile("money", "Revenue this month", NONE, null, "Price not set");
        }
        byId("tiles").replaceChildren(
            tile("station", "Chargers online", s.chargersOnline + " / " + s.chargersTotal),
            tile("bolt", "Active sessions", s.activeSessions),
            tile("battery", "Energy today", number(s.energyToday, 2), "kWh"),
            tile("calendar", "Energy this month", number(s.energyMonth, 2), "kWh"),
            tile("list", "Sessions this month", s.sessionsMonth),
            revenue
        );
    }

    // ---------------------------------------------------------------------
    // System overview: the figures of SteVe's former page "Home". Each one leads to its page.
    // ---------------------------------------------------------------------

    var lastOverview = null;

    // "value" is a number, or a list of [name, number]
    function linkTile(iconName, name, path, value) {
        var node = el("a", "tile");
        node.href = root.dataset.managerUrl + path;
        var head = el("div", "name", name);
        head.appendChild(badge(iconName, "info"));
        node.appendChild(head);
        if (!Array.isArray(value)) {
            node.appendChild(el("div", "value", number(value, 0)));
        } else if (value.length === 0) {
            node.appendChild(el("div", "value", NONE));
        } else {
            var dl = el("dl");
            value.forEach(function (v) { dl.append(el("dt", null, v[0]), el("dd", null, number(v[1], 0))); });
            node.appendChild(dl);
        }
        return node;
    }

    function renderOverview(o) {
        var current = JSON.stringify(o);
        if (current === lastOverview) { return; } // keeps the keyboard focus on the links
        lastOverview = current;
        byId("system").replaceChildren(
            linkTile("station", "Charge points", "chargepoints", o.numChargeBoxes),
            linkTile("card", "OCPP tags", "ocppTags", o.numOcppTags),
            linkTile("user", "Users", "users", o.numUsers),
            linkTile("clock", "Active reservations", "reservations", o.numReservations),
            linkTile("bolt", "Active transactions", "transactions", o.numTransactions),
            linkTile("link", "Connected charge points (JSON)", "home/ocppJsonStatus",
                [["OCPP 1.2", o.numOcpp12JChargeBoxes], ["OCPP 1.5", o.numOcpp15JChargeBoxes], ["OCPP 1.6", o.numOcpp16JChargeBoxes]]),
            linkTile("pulse", "Received heartbeats", "chargepoints",
                [["Today", o.heartbeatToday], ["Yesterday", o.heartbeatYesterday], ["Earlier", o.heartbeatEarlier]]),
            linkTile("plug", "Connector status", "home/connectorStatus", Object.entries(o.statusCountMap))
        );
    }

    // ---------------------------------------------------------------------
    // Connectors
    // ---------------------------------------------------------------------

    var STATUS = {
        Available: ["good", "check"],
        Preparing: ["info", "dots"],
        Charging: ["info", "bolt"],
        SuspendedEV: ["warn", "pause"],
        SuspendedEVSE: ["warn", "pause"],
        Finishing: ["info", "dots"],
        Reserved: ["warn", "clock"],
        Unavailable: ["", "minus"],
        Faulted: ["bad", "alert"]
    };

    function phases(list, unit, digits) {
        if (!list || list.length === 0) { return NONE; }
        return list.map(function (p) { return (p.phase ? p.phase + " " : "") + number(p.value, digits); }).join(" · ") + " " + unit;
    }

    function connectorCard(c) {
        var look = c.online ? (STATUS[c.status] || ["", "question"]) : ["bad", "cross"];
        var live = c.live;
        var card = el("div", "card " + look[0] + (c.online && c.status === "Charging" ? " charging" : ""));

        var head = el("div", "head");
        head.appendChild(badge(look[1], look[0]));
        var title = el("div");
        title.appendChild(el("strong", null, c.online ? c.status : "Offline"));
        title.appendChild(el("div", "soft", c.chargeBoxId + " · Connector " + c.connectorId));
        head.appendChild(title);
        if (live && live.powerKw !== null) {
            var power = el("div", "power", number(live.powerKw, 2));
            power.appendChild(el("span", "unit", " kW"));
            head.appendChild(power);
        }
        card.appendChild(head);

        if (live && live.stateOfCharge !== null) {
            var battery = el("div", "battery");
            var label = el("div", "bar");
            label.appendChild(el("span", "soft", "Battery"));
            label.appendChild(el("strong", null, number(live.stateOfCharge, 0) + " %"));
            battery.appendChild(label);
            var track = el("div", "track");
            var fill = el("div", "fill");
            fill.style.width = Math.max(0, Math.min(100, live.stateOfCharge)) + "%";
            track.appendChild(fill);
            battery.appendChild(track);
            card.appendChild(battery);
        }

        var dl = el("dl");
        function row(name, value) { dl.appendChild(el("dt", null, name)); dl.appendChild(el("dd", null, value)); }

        if (!c.online) { row("Last known status", c.status); }
        if (c.errorCode && c.errorCode !== "NoError") { row("Error", c.errorCode); }
        if (live) {
            if (live.powerKw === null) { row("Power", NONE); }
            row("Energy", live.energy === null ? NONE : number(live.energy, 2) + " kWh");
            row("Cost so far", live.cost === null && !data.priceSet ? "Price not set" : money(live.cost));
            row("Duration", duration(live.durationSeconds));
            row("Voltage", phases(live.voltage, "V", 0));
            row("Current", phases(live.current, "A", 1));
            if (live.currentOffered !== null) { row("Current offered", number(live.currentOffered, 1) + " A"); }
            row("Card", live.idTag);
            row("Started", live.startedAt);
        } else {
            row("Session", "None");
        }
        row("Status since", c.statusSince || NONE);
        card.appendChild(dl);

        if (live) {
            var age = live.readingAgeSeconds;
            var text = age === null ? "No readings for this session yet" : "Last reading " + duration(age) + " ago";
            card.appendChild(el("div", live.stale ? "note warn" : "soft reading",
                live.stale ? "⚠ " + text + ". The values may be out of date." : text));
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
            decorate(box.firstChild, "bolt");
            return;
        }

        var width = Math.max(280, box.clientWidth), height = 260;
        var y = axis(max);
        var left = 14 + 7 * Math.max.apply(null, y.ticks.map(function (t) { return number(t, y.digits).length; }));
        var top = 10, bottom = 24, right = 4;
        var plotHeight = height - top - bottom, band = (width - left - right) / buckets.length;
        var thickness = Math.min(36, Math.max(2, band * 0.68));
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

    var PERIODS = {
        daily: {title: "Energy per day, last 30 days (kWh)", head: "Day", label: dayLabel, axis: dayLabel, width: 52},
        monthly: {title: "Energy per month, last 12 months (kWh)", head: "Month", label: monthLabel, axis: shortMonth, width: 34}
    };

    function renderCharts(force) {
        var current = JSON.stringify([period, data[period]]);
        if (!force && current === lastCharts) { return; } // keeps an open tooltip
        lastCharts = current;
        var p = PERIODS[period];
        byId("chartTitle").textContent = p.title;
        byId("periodHead").textContent = p.head;
        columns(byId("chart"), data[period], p.label, p.axis, p.width);
        table(byId("chartTable"), data[period], p.label);
    }

    var switches = root.querySelectorAll("[data-period]");
    switches.forEach(function (button) {
        button.addEventListener("click", function () {
            period = button.dataset.period;
            switches.forEach(function (b) { b.setAttribute("aria-pressed", String(b === button)); });
            if (data) { renderCharts(false); }
        });
    });

    // ---------------------------------------------------------------------
    // Sessions
    // ---------------------------------------------------------------------

    function renderSessions() {
        byId("costHead").textContent = "Cost (" + data.currency + ")";
        byId("sessions").replaceChildren.apply(byId("sessions"), data.recentSessions.map(function (s) {
            return window.evSessionRow(s, root.dataset.transactionUrl);
        }));
        byId("sessionsBox").hidden = data.recentSessions.length === 0;
        byId("noSessions").hidden = data.recentSessions.length > 0;
    }

    // ---------------------------------------------------------------------
    // Live card log
    // ---------------------------------------------------------------------

    var CARD_ACTIONS = {
        Checked: ["good", "check", "Card accepted"],
        ChargingStarted: ["info", "bolt", "Charging started"],
        ChargingStopped: ["", "stop", "Charging stopped"]
    };
    var CARD_STATES = {
        Active: ["good", "check", "Registered"],
        Blocked: ["bad", "cross", "Blocked"],
        Expired: ["warn", "clock", "Expired"],
        Unknown: ["warn", "alert", "Not registered"]
    };
    var lastCards = null;
    var lastCardId = null; // null until the first answer, so that old entries are not marked as new

    function renderCards(entries) {
        var newest = entries.length > 0 ? entries[0].id : 0;
        var current = JSON.stringify(entries); // the state of a card can change without a new entry
        if (current === lastCards) { return; }
        lastCards = current;
        byId("cardLog").replaceChildren.apply(byId("cardLog"), entries.map(function (e) {
            var item = el("li", lastCardId !== null && e.id > lastCardId ? "new" : null);
            var action = CARD_ACTIONS[e.action] || ["", "card", e.action];
            item.appendChild(badge(action[1], action[0]));
            var text = el("div", "what");
            text.appendChild(el("strong", null, action[2]));
            text.appendChild(el("div", null, e.note ? e.note + " · " + e.idTag : e.idTag));
            text.appendChild(el("div", "soft", e.time + " · " + e.chargeBoxId + (e.connectorId === null ? "" : " · " + connectorName(e.connectorId))));
            item.appendChild(text);
            item.appendChild(chip(CARD_STATES[e.cardState] || ["", "question", e.cardState]));
            return item;
        }));
        byId("cardLog").hidden = entries.length === 0;
        byId("noCards").hidden = entries.length > 0;
        lastCardId = newest;
    }

    function refreshLive() {
        return evLive.json(root.dataset.liveUrl)
            .then(function (live) {
                renderCards(live.entries);
                byId("cardLogState").textContent = "";
                // a charger was connected or disconnected, or SteVe is back: do not wait for the next full update
                if (lost || (data && data.connectors.some(function (c) { return c.online !== live.online.includes(c.chargeBoxId); }))) {
                    refreshNow();
                }
            })
            .catch(function () {
                byId("cardLogState").textContent = "⚠ The live log is not updating. Trying again.";
                if (!lost) { refreshNow(); }
            });
    }

    // ---------------------------------------------------------------------
    // Refresh
    // ---------------------------------------------------------------------

    function decorate(box, name) { box.insertBefore(icon(name), box.firstChild); }

    function render() {
        byId("loaded").hidden = false; // before the charts, they need the width
        byId("updated").textContent = "Updated " + data.generatedAt + " (" + data.timeZone + ")";
        renderTiles();
        renderConnectors();
        renderCharts(false);
        renderSessions();
    }

    function refresh() {
        return Promise.all([evLive.json(root.dataset.url), evLive.json(root.dataset.overviewUrl)])
            .then(function (json) {
                data = json[0];
                lost = false;
                renderOverview(json[1]);
                render();
                byId("loaded").classList.remove("outdated");
                byId("connectionLost").hidden = true;
                byId("live").className = "live on";
            })
            .catch(function (e) {
                if (e.message === "signedOut") { location.reload(); return; } // leads to the sign-in page
                lost = true;
                byId("loaded").classList.add("outdated");
                byId("connectionLost").textContent = "Connection to SteVe lost. " + (data ? "The values below are from " + data.generatedAt + "." : "Trying again.");
                byId("connectionLost").hidden = false;
                byId("live").className = "live off";
            });
    }

    var resizeTimer;
    window.addEventListener("resize", function () {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function () { if (data) { renderCharts(true); } }, 150);
    });

    root.querySelectorAll("[data-icon]").forEach(function (box) { decorate(box, box.dataset.icon); });
    var refreshNow = evLive.repeat(refresh, REFRESH_MS);
    evLive.repeat(refreshLive, LIVE_REFRESH_MS);
})();
