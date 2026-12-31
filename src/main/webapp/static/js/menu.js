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
// The menu of every page: marks the current page, opens the submenus, and on narrow screens the menu itself.
document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    var nav = document.getElementById("nav");
    var menuButton = document.getElementById("menuButton");
    if (!nav || !menuButton) { return; }

    function toggle(node, button, open) {
        node.classList.toggle("open", open);
        button.setAttribute("aria-expanded", String(open));
    }

    // The longest address that the current one starts with, so that detail pages mark their list
    var best = null;
    nav.querySelectorAll("a[href]").forEach(function (a) {
        var path = a.pathname;
        var matches = [path, a.dataset.also].some(function (p) { // "also": where the pages behind it are
            return p && (location.pathname === p || location.pathname.indexOf(p + "/") === 0);
        });
        if (matches && (!best || path.length > best.pathname.length)) { best = a; }
    });
    if (best) {
        best.setAttribute("aria-current", "page");
        for (var li = best.closest("li"); li; li = li.parentElement.closest("li")) { li.classList.add("current"); }
        var submenu = best.closest("ul").parentElement;
        if (submenu.parentElement === nav) { toggle(submenu, submenu.querySelector("button"), true); }
    }
    markSections();

    menuButton.addEventListener("click", function () { toggle(nav, menuButton, !nav.classList.contains("open")); });
    nav.querySelectorAll("li > button").forEach(function (button) {
        button.addEventListener("click", function () {
            toggle(button.parentElement, button, !button.parentElement.classList.contains("open"));
        });
    });
    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape" && nav.classList.contains("open")) {
            toggle(nav, menuButton, false);
            menuButton.focus();
        }
    });

    // "EV Configuration" is one long page. Marks the section that is at the top of the window.
    function markSections() {
        var links = Array.from(document.querySelectorAll("#navSections a")).filter(function (a) {
            return a.pathname === location.pathname;
        });
        var sections = [];
        links.forEach(function (a) {
            var heading = document.getElementById(a.hash.slice(1));
            a.parentElement.hidden = !heading; // some need a charger
            a.setAttribute("href", a.hash); // keeps the selected charger in the address
            if (heading) { sections.push({link: a, heading: heading}); }
        });
        if (sections.length === 0) { return; }

        var clicked = null; // the last sections cannot be scrolled to the top
        function update() {
            var current = null;
            sections.forEach(function (s) { if (s.heading.getBoundingClientRect().top < 120) { current = s; } });
            sections.forEach(function (s) {
                if (s === (clicked || current)) { s.link.setAttribute("aria-current", "true"); } else { s.link.removeAttribute("aria-current"); }
            });
        }
        sections.forEach(function (s) {
            s.link.addEventListener("click", function () { clicked = s; update(); });
        });
        ["wheel", "touchmove", "keydown"].forEach(function (name) {
            window.addEventListener(name, function () { clicked = null; }, {passive: true});
        });
        window.addEventListener("scroll", update, {passive: true});
        update();
    }
});
