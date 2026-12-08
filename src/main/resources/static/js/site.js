// Small progressive enhancements for the demo card. The page works without this file.
(function () {
  var card = document.querySelector("[data-demo]");
  if (!card) return;

  var tablist = card.querySelector("[role=tablist]");
  var tabs = Array.prototype.slice.call(card.querySelectorAll("[role=tab]"));
  tablist.hidden = false;

  function select(tab) {
    tabs.forEach(function (t) {
      var on = t === tab;
      t.setAttribute("aria-selected", on ? "true" : "false");
      t.tabIndex = on ? 0 : -1;
      document.getElementById(t.getAttribute("aria-controls")).hidden = !on;
    });
  }

  tabs.forEach(function (tab, i) {
    tab.addEventListener("click", function () { select(tab); });
    tab.addEventListener("keydown", function (e) {
      if (e.key !== "ArrowRight" && e.key !== "ArrowLeft") return;
      var next = tabs[(i + (e.key === "ArrowRight" ? 1 : tabs.length - 1)) % tabs.length];
      select(next);
      next.focus();
    });
  });

  var clubs = Array.prototype.slice.call(card.querySelectorAll(".club:not([disabled])"));
  clubs.forEach(function (club) {
    club.addEventListener("click", function () {
      clubs.forEach(function (c) {
        var on = c === club;
        var tag = c.querySelector(".tag");
        c.setAttribute("aria-pressed", on ? "true" : "false");
        tag.textContent = on ? "Your pick" : tag.getAttribute("data-seats");
      });
    });
  });
})();
