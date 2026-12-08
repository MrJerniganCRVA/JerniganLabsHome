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

// Contact form: submit in place and show errors next to fields.
// Without JavaScript the form still posts to /api/contact and comes back to /?sent=1 or /?error=1.
(function () {
  var form = document.getElementById("contact-form");
  if (!form) return;
  var sent = document.getElementById("contact-sent");
  var formError = document.getElementById("form-error");

  function showSent() {
    form.hidden = true;
    sent.hidden = false;
    sent.setAttribute("tabindex", "-1");
    sent.focus();
  }

  function showError(text) {
    formError.textContent = text;
    formError.hidden = false;
  }

  function clearErrors() {
    formError.hidden = true;
    form.querySelectorAll("[data-error-for]").forEach(function (el) { el.textContent = ""; });
    form.querySelectorAll("[aria-invalid]").forEach(function (el) { el.removeAttribute("aria-invalid"); });
  }

  var params = new URLSearchParams(location.search);
  if (params.get("sent")) showSent();
  if (params.get("error")) showError("Something about that didn't go through. Please check the form and try again.");

  form.addEventListener("submit", function (e) {
    e.preventDefault();
    clearErrors();
    var button = form.querySelector("button[type=submit]");
    button.disabled = true;
    fetch(form.action, { method: "POST", body: new FormData(form), headers: { Accept: "application/json" } })
      .then(function (res) { return res.json(); })
      .then(function (data) {
        if (data.ok) return showSent();
        if (data.errors) {
          var first = null;
          Object.keys(data.errors).forEach(function (field) {
            var slot = form.querySelector('[data-error-for="' + field + '"]');
            var input = form.elements[field];
            if (slot) slot.textContent = data.errors[field];
            if (input && input.setAttribute) { input.setAttribute("aria-invalid", "true"); first = first || input; }
          });
          showError("Please fix the highlighted fields below.");
          if (first) first.focus();
        } else {
          showError(data.error || "Something went wrong. Please email hello@jerniganlabs.com.");
        }
      })
      .catch(function () { showError("Couldn't reach the server. Please email hello@jerniganlabs.com."); })
      .finally(function () { button.disabled = false; });
  });
})();
