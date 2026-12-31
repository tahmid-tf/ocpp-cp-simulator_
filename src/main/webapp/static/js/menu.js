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
// The menu at the top of every page: marks the current page, and opens the submenus by click, tap and keyboard.
document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    var nav = document.getElementById("nav");
    var menuButton = document.getElementById("menuButton");
    if (!nav || !menuButton) { return; }

    function toggle(node, button, open) {
        node.classList.toggle("open", open);
        button.setAttribute("aria-expanded", String(open));
    }

    function closeSubmenus(except) {
        nav.querySelectorAll("li.open").forEach(function (li) {
            if (li !== except) { toggle(li, li.querySelector("button"), false); }
        });
    }

    // The longest address that the current one starts with, so that detail pages mark their list
    var best = null;
    nav.querySelectorAll("a[href]").forEach(function (a) {
        var path = a.pathname;
        var matches = location.pathname === path || location.pathname.indexOf(path + "/") === 0;
        if (matches && (!best || path.length > best.pathname.length)) { best = a; }
    });
    if (best) {
        best.setAttribute("aria-current", "page");
        for (var li = best.closest("li"); li; li = li.parentElement.closest("li")) { li.classList.add("current"); }
    }

    menuButton.addEventListener("click", function () { toggle(nav, menuButton, !nav.classList.contains("open")); });
    nav.querySelectorAll("li > button").forEach(function (button) {
        button.addEventListener("click", function () {
            var li = button.parentElement;
            closeSubmenus(li);
            toggle(li, button, !li.classList.contains("open"));
        });
    });
    document.addEventListener("click", function (event) {
        if (!nav.contains(event.target)) { closeSubmenus(null); }
    });
    document.addEventListener("keydown", function (event) {
        if (event.key !== "Escape") { return; }
        var open = nav.querySelector("li.open");
        if (open) {
            closeSubmenus(null);
            open.querySelector("button").focus();
        } else if (nav.classList.contains("open")) {
            toggle(nav, menuButton, false);
            menuButton.focus();
        }
    });
});
