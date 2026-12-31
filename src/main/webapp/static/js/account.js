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
// The page "Account": tells about a typo before anything is sent. The server checks it again.
(function () {
    "use strict";

    var fields = document.getElementById("accountForm").elements;

    function check() {
        var same = fields.newPassword.value === fields.repeatedPassword.value;
        fields.repeatedPassword.setCustomValidity(same ? "" : "The two new passwords are not the same");
    }

    fields.newPassword.addEventListener("input", check);
    fields.repeatedPassword.addEventListener("input", check);
})();
