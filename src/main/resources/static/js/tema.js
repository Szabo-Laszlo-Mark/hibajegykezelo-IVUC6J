(function () {
    var mentett = localStorage.getItem("tema");
    if (mentett !== "vilagos") {
        document.documentElement.setAttribute("data-tema", "sotet");
    }
})();

function temaValtas() {
    var html = document.documentElement;
    var jelenlegi = html.getAttribute("data-tema");
    var uj = jelenlegi === "sotet" ? "vilagos" : "sotet";
    if (uj === "sotet") {
        html.setAttribute("data-tema", "sotet");
    } else {
        html.removeAttribute("data-tema");
    }
    localStorage.setItem("tema", uj);
    frissitTemaGomb();
}

function frissitTemaGomb() {
    var sotet = document.documentElement.getAttribute("data-tema") === "sotet";
    var gombok = document.querySelectorAll("[data-tema-gomb]");
    gombok.forEach(function (gomb) {
        gomb.setAttribute("aria-pressed", sotet ? "true" : "false");
    });
}

document.addEventListener("DOMContentLoaded", frissitTemaGomb);
