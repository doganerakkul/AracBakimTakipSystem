(function () {
    "use strict";

    var SESSION_KEY = "abts_session";
    var PUBLIC_PAGES = ["giris.html"];
    var ROLE_GUARDS = {
        "admin-kullanicilar.html": ["ADMIN"],
        "raporlar.html": ["ADMIN", "MAINTENANCE", "DRIVER"],
        "bakim-ekle.html": ["ADMIN", "MAINTENANCE"],
        "ariza-ekle.html": ["ADMIN", "MAINTENANCE"],
        "kaza-ekle.html": ["ADMIN", "MAINTENANCE"]
    };

    function getPageName() {
        var path = window.location.pathname || "";
        var page = path.split("/").pop() || "";
        return page || "index.html";
    }

    function readJson(key) {
        try {
            var value = localStorage.getItem(key);
            return value ? JSON.parse(value) : null;
        } catch (err) {
            return null;
        }
    }

    function writeJson(key, value) {
        localStorage.setItem(key, JSON.stringify(value));
    }

    function clearKey(key) {
        localStorage.removeItem(key);
    }

    function getSession() {
        return readJson(SESSION_KEY);
    }

    function setSession(session) {
        if (!session) return;
        var payload = {
            id: session.id || null,
            email: session.email || "",
            role: session.role || "",
            fullName: session.fullName || "",
            createdAt: session.createdAt || new Date().toISOString()
        };
        writeJson(SESSION_KEY, payload);
    }

    function clearSession() {
        clearKey(SESSION_KEY);
    }

    function parseRoles(value) {
        if (!value) return [];
        return value.split(",").map(function (item) {
            return item.trim().toUpperCase();
        }).filter(Boolean);
    }

    function roleAllowed(roles, role) {
        if (!roles || !roles.length) return true;
        if (!role) return false;
        return roles.indexOf(String(role).toUpperCase()) !== -1;
    }

    function roleLabel(role) {
        if (role === "ADMIN") return "Admin";
        if (role === "MAINTENANCE") return "Servis";
        if (role === "DRIVER") return "M\u00fc\u015fteri";
        if (role === "GUEST") return "Misafir";
        return role || "";
    }

    var pageName = getPageName();
    var session = getSession();
    var isPublic = PUBLIC_PAGES.indexOf(pageName) !== -1;
    var requiredRoles = ROLE_GUARDS[pageName];

    if (!isPublic && !session) {
        window.location.replace("giris.html");
        return;
    }

    if (session && requiredRoles && !roleAllowed(requiredRoles, session.role)) {
        window.location.replace("index.html");
        return;
    }

    if (session && isPublic) {
        window.location.replace("index.html");
        return;
    }

    document.addEventListener("DOMContentLoaded", function () {
        var role = session ? session.role : "";
        var restricted = document.querySelectorAll("[data-role]");
        for (var i = 0; i < restricted.length; i++) {
            var el = restricted[i];
            var roles = parseRoles(el.getAttribute("data-role"));
            if (!roleAllowed(roles, role)) {
                el.classList.add("hidden");
            }
        }

        if (session) {
            var profile = document.createElement("div");
            profile.className = "profile-menu";

            var button = document.createElement("button");
            button.type = "button";
            button.className = "profile-button";
            var initials = (session.fullName || session.email || "?")
                .split(" ")
                .map(function (part) { return part.charAt(0); })
                .join("")
                .slice(0, 2)
                .toUpperCase();
            button.textContent = initials || "AB";

            var menu = document.createElement("div");
            menu.className = "profile-dropdown hidden";
            menu.innerHTML = [
                '<div class="profile-name">' + (session.fullName || "Kullanici") + "</div>",
                '<div class="profile-role">' + roleLabel(session.role) + "</div>",
                '<button type="button" class="profile-logout">Cikis Yap</button>'
            ].join("");

            button.addEventListener("click", function () {
                menu.classList.toggle("hidden");
            });

            menu.querySelector(".profile-logout").addEventListener("click", function () {
                clearSession();
                window.location.href = "giris.html";
            });

            document.addEventListener("click", function (event) {
                if (!profile.contains(event.target)) {
                    menu.classList.add("hidden");
                }
            });

            profile.appendChild(button);
            profile.appendChild(menu);

            var navTarget = document.getElementById("navbarUser");
            if (navTarget) {
                profile.classList.add("in-navbar");
                navTarget.appendChild(profile);
            } else {
                document.body.appendChild(profile);
            }
        }
    });

    window.ABTS_AUTH = {
        getSession: getSession,
        setSession: setSession,
        clearSession: clearSession
    };
})();
