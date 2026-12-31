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
// The page "Sessions". The server filters and sorts, this page only gets one page of the table at a time. The filters are
// in the address, so that they are still there after a reload or when coming back from the details of a session.
(function () {
    "use strict";

    var REFRESH_MS = 10000;
    var TYPING_MS = 350;
    var DEFAULTS = {sort: "Id", descending: "true", page: "1", pageSize: "25"};

    function byId(id) { return document.getElementById(id); }

    var root = byId("sessionsPage"), form = byId("filters");
    var fields = Array.from(form.elements).filter(function (f) { return f.name; });
    var view = Object.assign({}, DEFAULTS); // sort, descending, page, pageSize
    var shown = null; // what the table shows

    function readAddress() {
        var params = new URLSearchParams(location.search);
        Object.keys(DEFAULTS).forEach(function (k) { view[k] = params.get(k) || DEFAULTS[k]; });
        if (!byId("pageSize").querySelector('option[value="' + CSS.escape(view.pageSize) + '"]')) { view.pageSize = DEFAULTS.pageSize; }
        if (!document.querySelector('[data-sort="' + CSS.escape(view.sort) + '"]')) { view.sort = DEFAULTS.sort; }
        if (!/^[0-9]{1,8}$/.test(view.page)) { view.page = DEFAULTS.page; }
        fields.forEach(function (f) {
            f.value = params.get(f.name) || "";
            if (f.selectedIndex === -1) { f.value = ""; } // an unknown value
        });
        byId("pageSize").value = view.pageSize;
    }

    function filterParams() {
        var params = new URLSearchParams();
        fields.forEach(function (f) { if (f.value.trim()) { params.set(f.name, f.value.trim()); } });
        return params;
    }

    function allParams() {
        var params = filterParams();
        Object.keys(DEFAULTS).forEach(function (k) { if (view[k] !== DEFAULTS[k]) { params.set(k, view[k]); } });
        return params.toString();
    }

    function renderHead() {
        document.querySelectorAll("[data-sort]").forEach(function (button) {
            var active = button.dataset.sort === view.sort;
            var th = button.parentElement;
            if (active) { th.setAttribute("aria-sort", view.descending === "true" ? "descending" : "ascending"); } else { th.removeAttribute("aria-sort"); }
        });
        byId("reset").hidden = filterParams().toString() === "";
    }

    function render(data) {
        var current = JSON.stringify(data);
        if (current === shown) { return; } // keeps the focus and a selection of text
        shown = current;
        byId("costHead").textContent = "Cost (" + data.currency + ")";
        byId("rows").replaceChildren.apply(byId("rows"), data.sessions.map(function (s) {
            return window.evSessionRow(s, root.dataset.transactionUrl);
        }));
        var empty = data.total === 0;
        byId("tableBox").hidden = empty;
        byId("pager").hidden = empty;
        byId("empty").hidden = !empty;
        byId("emptyText").textContent = filterParams().toString() ? "No session matches these filters." : "No charging sessions yet.";

        var first = (data.page - 1) * data.pageSize + 1;
        var n = function (v) { return v.toLocaleString("en-US"); };
        byId("range").textContent = n(first) + "–" + n(first + data.sessions.length - 1) + " of " + n(data.total) + (data.total === 1 ? " session" : " sessions");
        byId("pageInfo").textContent = "Page " + n(data.page) + " of " + n(data.pageCount);
        [["first", 1], ["previous", data.page - 1], ["next", data.page + 1], ["last", data.pageCount]].forEach(function (p) {
            byId(p[0]).dataset.page = p[1];
            byId(p[0]).disabled = p[1] < 1 || p[1] > data.pageCount || p[1] === data.page;
        });
    }

    function load() {
        var query = allParams();
        return window.evLive.json(root.dataset.url + (query ? "?" + query : ""))
            .then(function (data) {
                if (query !== allParams()) { return; } // changed meanwhile, the next answer is on its way
                view.page = String(data.page);
                saveAddress();
                render(data);
                byId("connectionLost").hidden = true;
                byId("tableBox").classList.remove("outdated");
            })
            .catch(function (e) {
                if (e.message === "signedOut") { location.reload(); return; } // leads to the sign-in page
                if (query !== allParams()) { return; }
                byId("connectionLost").hidden = false;
                byId("tableBox").classList.add("outdated");
            });
    }

    function saveAddress() {
        var query = allParams();
        history.replaceState(null, "", location.pathname + (query ? "?" + query : ""));
    }

    function changed(page) {
        clearTimeout(typing);
        view.page = String(page || 1);
        renderHead();
        saveAddress();
        byId("tableBox").classList.add("outdated"); // until the answer is there
        refresh();
    }

    var typing;
    form.addEventListener("submit", function (event) { event.preventDefault(); changed(); });
    form.addEventListener("input", function (event) {
        clearTimeout(typing);
        // also dates, because browsers report every digit of the year
        typing = setTimeout(changed, event.target.tagName === "SELECT" ? 0 : TYPING_MS);
    });
    byId("reset").addEventListener("click", function () {
        fields.forEach(function (f) { f.value = ""; });
        changed();
        form.elements.search.focus();
    });
    byId("pageSize").addEventListener("change", function () { view.pageSize = byId("pageSize").value; changed(); });
    ["first", "previous", "next", "last"].forEach(function (id) {
        byId(id).addEventListener("click", function () { changed(byId(id).dataset.page); });
    });
    document.querySelectorAll("[data-sort]").forEach(function (button) {
        button.addEventListener("click", function () {
            var same = view.sort === button.dataset.sort;
            view.descending = String(same ? view.descending !== "true" : true);
            view.sort = button.dataset.sort;
            changed();
        });
    });

    readAddress();
    renderHead();
    var refresh = window.evLive.repeat(load, REFRESH_MS);
})();
