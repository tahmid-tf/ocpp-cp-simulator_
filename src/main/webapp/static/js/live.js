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
// Keeps a page up to date. Browsers slow down the timers of tabs in the background, so it also asks again at once when
// the tab is shown or the network of this device is back.
(function () {
    "use strict";

    var TIMEOUT_MS = 8000; // without it, one request that hangs would stop all further updates

    window.evLive = {
        // Runs the task again and again, "ms" after it has finished. Returns a function that runs it now.
        repeat: function (task, ms) {
            var timer, running = false, again = false;
            function run() {
                clearTimeout(timer);
                if (running) { again = true; return; }
                running = true;
                task().finally(function () {
                    running = false;
                    timer = setTimeout(run, again ? 0 : ms);
                    again = false;
                });
            }
            document.addEventListener("visibilitychange", function () { if (!document.hidden) { run(); } });
            window.addEventListener("online", run);
            run();
            return run;
        },

        json: function (url) {
            return fetch(url, {credentials: "same-origin", cache: "no-store", headers: {Accept: "application/json"},
                signal: AbortSignal.timeout(TIMEOUT_MS)}).then(function (response) {
                if (response.redirected) { throw new Error("signedOut"); }
                if (!response.ok) { throw new Error("status " + response.status); }
                return response.json();
            });
        }
    };
})();
