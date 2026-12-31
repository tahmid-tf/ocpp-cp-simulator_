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
// The page "Charge": starts and stops charging with a password. Text from SteVe is only inserted as text.
(function () {
    "use strict";

    var REFRESH_MS = 3000;
    var HOLD_MS = 2000; // to confirm a stop
    var TIMEOUT_MS = 25000; // SteVe itself waits up to 15 seconds for the charger

    var STATES = {
        Ready: {kind: "good", text: "Ready"},
        PlugIn: {kind: "", text: "Plug in the cable"},
        Charging: {kind: "info", text: "Charging"},
        Busy: {kind: "warn", text: "In use or not available"},
        Offline: {kind: "bad", text: "Offline"}
    };

    function byId(id) { return document.getElementById(id); }

    var root = byId("charge"), password = byId("password"), submit = byId("submit");
    var connectors = [], currency = "", selected = null, busy = false, starting = null;

    // Tokens to stop the sessions that this browser started. Private windows may not allow to store them.
    var STORE = "chargeStopTokens";
    var tokens = {};
    try { tokens = JSON.parse(localStorage.getItem(STORE)) || {}; } catch (e) { /* the password works too */ }

    function setToken(k, token) {
        if (token) { tokens[k] = token; } else { delete tokens[k]; }
        try { localStorage.setItem(STORE, JSON.stringify(tokens)); } catch (e) { /* lost on reload */ }
    }

    function el(tag, className, text) {
        var e = document.createElement(tag);
        if (className) { e.className = className; }
        if (text !== undefined) { e.textContent = text; }
        return e;
    }

    function key(c) { return JSON.stringify([c.chargeBoxId, c.connectorId]); }
    function usable(c) { return c.state === "Ready" || c.state === "Charging"; }
    function current() { return connectors.find(function (c) { return key(c) === selected; }); }

    function show(kind, text) {
        byId("message").className = "note " + kind;
        byId("message").textContent = text;
        byId("message").hidden = !text;
    }

    function details(s) {
        var minutes = Math.floor(s.durationSeconds / 60);
        var parts = [minutes >= 60 ? Math.floor(minutes / 60) + " h " + (minutes % 60) + " min" : minutes + " min"];
        if (s.energy !== null) { parts.push(Number(s.energy).toFixed(2) + " kWh"); }
        if (s.powerKw !== null) { parts.push(Number(s.powerKw).toFixed(1) + " kW"); }
        if (s.cost !== null) { parts.push(currency + " " + Number(s.cost).toFixed(2)); }
        return parts.join(" · ");
    }

    function row(c, showCharger) {
        var label = el("label", "choice");
        var radio = el("input");
        radio.type = "radio";
        radio.name = "connector";
        radio.checked = key(c) === selected;
        radio.disabled = !usable(c) || busy;
        radio.dataset.key = key(c);
        radio.addEventListener("change", function () { selected = key(c); show("", ""); renderButton(); });

        var text = el("span", "choice-text");
        text.appendChild(el("strong", null, (showCharger ? c.chargeBoxId + " · " : "") + "Connector " + c.connectorId));
        if (c.session) { text.appendChild(el("span", "soft", details(c.session))); }
        label.append(radio, text, el("span", "chip " + STATES[c.state].kind, STATES[c.state].text));
        return label;
    }

    // Stopping needs no password on this device, so holding the button is the confirmation. Letting go earlier cancels it.
    var holdTimer = null;
    var pressed = false; // from the start of holding until the click that follows it, which must not do anything

    function isStop() { var c = current(); return !!c && c.state === "Charging"; }

    function cancelHold() {
        clearTimeout(holdTimer);
        holdTimer = null;
    }

    function startHold() {
        pressed = false;
        if (busy || holdTimer || !isStop() || !byId("form").checkValidity()) { return; }
        pressed = true; // keeps the message, because the button would move away from the pointer without it
        holdTimer = setTimeout(function () {
            cancelHold();
            if (navigator.vibrate) { navigator.vibrate(60); }
            send();
        }, HOLD_MS);
        renderButton();
    }

    function endHold() {
        if (!holdTimer) { return; }
        cancelHold();
        show("", "Not stopped. Hold the button until it is full.");
        renderButton();
    }

    function isPressKey(event) { return event.key === " " || event.key === "Enter"; }

    submit.style.setProperty("--hold", HOLD_MS + "ms");
    submit.addEventListener("pointerdown", function (event) {
        if (event.button !== 0) { return; }
        startHold();
        if (pressed && event.isTrusted) { submit.setPointerCapture(event.pointerId); } // the page may move while it is held
    });
    ["pointerup", "pointercancel", "pointerleave", "blur"].forEach(function (name) { submit.addEventListener(name, endHold); });
    submit.addEventListener("keydown", function (event) {
        if (!isPressKey(event)) { return; }
        if (event.repeat) { event.preventDefault(); return; }
        startHold();
        if (pressed) { event.preventDefault(); }
    });
    submit.addEventListener("keyup", function (event) {
        if (isPressKey(event) && pressed) { event.preventDefault(); pressed = false; endHold(); }
    });
    submit.addEventListener("click", function (event) { if (pressed) { event.preventDefault(); pressed = false; } });
    // no click follows when the button was disabled meanwhile, and Enter in this field is a click on the button too
    password.addEventListener("input", function () { pressed = false; });
    submit.addEventListener("contextmenu", function (event) { if (isStop()) { event.preventDefault(); } }); // long press on phones

    function renderButton() {
        var c = current();
        var stop = !!c && c.state === "Charging";
        submit.textContent = busy ? "Waiting for the charger…" : (stop ? (holdTimer ? "Keep holding…" : "Hold to stop charging") : "Start charging");
        if (!stop || busy) { cancelHold(); }
        submit.className = stop ? "danger hold" + (holdTimer ? " holding" : "") : "";
        submit.disabled = busy || !c || !usable(c);
        var needed = !(stop && tokens[key(c)]);
        byId("passwordRow").hidden = !needed;
        password.required = needed;
    }

    function render() {
        var c = current();
        if (!busy && (!c || !usable(c))) {
            var choices = connectors.filter(usable);
            selected = choices.length === 1 ? key(choices[0]) : null; // with several, the visitor has to choose
        }
        var showCharger = connectors.some(function (x) { return x.chargeBoxId !== connectors[0].chargeBoxId; });
        var focused = document.activeElement && document.activeElement.dataset.key;
        byId("connectors").replaceChildren.apply(byId("connectors"), connectors.map(function (x) { return row(x, showCharger); }));
        if (focused) {
            byId("connectors").querySelectorAll("input").forEach(function (i) { if (i.dataset.key === focused) { i.focus(); } });
        }
        renderButton();
    }

    var refresh = window.evLive.repeat(function () {
        return window.evLive.json(root.dataset.url + "data").then(function (data) {
            connectors = data.connectors;
            currency = data.currency;
            if (starting && connectors.some(function (c) { return key(c) === starting && c.state === "Charging"; })) {
                starting = null;
                show("good", "The session has started.");
            }
            byId("connection").hidden = true;
            byId("turnedOff").hidden = data.enabled;
            byId("form").hidden = !data.enabled;
            render();
        }).catch(function () {
            byId("connection").hidden = false;
            connectors.forEach(function (c) { c.state = "Offline"; c.session = null; });
            render();
        });
    }, REFRESH_MS);

    byId("form").addEventListener("submit", function (event) {
        event.preventDefault();
        if (isStop()) { // for example Enter in the password field
            show("", "Hold the button until it is full to stop charging.");
        } else {
            send();
        }
    });

    function send() {
        var c = current();
        if (busy || !c || !usable(c)) { return; }
        var action = c.state === "Charging" ? "stop" : "start";
        var k = key(c);
        var body = new URLSearchParams({chargeBoxId: c.chargeBoxId, connectorId: c.connectorId});
        if (action === "stop" && tokens[k]) { body.set("stopToken", tokens[k]); } else { body.set("password", password.value); }
        busy = true;
        starting = null;
        show("", "");
        render();

        fetch(root.dataset.url + action, {method: "POST", body: body, cache: "no-store", signal: AbortSignal.timeout(TIMEOUT_MS)})
            .then(function (response) {
                if (!response.ok) { throw new Error("status " + response.status); }
                return response.json();
            })
            .then(function (reply) {
                if (reply.stopToken) { setToken(k, reply.stopToken); }
                if (reply.response === "PasswordRequired") {
                    setToken(k, null);
                    show("warn", "Enter the password to stop this session.");
                } else if (reply.error) {
                    show("bad", reply.error);
                } else if (!reply.finished) {
                    show("warn", "The charger did not answer in time. Check its screen before you try again.");
                } else if (reply.response === "Accepted") {
                    password.value = "";
                    starting = action === "start" ? k : null;
                    show("good", action === "start" ? "The charger accepted it. Charging starts in a few seconds." : "Charging is being stopped.");
                } else {
                    show("bad", action === "start"
                        ? "The charger refused it. Check that the cable is plugged in."
                        : "The charger cannot stop yet, because it is still starting. Try again in half a minute.");
                }
            })
            .catch(function () { show("bad", "No answer from SteVe. Check the charger's screen before you try again."); })
            .finally(function () { busy = false; render(); refresh(); });
    }
})();
