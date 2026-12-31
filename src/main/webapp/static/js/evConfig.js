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
// Sends the commands of the page "EV Configuration" and shows what the charger really answered.
(function () {
    "use strict";

    var POLL_MS = 700;
    var TIMEOUT_MS = 30000;
    var STATE_REFRESH_MS = 3000;
    var STORE = "evConfigResult";

    var root = document.getElementById("evConfig");
    var box = document.getElementById("commandResult");
    var busy = false;

    var GOOD = {
        OK: "Settings read from the charger.",
        Accepted: "The charger accepted it.",
        Unlocked: "The connector is unlocked.",
        Scheduled: "The charger will do it when the running session ends.",
        RebootRequired: "The charger accepted it, but needs a restart before it applies."
    };

    function show(kind, text) {
        box.className = "note " + kind;
        box.textContent = text;
        box.hidden = false;
    }

    // Reloads, because lists and values on the page have changed. The message survives it.
    function reloadWith(kind, text) {
        sessionStorage.setItem(STORE, JSON.stringify({kind: kind, text: text}));
        setTimeout(function () { location.reload(); }, 1500); // after a change, SteVe reads the settings again
    }

    function request(url, options) {
        return fetch(url, Object.assign({credentials: "same-origin", cache: "no-store"}, options)).then(function (response) {
            var isJson = (response.headers.get("Content-Type") || "").indexOf("json") >= 0;
            if (!response.ok || !isJson) {
                throw new Error(response.redirected || response.status === 403
                    ? "You are signed out. Reload the page to sign in again."
                    : "SteVe could not process this. See the SteVe log.");
            }
            return response.json();
        });
    }

    function finish() {
        busy = false;
        document.querySelectorAll("form.command button").forEach(function (b) { b.disabled = b.dataset.wasDisabled === "true"; });
    }

    function handle(label, reply, deadline) {
        if (reply.error) {
            show("bad", label + ": " + reply.error);
            finish();
        } else if (reply.finished) {
            var good = GOOD[reply.response];
            if (good) {
                show(reply.response === "RebootRequired" ? "warn" : "good", label + ": " + good);
                reloadWith(box.classList.contains("warn") ? "warn" : "good", label + ": " + good);
            } else {
                show("bad", label + ": the charger answered “" + reply.response + "”.");
                finish();
            }
        } else if (Date.now() > deadline) {
            show("warn", label + ": no reply from the charger. It is not known whether it was applied.");
            finish();
        } else {
            setTimeout(function () {
                request(root.dataset.commandUrl + reply.taskId).then(function (next) { handle(label, next, deadline); }).catch(failed);
            }, POLL_MS);
        }
    }

    function failed(e) {
        show("bad", e.message);
        finish();
    }

    function send(form) {
        if (busy) { return; }
        busy = true;
        var label = form.querySelector("button").textContent;
        var body = new URLSearchParams(new FormData(form));
        document.querySelectorAll("form.command button").forEach(function (b) {
            b.dataset.wasDisabled = b.disabled;
            b.disabled = true;
        });
        show("", label + ": waiting for the charger…");
        request(form.action, {method: "POST", body: body})
            .then(function (reply) { handle(label, reply, Date.now() + TIMEOUT_MS); })
            .catch(failed);
    }

    // The question is part of the page, because some browsers suppress window.confirm() and answer "Cancel".
    var dialog = document.getElementById("confirmDialog");
    var confirmOk = document.getElementById("confirmOk");
    var confirmed = null;

    function ask(form) {
        var button = form.querySelector("button");
        confirmed = function () {
            if (form.classList.contains("command")) { send(form); } else { form.submit(); }
        };
        document.getElementById("confirmText").textContent = form.dataset.confirm;
        confirmOk.textContent = button.textContent;
        confirmOk.className = button.classList.contains("danger") ? "danger" : "";
        dialog.showModal();
    }

    confirmOk.addEventListener("click", function () {
        var action = confirmed;
        dialog.close();
        if (action) { action(); }
    });
    document.getElementById("confirmCancel").addEventListener("click", function () { dialog.close(); });
    dialog.addEventListener("close", function () { confirmed = null; });

    document.querySelectorAll("form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (form.dataset.confirm) {
                event.preventDefault();
                if (!busy) { ask(form); }
            } else if (form.classList.contains("command")) {
                event.preventDefault();
                send(form);
            }
        });
    });

    var select = document.getElementById("stationSelect");
    if (select) { select.addEventListener("change", function () { select.form.submit(); }); }

    document.querySelectorAll(".useCard").forEach(function (button) {
        button.addEventListener("click", function () {
            var input = document.getElementById("newCard");
            input.value = button.dataset.card;
            input.form.elements.note.focus();
        });
    });

    // The buttons depend on whether the charger is online. Reloads for that, but never while something is typed or running.
    var state = document.getElementById("stationState");
    var edited = false;
    root.addEventListener("input", function () { edited = true; });

    function refreshState() {
        return evLive.json(root.dataset.liveUrl).then(function (live) {
            var online = live.online.includes(state.dataset.station);
            if (String(online) === state.dataset.online) { return; }
            state.dataset.online = online;
            state.className = "chip " + (online ? "good" : "bad");
            state.textContent = online ? "✓ Online" : "✕ Offline";
            if (busy) { return; }
            if (edited || dialog.open) {
                show(online ? "good" : "warn", "The charger is " + (online ? "online again" : "offline now") + ". Reload the page to update the buttons.");
            } else {
                location.reload();
            }
        }).catch(function () { }); // the next one may work
    }
    if (state) { evLive.repeat(refreshState, STATE_REFRESH_MS); }

    var stored = sessionStorage.getItem(STORE);
    if (stored) {
        sessionStorage.removeItem(STORE);
        var result = JSON.parse(stored);
        show(result.kind, result.text);
    }
})();
