/**
 * Book of Starforge page setup, written to work from file:// as well as from a web server.
 * Material's own palette toggle depends on storage that browsers may block for file:// pages, so the
 * toggle radios are wired here directly; Mermaid diagrams are drawn (and redrawn on a scheme change)
 * from the vendored assets/mermaid.min.js, so no network is needed.
 */
(function () {
  "use strict";

  var STORAGE_KEY = "starforge-book-palette";
  var diagramSources = null;

  function darkSchemeActive() {
    var scheme = document.body.getAttribute("data-md-color-scheme");
    if (scheme) {
      return scheme === "slate";
    }
    return window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
  }

  function rememberDiagramSources(diagrams) {
    if (diagramSources === null) {
      diagramSources = [];
      for (var i = 0; i < diagrams.length; i++) {
        diagramSources.push(diagrams[i].textContent);
      }
    }
  }

  function drawDiagrams() {
    if (!window.mermaid) {
      return;
    }
    var diagrams = document.querySelectorAll("div.mermaid");
    if (diagrams.length === 0) {
      return;
    }
    rememberDiagramSources(diagrams);
    for (var i = 0; i < diagrams.length; i++) {
      diagrams[i].removeAttribute("data-processed");
      diagrams[i].textContent = diagramSources[i];
    }
    window.mermaid.initialize({ startOnLoad: false, theme: darkSchemeActive() ? "dark" : "default" });
    window.mermaid.run({ nodes: diagrams }).catch(function () {});
  }

  function storeChoice(radioId) {
    try {
      window.localStorage.setItem(STORAGE_KEY, radioId);
    } catch (blocked) {
      return;
    }
  }

  function storedChoice() {
    try {
      return window.localStorage.getItem(STORAGE_KEY);
    } catch (blocked) {
      return null;
    }
  }

  function applyPalette(radio) {
    ["scheme", "primary", "accent"].forEach(function (part) {
      var value = radio.getAttribute("data-md-color-" + part);
      if (value !== null) {
        document.body.setAttribute("data-md-color-" + part, value);
      }
    });
    var labels = document.querySelectorAll('label[for^="__palette"]');
    for (var i = 0; i < labels.length; i++) {
      labels[i].hidden = labels[i].getAttribute("for") === radio.id;
    }
    storeChoice(radio.id);
  }

  function radioMatchingBody(radios) {
    var scheme = document.body.getAttribute("data-md-color-scheme");
    for (var i = 0; i < radios.length; i++) {
      if (radios[i].getAttribute("data-md-color-scheme") === scheme) {
        return radios[i];
      }
    }
    return radios[0];
  }

  function wirePaletteToggle() {
    var radios = document.querySelectorAll('input[name="__palette"]');
    if (radios.length === 0) {
      return;
    }
    radios.forEach(function (radio) {
      radio.addEventListener("change", function () {
        if (radio.checked) {
          applyPalette(radio);
        }
      });
    });
    var savedId = storedChoice();
    var chosen = (savedId && document.getElementById(savedId)) || radioMatchingBody(radios);
    chosen.checked = true;
    applyPalette(chosen);
  }

  function start() {
    wirePaletteToggle();
    drawDiagrams();
    new MutationObserver(drawDiagrams).observe(document.body, {
      attributes: true,
      attributeFilter: ["data-md-color-scheme"],
    });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", start);
  } else {
    start();
  }
})();
