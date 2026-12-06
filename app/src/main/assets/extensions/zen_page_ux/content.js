(function () {
  "use strict";
  if (window.__zenPageUxInitialized) return;
  window.__zenPageUxInitialized = true;

  var SCROLL_KEY_PREFIX = "__zen_scroll_v1:";
  var userInteracted = false;
  var restoredDone = false;
  var currentMuted = false;
  var currentPip = false;
  var pipEnteredAt = 0;
  var pipTransitionAt = 0;
  var lastUserPauseClickAt = 0;
  var lastReportedTop = true;
  var bgPort = null;
  var injectedJsHashSet = new Set();

  function normalizeUrl(raw) {
    try {
      var u = new URL(raw || window.location.href);
      var clean = u.origin + u.pathname + u.search;
      if (clean.length > 8 && clean.endsWith("/")) clean = clean.slice(0, -1);
      return clean;
    } catch (e) {
      return String(raw || window.location.href).split("#")[0];
    }
  }

  function storageKey() {
    return SCROLL_KEY_PREFIX + normalizeUrl(window.location.href);
  }

  function connectPort() {
    try {
      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.connect) {
        bgPort = browser.runtime.connect({ name: "zen-page-ux-content" });
        bgPort.onMessage.addListener(handleHostMessage);
      }
    } catch (e) {}
  }

  function sendToHost(msg) {
    try {
      if (bgPort) {
        bgPort.postMessage(msg);
        return;
      }
      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendMessage) {
        browser.runtime.sendMessage(msg).catch(function () {});
      }
    } catch (e) {}
  }

  function readLocalScrollY() {
    try {
      var v = parseInt(localStorage.getItem(storageKey()) || "0", 10);
      return isNaN(v) || v < 0 ? 0 : v;
    } catch (e) {
      return 0;
    }
  }

  function saveScrollNow() {
    try {
      var y = Math.round(window.scrollY || document.documentElement.scrollTop || 0);
      if (y < 0) y = 0;
      localStorage.setItem(storageKey(), String(y));
      sendToHost({ type: "saveScroll", url: window.location.href, y: y });
      var atTop = y <= 4;
      if (atTop !== lastReportedTop) {
        lastReportedTop = atTop;
        sendToHost({ type: "topState", atTop: atTop, url: window.location.href });
      }
    } catch (e) {}
  }

  function attemptRestoreTo(targetY) {
    if (userInteracted || targetY <= 2) return;
    if (window.location.hash && window.location.hash.length > 1) return;
    try {
      var delays = [0, 60, 180, 420, 850, 1500, 2400];
      delays.forEach(function (ms) {
        setTimeout(function () {
          if (userInteracted || restoredDone) return;
          var cur = window.scrollY || document.documentElement.scrollTop || 0;
          if (Math.abs(cur - targetY) <= 8) {
            restoredDone = true;
            return;
          }
          var maxScroll = Math.max(0, (document.documentElement.scrollHeight || 0) - window.innerHeight);
          if (maxScroll >= targetY - 12 || ms >= 1500) {
            window.scrollTo({ top: Math.min(targetY, maxScroll > 0 ? maxScroll : targetY), behavior: "instant" });
          }
        }, ms);
      });
    } catch (e) {}
  }

  function queryAndRestoreScroll() {
    var localY = readLocalScrollY();
    if (localY > 2) attemptRestoreTo(localY);
    try {
      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendMessage) {
        browser.runtime.sendMessage({ type: "getScroll", url: window.location.href })
          .then(function (resp) {
            var nativeY = resp && typeof resp.y === "number" ? resp.y : 0;
            if (nativeY > 2 && !userInteracted) {
              attemptRestoreTo(nativeY);
            }
          })
          .catch(function () {});
      }
    } catch (e) {}
  }

  // Mark manual user scroll so automatic restoration stops immediately when the user interacts
  function markUserInteract() {
    userInteracted = true;
  }
  window.addEventListener("touchstart", markUserInteract, { passive: true, capture: true });
  window.addEventListener("wheel", markUserInteract, { passive: true, capture: true });
  window.addEventListener("keydown", function (e) {
    if (["ArrowDown", "ArrowUp", "PageDown", "PageUp", "Space", "Home", "End"].includes(e.code)) {
      markUserInteract();
    }
  }, { passive: true, capture: true });

  var scrollDebounce = null;
  window.addEventListener("scroll", function () {
    var atTop = (window.scrollY || document.documentElement.scrollTop || 0) <= 4;
    if (atTop !== lastReportedTop) {
      lastReportedTop = atTop;
      sendToHost({ type: "topState", atTop: atTop, url: window.location.href });
    }
    clearTimeout(scrollDebounce);
    scrollDebounce = setTimeout(saveScrollNow, 180);
  }, { passive: true, capture: true });

  window.addEventListener("pagehide", saveScrollNow, true);
  window.addEventListener("beforeunload", saveScrollNow, true);
  document.addEventListener("visibilitychange", function () {
    if (document.visibilityState === "hidden") saveScrollNow();
  }, true);

  // AudioContext master gain tracking for complete WebAudio muting
  var zenAudioGains = [];
  try {
    var OrigAC = window.AudioContext || window.webkitAudioContext;
    if (OrigAC && !OrigAC.__zenWrapped) {
      var WrappedAC = function () {
        var ctx = new OrigAC();
        try {
          var masterGain = ctx.createGain();
          masterGain.gain.value = currentMuted ? 0 : 1;
          var origDest = ctx.destination;
          masterGain.connect(origDest);
          Object.defineProperty(ctx, "__zenMasterGain", { value: masterGain });
          zenAudioGains.push({ ctx: ctx, gain: masterGain });
        } catch (e) {}
        return ctx;
      };
      WrappedAC.prototype = OrigAC.prototype;
      WrappedAC.__zenWrapped = true;
      if (window.AudioContext) window.AudioContext = WrappedAC;
      if (window.webkitAudioContext) window.webkitAudioContext = WrappedAC;
    }
  } catch (e) {}

  function applyMuted(muted) {
    currentMuted = !!muted;
    try {
      var elems = document.querySelectorAll("video, audio");
      for (var i = 0; i < elems.length; i++) {
        var el = elems[i];
        if (muted) {
          if (el.__zenOrigVolume === undefined) el.__zenOrigVolume = el.volume;
          el.muted = true;
          el.volume = 0;
        } else {
          el.muted = false;
          if (el.__zenOrigVolume !== undefined) el.volume = el.__zenOrigVolume;
        }
      }
      var ytPlayer = document.getElementById("movie_player");
      if (ytPlayer) {
        if (muted && typeof ytPlayer.mute === "function") ytPlayer.mute();
        else if (!muted && typeof ytPlayer.unMute === "function") ytPlayer.unMute();
      }
      zenAudioGains.forEach(function (entry) {
        try {
          if (entry && entry.gain && entry.gain.gain) {
            entry.gain.gain.value = muted ? 0 : 1;
          }
        } catch (e) {}
      });
    } catch (e) {}
  }

  function applyPipMode(enabled) {
    currentPip = !!enabled;
    pipTransitionAt = Date.now();
    if (currentPip) {
      pipEnteredAt = pipTransitionAt;
    }
    try {
      var styleId = "__zen_pip_video_style";
      var existing = document.getElementById(styleId);
      if (enabled) {
        if (!existing) {
          existing = document.createElement("style");
          existing.id = styleId;
          existing.textContent =
            "video.__zen_pip_active { position: fixed !important; inset: 0 !important; width: 100vw !important; height: 100vh !important; object-fit: contain !important; z-index: 2147483647 !important; background: #000 !important; }" +
            "html.__zen_pip_host, body.__zen_pip_host { overflow: hidden !important; background: #000 !important; }";
          (document.head || document.documentElement).appendChild(existing);
        }
        var vids = document.querySelectorAll("video");
        var best = null;
        for (var i = 0; i < vids.length; i++) {
          if (!vids[i].paused && !vids[i].ended) { best = vids[i]; break; }
        }
        if (!best && vids.length > 0) best = vids[0];
        if (best) {
          best.classList.add("__zen_pip_active");
          document.documentElement.classList.add("__zen_pip_host");
          if (document.body) document.body.classList.add("__zen_pip_host");
          if (best.paused && !best.ended && (Date.now() - lastUserPauseClickAt > 2500)) {
            best.play().catch(function () {});
          }
        }
      } else {
        if (existing) existing.remove();
        var wasPlayingEl = document.querySelector("video.__zen_pip_active");
        document.querySelectorAll("video.__zen_pip_active").forEach(function (v) {
          v.classList.remove("__zen_pip_active");
        });
        document.documentElement.classList.remove("__zen_pip_host");
        if (document.body) document.body.classList.remove("__zen_pip_host");
        if (wasPlayingEl && wasPlayingEl.paused && !wasPlayingEl.ended && (Date.now() - lastUserPauseClickAt > 2500)) {
          wasPlayingEl.play().catch(function () {});
        }
      }
    } catch (e) {}
  }

  function hashStringFull(str) {
    var h = 2166136261;
    for (var i = 0; i < str.length; i++) {
      h ^= str.charCodeAt(i);
      h = Math.imul(h, 16777619);
    }
    return str.length + ":" + (h >>> 0).toString(16);
  }

  function applyExtensionPayload(cssText, jsText, shimText) {
    try {
      if (shimText) {
        var shimHash = "shim:" + hashStringFull(shimText);
        if (!injectedJsHashSet.has(shimHash)) {
          injectedJsHashSet.add(shimHash);
          (0, eval)(shimText);
        }
      }
      var styleId = "__zen_ext_dynamic_css";
      var styleEl = document.getElementById(styleId);
      if (cssText && cssText.trim().length > 0) {
        if (!styleEl) {
          styleEl = document.createElement("style");
          styleEl.id = styleId;
          (document.head || document.documentElement).appendChild(styleEl);
        }
        if (styleEl.textContent !== cssText) styleEl.textContent = cssText;
      } else if (styleEl) {
        styleEl.remove();
      }
      if (jsText && jsText.trim().length > 0) {
        var jsHash = "js:" + hashStringFull(jsText);
        if (!injectedJsHashSet.has(jsHash)) {
          injectedJsHashSet.add(jsHash);
          var fn = new Function(jsText);
          fn();
        }
      }
    } catch (e) {}
  }

  function matchesTargetMsg(msg) {
    if (!msg) return true;
    if (msg.targetUrl) {
      return normalizeUrl(window.location.href) === normalizeUrl(msg.targetUrl);
    }
    if (msg.targetDomain) {
      var host = (window.location.hostname || "").toLowerCase();
      var td = String(msg.targetDomain).toLowerCase();
      return host === td || host.endsWith("." + td);
    }
    return true;
  }

  function setNativeInputValue(input, value) {
    try {
      var proto = window.HTMLInputElement && window.HTMLInputElement.prototype;
      var desc = proto ? Object.getOwnPropertyDescriptor(proto, "value") : null;
      if (desc && typeof desc.set === "function") {
        desc.set.call(input, value);
      } else {
        input.value = value;
      }
      input.dispatchEvent(new Event("input", { bubbles: true }));
      input.dispatchEvent(new Event("change", { bubbles: true }));
      input.dispatchEvent(new Event("blur", { bubbles: true }));
    } catch (e) {
      try {
        input.value = value;
      } catch (e2) {}
    }
  }

  function findUsernameInputFor(passInput) {
    var root = (passInput && passInput.form) || (passInput && passInput.closest && passInput.closest("form, [role='form'], main, section, div")) || document;
    var candidates = root.querySelectorAll('input[type="email"], input[type="text"], input[type="tel"], input[autocomplete*="username"], input[name*="user"], input[name*="email"], input[name*="login"], input[id*="user"], input[id*="email"]');
    for (var i = 0; i < candidates.length; i++) {
      var c = candidates[i];
      if (!c.disabled && c.type !== "hidden" && c.offsetParent !== null) return c;
    }
    if (root !== document) {
      var docCandidates = document.querySelectorAll('input[type="email"], input[type="text"], input[autocomplete*="username"]');
      for (var j = 0; j < docCandidates.length; j++) {
        var dc = docCandidates[j];
        if (!dc.disabled && dc.type !== "hidden" && dc.offsetParent !== null) return dc;
      }
    }
    return null;
  }

  function autofillCredentialsOnPage(username, password) {
    try {
      var passInputs = document.querySelectorAll('input[type="password"]');
      var passInput = null;
      for (var i = 0; i < passInputs.length; i++) {
        if (!passInputs[i].disabled && passInputs[i].offsetParent !== null) {
          passInput = passInputs[i];
          break;
        }
      }
      if (!passInput && passInputs.length > 0) passInput = passInputs[0];
      if (passInput) {
        var userInput = findUsernameInputFor(passInput);
        if (userInput && username) {
          setNativeInputValue(userInput, username);
        }
        if (password) {
          setNativeInputValue(passInput, password);
        }
      } else if (username) {
        var soloUser = document.querySelector('input[type="email"], input[autocomplete*="username"], input[name*="user"], input[name*="email"], input[name*="login"]');
        if (soloUser) setNativeInputValue(soloUser, username);
      }
    } catch (e) {}
  }

  var lastReportedPassFieldUrl = "";
  var lastSubmittedCredSig = "";
  var lastPendingAttemptSig = "";
  var latestTypedCred = null;
  var spaWatcherTimerIds = [];

  function hasVisiblePasswordInput() {
    try {
      var inputs = document.querySelectorAll('input[type="password"]');
      for (var i = 0; i < inputs.length; i++) {
        var el = inputs[i];
        if (!el || el.disabled) continue;
        var rect = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
        if (el.offsetParent !== null || (rect && rect.width > 0 && rect.height > 0)) {
          return true;
        }
      }
    } catch (e) {}
    return false;
  }

  function hasLoginErrorText() {
    try {
      var selectors = '[role="alert"], .error, .alert-danger, .alert-error, .form-error, .login-error, [aria-invalid="true"], .invalid-feedback';
      var nodes = document.querySelectorAll(selectors);
      var errRe = /(incorrect|invalid|wrong|failed|try again|doesn't match|does not match|not found|locked|unauthorized|bad credentials|unable to sign in)/i;
      for (var i = 0; i < nodes.length; i++) {
        var n = nodes[i];
        var txt = (n && (n.innerText || n.textContent)) ? String(n.innerText || n.textContent).trim() : "";
        if (txt && txt.length < 300 && errRe.test(txt)) {
          var rect = n.getBoundingClientRect ? n.getBoundingClientRect() : null;
          if (!rect || (rect.width > 0 && rect.height > 0)) {
            return true;
          }
        }
      }
    } catch (e) {}
    return false;
  }

  function isLikelyLoginUrl(u) {
    try {
      return /(\/login|\/signin|\/sign-in|\/log-in|\/auth\/|error=|failed=|invalid=)/i.test(String(u || ""));
    } catch (e) {
      return false;
    }
  }

  function readPendingLogin() {
    try {
      var raw = window.sessionStorage ? window.sessionStorage.getItem("__zenPendingLogin") : null;
      if (!raw) return null;
      var parsed = JSON.parse(raw);
      if (!parsed || !parsed.password) return null;
      if (Date.now() - (parsed.ts || 0) > 45000) {
        clearPendingLogin();
        return null;
      }
      return parsed;
    } catch (e) {
      return null;
    }
  }

  function savePendingLogin(obj) {
    try {
      if (window.sessionStorage) {
        window.sessionStorage.setItem("__zenPendingLogin", JSON.stringify(obj));
      }
    } catch (e) {}
  }

  function clearPendingLogin() {
    try {
      if (window.sessionStorage) {
        window.sessionStorage.removeItem("__zenPendingLogin");
      }
    } catch (e) {}
  }

  function clearSpaWatchers() {
    for (var i = 0; i < spaWatcherTimerIds.length; i++) {
      clearTimeout(spaWatcherTimerIds[i]);
    }
    spaWatcherTimerIds = [];
  }

  function emitSaveCredentialCandidate(username, password, domainOverride, urlOverride) {
    if (!password || String(password).length < 1) return;
    var domain = String(domainOverride || window.location.hostname || "").toLowerCase();
    var url = String(urlOverride || window.location.href || "");
    if (!domain || !url.startsWith("http")) return;
    var cleanUser = String(username || "").trim();
    var cleanPass = String(password);
    var sig = domain + "|" + cleanUser + "|" + cleanPass;
    if (sig === lastSubmittedCredSig) return;
    lastSubmittedCredSig = sig;
    try {
      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
        browser.runtime.sendNativeMessage("zenPageUx", {
          type: "savePasswordCandidate",
          domain: domain,
          url: url,
          username: cleanUser,
          password: cleanPass
        }).catch(function () {});
      }
    } catch (e) {}
  }

  function recordPendingLoginAttempt(username, password) {
    if (!password || String(password).length < 1) return;
    var domain = (window.location.hostname || "").toLowerCase();
    var url = window.location.href || "";
    if (!domain || !url.startsWith("http")) return;
    var cleanUser = String(username || "").trim();
    var cleanPass = String(password);
    var attempt = {
      domain: domain,
      url: url,
      username: cleanUser,
      password: cleanPass,
      ts: Date.now()
    };
    savePendingLogin(attempt);
    var sig = domain + "|" + cleanUser + "|" + cleanPass + "|" + normalizeUrl(url);
    if (sig !== lastPendingAttemptSig) {
      lastPendingAttemptSig = sig;
      try {
        if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
          browser.runtime.sendNativeMessage("zenPageUx", {
            type: "pendingPasswordAttempt",
            domain: domain,
            url: url,
            username: cleanUser,
            password: cleanPass
          }).catch(function () {});
        }
      } catch (e) {}
    }
    startSpaLoginSuccessWatcher(url, attempt);
  }

  function startSpaLoginSuccessWatcher(submittedUrl, attempt) {
    clearSpaWatchers();
    var delays = [800, 1700, 3000, 4800];
    delays.forEach(function (ms) {
      var id = setTimeout(function () {
        var curPending = readPendingLogin() || attempt;
        if (!curPending || !curPending.password) {
          clearSpaWatchers();
          return;
        }
        if (hasLoginErrorText()) {
          clearPendingLogin();
          clearSpaWatchers();
          return;
        }
        var currentUrl = window.location.href || "";
        var urlMoved = normalizeUrl(currentUrl) !== normalizeUrl(submittedUrl) && !isLikelyLoginUrl(currentUrl);
        var formGone = !hasVisiblePasswordInput();
        if (urlMoved || formGone) {
          clearPendingLogin();
          clearSpaWatchers();
          emitSaveCredentialCandidate(curPending.username, curPending.password, curPending.domain, currentUrl);
        }
      }, ms);
      spaWatcherTimerIds.push(id);
    });
  }

  function verifyPendingLoginOnPage() {
    try {
      var pending = readPendingLogin();
      if (!pending) return;
      var currentUrl = window.location.href || "";
      if (hasLoginErrorText()) {
        clearPendingLogin();
        return;
      }
      var sameUrl = normalizeUrl(currentUrl) === normalizeUrl(pending.url);
      if (sameUrl && hasVisiblePasswordInput()) {
        // Still on same login form without errors yet
        return;
      }
      if (!hasVisiblePasswordInput() || (!sameUrl && !isLikelyLoginUrl(currentUrl))) {
        clearPendingLogin();
        emitSaveCredentialCandidate(pending.username, pending.password, pending.domain, currentUrl);
      }
    } catch (e) {}
  }

  function scanAndNotifyPasswordFields() {
    try {
      var url = window.location.href || "";
      if (!url.startsWith("http")) return;
      var passInputs = document.querySelectorAll('input[type="password"]');
      if (!passInputs || passInputs.length === 0) return;

      for (var i = 0; i < passInputs.length; i++) {
        var pEl = passInputs[i];
        if (!pEl.__zenCredBound) {
          pEl.__zenCredBound = true;
          pEl.addEventListener("input", function () {
            var uEl = findUsernameInputFor(this);
            latestTypedCred = {
              username: uEl ? (uEl.value || "") : "",
              password: this.value || "",
              url: window.location.href
            };
          }, true);
          pEl.addEventListener("keydown", function (ev) {
            if (ev && ev.key === "Enter" && this.value) {
              var uEl = findUsernameInputFor(this);
              recordPendingLoginAttempt(uEl ? (uEl.value || "") : "", this.value);
            }
          }, true);
        }
      }

      var forms = document.forms || [];
      for (var f = 0; f < forms.length; f++) {
        var form = forms[f];
        if (!form.__zenPassFormHooked) {
          form.__zenPassFormHooked = true;
          form.addEventListener("submit", function () {
            var passInput = this.querySelector('input[type="password"]');
            if (passInput && passInput.value) {
              var userInput = findUsernameInputFor(passInput);
              recordPendingLoginAttempt(userInput ? (userInput.value || "") : "", passInput.value);
            }
          }, true);
        }
      }

      var norm = normalizeUrl(url);
      if (norm !== lastReportedPassFieldUrl) {
        lastReportedPassFieldUrl = norm;
        if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
          browser.runtime.sendNativeMessage("zenPageUx", {
            type: "passwordFieldPresent",
            domain: (window.location.hostname || "").toLowerCase(),
            url: url
          }).catch(function () {});
        }
      }
    } catch (e) {}
  }

  function setupPasswordCaptureBridge() {
    try {
      document.addEventListener("click", function (ev) {
        try {
          var btn = ev.target && ev.target.closest ? ev.target.closest("button, input[type='submit'], [role='button']") : null;
          if (!btn) return;
          var root = btn.closest("form, [role='form'], main, section, div") || document;
          var passInput = root.querySelector('input[type="password"]') || document.querySelector('input[type="password"]');
          if (passInput && passInput.value) {
            var userInput = findUsernameInputFor(passInput);
            recordPendingLoginAttempt(userInput ? (userInput.value || "") : "", passInput.value);
          }
        } catch (err) {}
      }, true);

      window.addEventListener("pagehide", function () {
        if (latestTypedCred && latestTypedCred.password && latestTypedCred.url === window.location.href) {
          recordPendingLoginAttempt(latestTypedCred.username, latestTypedCred.password);
        }
      }, true);

      if (typeof MutationObserver !== "undefined" && document.documentElement) {
        var passObs = new MutationObserver(function () {
          scanAndNotifyPasswordFields();
        });
        passObs.observe(document.documentElement, { childList: true, subtree: true });
      }
      scanAndNotifyPasswordFields();
      setTimeout(verifyPendingLoginOnPage, 450);
    } catch (e) {}
  }

  // Non-English auto-detection & in-page English translation
  var lastDetectedLangSig = "";
  var isPageTranslatedToEn = false;
  var translatedNodesSet = new Set();

  function detectLanguageFromText(sample) {
    if (!sample || sample.length < 24) return "";
    var totalLetters = 0;
    var cjk = 0, kana = 0, hangul = 0, cyrillic = 0, arabic = 0, devanagari = 0, thai = 0, hebrew = 0, greek = 0;
    var limit = Math.min(sample.length, 700);
    for (var i = 0; i < limit; i++) {
      var ch = sample.charCodeAt(i);
      if ((ch >= 0x41 && ch <= 0x5A) || (ch >= 0x61 && ch <= 0x7A) || (ch >= 0x00C0 && ch <= 0x024F)) {
        totalLetters++;
      } else if ((ch >= 0x3040 && ch <= 0x30FF)) {
        kana++; totalLetters++;
      } else if ((ch >= 0x4E00 && ch <= 0x9FFF)) {
        cjk++; totalLetters++;
      } else if ((ch >= 0xAC00 && ch <= 0xD7AF)) {
        hangul++; totalLetters++;
      } else if ((ch >= 0x0400 && ch <= 0x04FF)) {
        cyrillic++; totalLetters++;
      } else if ((ch >= 0x0600 && ch <= 0x06FF)) {
        arabic++; totalLetters++;
      } else if ((ch >= 0x0900 && ch <= 0x097F)) {
        devanagari++; totalLetters++;
      } else if ((ch >= 0x0E00 && ch <= 0x0E7F)) {
        thai++; totalLetters++;
      } else if ((ch >= 0x0590 && ch <= 0x05FF)) {
        hebrew++; totalLetters++;
      } else if ((ch >= 0x0370 && ch <= 0x03FF)) {
        greek++; totalLetters++;
      }
    }
    if (totalLetters < 12) return "";
    if (kana / totalLetters >= 0.10) return "ja";
    if (hangul / totalLetters >= 0.15) return "ko";
    if (cjk / totalLetters >= 0.15) return "zh";
    if (cyrillic / totalLetters >= 0.20) return "ru";
    if (arabic / totalLetters >= 0.20) return "ar";
    if (devanagari / totalLetters >= 0.20) return "hi";
    if (thai / totalLetters >= 0.20) return "th";
    if (hebrew / totalLetters >= 0.20) return "he";
    if (greek / totalLetters >= 0.20) return "el";

    var words = sample.toLowerCase().split(/[^a-z\u00c0-\u024f]+/).filter(function (w) { return w.length >= 2; });
    if (words.length < 8) return "";
    var dicts = {
      en: ["the", "and", "that", "have", "for", "not", "with", "you", "this", "from", "are", "was"],
      es: ["el", "la", "los", "las", "que", "para", "por", "con", "una", "está", "más", "como", "del", "pero"],
      fr: ["le", "la", "les", "des", "est", "pour", "avec", "dans", "une", "sur", "pas", "vous", "nous"],
      de: ["der", "die", "das", "und", "ist", "mit", "für", "auf", "nicht", "ein", "eine", "sich", "von"],
      pt: ["não", "para", "com", "uma", "dos", "das", "mais", "são", "está", "como", "pelo", "você"],
      it: ["che", "per", "con", "una", "sono", "della", "delle", "più", "anche", "come", "questo"],
      nl: ["het", "een", "van", "voor", "met", "zijn", "niet", "dat", "deze", "naar"],
      tr: ["bir", "için", "ile", "ve", "bu", "olan", "daha", "çok", "olarak"],
      id: ["yang", "dan", "untuk", "dengan", "tidak", "ini", "dari", "pada", "adalah"]
    };
    var scores = {};
    var langKeys = Object.keys(dicts);
    for (var k = 0; k < langKeys.length; k++) scores[langKeys[k]] = 0;
    for (var wi = 0; wi < words.length; wi++) {
      var w = words[wi];
      for (var lk = 0; lk < langKeys.length; lk++) {
        var code = langKeys[lk];
        if (dicts[code].indexOf(w) !== -1) scores[code]++;
      }
    }
    var bestLang = "en";
    var bestScore = scores.en;
    for (var lk2 = 0; lk2 < langKeys.length; lk2++) {
      var code2 = langKeys[lk2];
      if (code2 !== "en" && scores[code2] > bestScore + 1 && scores[code2] >= 3) {
        bestScore = scores[code2];
        bestLang = code2;
      }
    }
    return bestLang === "en" ? "" : bestLang;
  }

  function detectPageLanguageNow() {
    try {
      var url = window.location.href || "";
      if (!url.startsWith("http") || isPageTranslatedToEn) return;

      var rawLang = (document.documentElement && document.documentElement.lang) ||
        (document.querySelector('meta[http-equiv="content-language"]') && document.querySelector('meta[http-equiv="content-language"]').getAttribute("content")) ||
        (document.querySelector('meta[property="og:locale"]') && document.querySelector('meta[property="og:locale"]').getAttribute("content")) ||
        "";
      var normMeta = rawLang ? rawLang.trim().replace(/[-_].*$/, "").toLowerCase() : "";

      var textSample = "";
      if (document.body) {
        var chunks = [];
        var els = document.body.querySelectorAll("p, h1, h2, h3, article, main, li");
        for (var i = 0; i < els.length && chunks.join(" ").length < 650; i++) {
          var txt = (els[i].innerText || "").trim();
          if (txt.length >= 10) chunks.push(txt);
        }
        textSample = chunks.join(" ");
        if (textSample.length < 40) {
          textSample = (document.body.innerText || "").slice(0, 700);
        }
      }

      var heuristicLang = detectLanguageFromText(textSample);
      var detected = "";
      if (heuristicLang) {
        detected = heuristicLang;
      } else if (normMeta && normMeta !== "en" && normMeta !== "und" && normMeta !== "zxx" && /^[a-z]{2,3}$/.test(normMeta)) {
        detected = normMeta;
      }

      if (!detected || detected === "en") return;
      var sig = normalizeUrl(url) + "|" + detected;
      if (sig === lastDetectedLangSig) return;
      lastDetectedLangSig = sig;

      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
        browser.runtime.sendNativeMessage("zenPageUx", {
          type: "pageLanguageDetected",
          langCode: detected,
          url: url
        }).catch(function () {});
      }
    } catch (e) {}
  }

  function collectTranslatableNodes() {
    var nodes = [];
    if (!document.body || typeof document.createTreeWalker !== "function") return nodes;
    var skipTags = { SCRIPT: 1, STYLE: 1, NOSCRIPT: 1, CODE: 1, PRE: 1, KBD: 1, SAMP: 1, TEXTAREA: 1, INPUT: 1, SELECT: 1, OPTION: 1, SVG: 1 };
    var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
    var cur;
    var wordRegex = /[a-zA-Z\u00C0-\u024F\u0370-\u03FF\u0400-\u04FF\u0590-\u05FF\u0600-\u06FF\u0900-\u097F\u0E00-\u0E7F\u3040-\u30FF\u4E00-\u9FFF\uAC00-\uD7AF]/;
    while ((cur = walker.nextNode())) {
      var parent = cur.parentElement;
      if (!parent || skipTags[parent.tagName]) continue;
      if (parent.closest && parent.closest("script, style, noscript, code, pre, textarea, input, select, [contenteditable='true'], .notranslate, [translate='no']")) continue;
      var raw = cur.__zenOrigText !== undefined ? cur.__zenOrigText : cur.nodeValue;
      if (!raw) continue;
      var trimmed = raw.trim();
      if (trimmed.length < 2 || !wordRegex.test(trimmed)) continue;
      if (cur.__zenOrigText === undefined) cur.__zenOrigText = raw;
      nodes.push(cur);
    }
    return nodes;
  }

  function translatePageToEnglish(targetLang) {
    try {
      var tl = targetLang || "en";
      var nodes = collectTranslatableNodes();
      if (window.__zenOrigDocTitle === undefined) window.__zenOrigDocTitle = document.title;

      var uniqueMap = Object.create(null);
      var uniqueTexts = [];
      for (var i = 0; i < nodes.length; i++) {
        var orig = nodes[i].__zenOrigText;
        var key = orig.trim();
        if (!uniqueMap[key]) {
          uniqueMap[key] = [];
          uniqueTexts.push(key);
        }
        uniqueMap[key].push(nodes[i]);
      }

      if (uniqueTexts.length === 0) {
        if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
          browser.runtime.sendNativeMessage("zenPageUx", {
            type: "translationStatus",
            url: window.location.href,
            isTranslated: false
          }).catch(function () {});
        }
        return;
      }

      // Batch chunks (<= 20 strings or <= 1500 chars) via native bridge (bypasses CSP)
      var batches = [];
      var curBatch = [];
      var curChars = 0;
      for (var j = 0; j < uniqueTexts.length && j < 450; j++) {
        var item = uniqueTexts[j];
        if (curBatch.length >= 18 || (curBatch.length > 0 && curChars + item.length > 1400)) {
          batches.push(curBatch);
          curBatch = [];
          curChars = 0;
        }
        curBatch.push(item);
        curChars += item.length;
      }
      if (curBatch.length > 0) batches.push(curBatch);

      var runBatch = function (idx) {
        if (idx >= batches.length) {
          isPageTranslatedToEn = true;
          if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
            browser.runtime.sendNativeMessage("zenPageUx", {
              type: "translationStatus",
              url: window.location.href,
              isTranslated: true
            }).catch(function () {});
          }
          return;
        }
        var batch = batches[idx];
        browser.runtime.sendNativeMessage("zenPageUx", {
          type: "translateBatch",
          targetLang: tl,
          texts: batch
        }).then(function (resp) {
          var outList = resp && Array.isArray(resp.translations) ? resp.translations : null;
          if (outList) {
            for (var b = 0; b < batch.length; b++) {
              var srcText = batch[b];
              var translated = outList[b];
              if (translated && typeof translated === "string") {
                var targets = uniqueMap[srcText] || [];
                for (var t = 0; t < targets.length; t++) {
                  var n = targets[t];
                  var origRaw = n.__zenOrigText || srcText;
                  var leadMatch = origRaw.match(/^\s*/);
                  var trailMatch = origRaw.match(/\s*$/);
                  var lead = leadMatch ? leadMatch[0] : "";
                  var trail = trailMatch ? trailMatch[0] : "";
                  n.nodeValue = lead + translated + trail;
                  translatedNodesSet.add(n);
                }
              }
            }
          }
          runBatch(idx + 1);
        }).catch(function () {
          runBatch(idx + 1);
        });
      };

      runBatch(0);
    } catch (e) {}
  }

  function restoreOriginalLanguage() {
    try {
      translatedNodesSet.forEach(function (n) {
        if (n && n.__zenOrigText !== undefined) {
          n.nodeValue = n.__zenOrigText;
        }
      });
      if (window.__zenOrigDocTitle !== undefined) {
        document.title = window.__zenOrigDocTitle;
      }
      isPageTranslatedToEn = false;
      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
        browser.runtime.sendNativeMessage("zenPageUx", {
          type: "translationStatus",
          url: window.location.href,
          isTranslated: false
        }).catch(function () {});
      }
    } catch (e) {}
  }

  function handleHostMessage(msg) {
    if (!msg || typeof msg !== "object") return;
    if (msg.type === "setMuted") {
      applyMuted(msg.muted);
    } else if (msg.type === "setPipMode") {
      applyPipMode(msg.enabled);
    } else if (msg.type === "extensionPayload") {
      applyExtensionPayload(msg.css || "", msg.js || "", msg.shim || "");
    } else if (msg.type === "evalScript" && typeof msg.js === "string" && msg.js.trim().length > 0) {
      try {
        var execFn = new Function(msg.js);
        execFn();
      } catch (e) {}
    } else if (msg.type === "autofillCredentials") {
      if (matchesTargetMsg(msg)) {
        autofillCredentialsOnPage(msg.username || "", msg.password || "");
      }
    } else if (msg.type === "translatePage") {
      if (matchesTargetMsg(msg)) {
        translatePageToEnglish(msg.targetLang || "en");
      }
    } else if (msg.type === "restoreOriginalPage") {
      if (matchesTargetMsg(msg)) {
        restoreOriginalLanguage();
      }
    } else if (msg.type === "detectLanguageNow") {
      if (matchesTargetMsg(msg)) {
        lastDetectedLangSig = "";
        detectPageLanguageNow();
      }
    } else if (msg.type === "restoreScroll" && typeof msg.y === "number") {
      attemptRestoreTo(msg.y);
    } else if (msg.type === "saveScrollNow") {
      saveScrollNow();
    } else if (msg.type === "mediaCommand") {
      var m = document.querySelector("video, audio");
      if (m) {
        if (msg.action === "play") {
          lastUserPauseClickAt = 0;
          m.play().catch(function () {});
        } else if (msg.action === "pause") {
          lastUserPauseClickAt = Date.now();
          m.pause();
        } else if (msg.action === "seekBy" && typeof msg.deltaMs === "number") {
          try {
            var nextTime = Math.max(0, (m.currentTime || 0) + (msg.deltaMs / 1000));
            if (m.duration && isFinite(m.duration)) nextTime = Math.min(m.duration, nextTime);
            m.currentTime = nextTime;
          } catch (e) {}
        }
      }
    } else if (msg.type === "extractArticleText") {
      try {
        var root = document.querySelector("article, main, [role='main']") || document.body;
        var rawText = root ? (root.innerText || root.textContent || "") : "";
        var cleanText = rawText.replace(/\s+/g, " ").trim().slice(0, 12000);
        if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
          browser.runtime.sendNativeMessage("zenPageUx", {
            type: "articleTextForTts",
            title: document.title || "",
            url: window.location.href || "",
            text: cleanText
          }).catch(function () {});
        }
      } catch (e) {}
    }
  }

  // Track user clicks on video controls so user-requested pause isn't overridden
  document.addEventListener("click", function (ev) {
    try {
      var t = ev.target;
      if (t && t.closest && t.closest("video, .ytp-play-button, [aria-label*='Pause'], [aria-label*='Play']")) {
        lastUserPauseClickAt = Date.now();
        sendToHost({ type: "userMediaPauseIntent" });
      }
    } catch (e) {}
  }, true);

  // Fallback media detector for sites without navigator.mediaSession
  var lastMediaSig = "";
  function reportMediaState() {
    try {
      var list = document.querySelectorAll("video, audio");
      if (!list || list.length === 0) return;
      var activeEl = null;
      var playing = false;
      for (var i = 0; i < list.length; i++) {
        var m = list[i];
        if (!m.paused && !m.ended && m.readyState > 0) {
          activeEl = m;
          playing = true;
          break;
        }
        if (!activeEl && (m.currentTime > 0 || !m.paused)) activeEl = m;
      }
      if (!activeEl) return;
      var title = (document.title || window.location.hostname || "Media").trim();
      var sig = playing + "|" + title;
      if (sig === lastMediaSig) return;
      lastMediaSig = sig;
      sendToHost({
        type: "mediaState",
        isActive: true,
        isPlaying: playing,
        title: title,
        url: window.location.href
      });
    } catch (e) {}
  }

  document.addEventListener("play", function () {
    if (currentMuted) applyMuted(true);
    reportMediaState();
  }, true);
  document.addEventListener("pause", function (ev) {
    var targetEl = ev && ev.target;
    var now = Date.now();
    var withinPipTransition = (currentPip && (now - pipEnteredAt < 3800)) || (now - pipTransitionAt < 3800);
    var userPaused = (now - lastUserPauseClickAt) < 2500;
    if (withinPipTransition && !userPaused && targetEl && !targetEl.ended && typeof targetEl.play === "function") {
      setTimeout(function () {
        if (((Date.now() - pipTransitionAt < 4000) || currentPip) && !targetEl.ended && (Date.now() - lastUserPauseClickAt > 2500)) {
          targetEl.play().catch(function () {});
        }
      }, 90);
      return;
    }
    reportMediaState();
  }, true);
  document.addEventListener("ended", reportMediaState, true);

  // Mozilla Add-ons Store (Desktop + Android), Chrome Web Store, & Userscript store direct install hook
  function setupExtensionStoreBridge() {
    try {
      var host = (window.location.hostname || "").toLowerCase();
      if (host === "addons.mozilla.org" || host.endsWith(".addons.mozilla.org")) {
        var lastAmoInstallAt = 0;
        function unlockAmoButtons() {
          try {
            var notices = document.querySelectorAll(".Notice-warning, .Notice--warning, .InstallButtonWrapper-notice, .GetFirefoxButton, .AMOPrompt");
            notices.forEach(function (n) {
              var txt = (n.textContent || "").toLowerCase();
              if (txt.indexOf("firefox") !== -1 || txt.indexOf("android") !== -1 || txt.indexOf("download") !== -1 || txt.indexOf("compatible") !== -1) {
                n.innerHTML = '<span style="color:#10B981;font-weight:600;">✓ Zen Browser: Mobile & Desktop Extension Ready</span>';
              }
            });
            var btns = document.querySelectorAll(
              ".AMInstallButton-button, a.AMInstallButton-button, .InstallButtonWrapper .Button, a.InstallButton, .AMOPrompt .Button, [data-testid*='install'] a, [data-testid*='install'] button, a[href*='.xpi'], a[href*='/downloads/file/']"
            );
            btns.forEach(function (btn) {
              btn.removeAttribute("disabled");
              btn.removeAttribute("aria-disabled");
              btn.classList.remove("Button--disabled", "disabled", "AMInstallButton-loading");
              var label = (btn.textContent || "").toLowerCase();
              if (label.indexOf("only with firefox") !== -1 || label.indexOf("download firefox") !== -1 || label.indexOf("get firefox") !== -1 || label.indexOf("not available") !== -1) {
                btn.textContent = "Add to Zen";
              }
            });
          } catch (e) {}
        }
        document.addEventListener("click", function (e) {
          try {
            var target = e.target && e.target.closest
              ? e.target.closest('a.AMInstallButton-button, button.AMInstallButton-button, a[href*=".xpi"], a[href*="/downloads/file/"], .InstallButtonWrapper a, .InstallButtonWrapper button, .AMInstallButton a, .AMInstallButton button, [data-testid*="install"] a, [data-testid*="install"] button, a.InstallButton')
              : null;
            if (!target && e.target && e.target.closest) {
              var maybeBtn = e.target.closest("a, button");
              var txt = maybeBtn ? (maybeBtn.textContent || "").toLowerCase().trim() : "";
              if (
                txt === "add to firefox" ||
                txt === "add to zen" ||
                txt === "install" ||
                txt.indexOf("add to firefox") !== -1 ||
                txt.indexOf("add to android") !== -1 ||
                txt.indexOf("add to zen") !== -1 ||
                txt.indexOf("install anyway") !== -1
              ) {
                target = maybeBtn;
              }
            }
            if (!target) return;
            var href = target.getAttribute("href") || "";
            if (!href) {
              var altLink = document.querySelector('a.AMInstallButton-button[href], a[href*=".xpi"], a[href*="/downloads/file/"]');
              if (altLink) href = altLink.getAttribute("href") || "";
            }
            if (href && href.indexOf("/") === 0) href = window.location.origin + href;
            var targetUrl = (href.indexOf(".xpi") !== -1 || href.indexOf("/downloads/file/") !== -1) ? href : window.location.href;
            e.preventDefault();
            e.stopPropagation();
            if (typeof e.stopImmediatePropagation === "function") e.stopImmediatePropagation();
            var now = Date.now();
            if (now - lastAmoInstallAt < 1200) return;
            lastAmoInstallAt = now;
            target.textContent = "Installing in Zen...";
            sendToHost({
              type: "installAmoExtension",
              url: targetUrl,
              pageUrl: window.location.href,
              title: document.title || ""
            });
            setTimeout(function () {
              target.textContent = "✓ Added to Zen";
            }, 1200);
          } catch (err) {}
        }, true);
        if (document.readyState === "loading") {
          document.addEventListener("DOMContentLoaded", unlockAmoButtons, true);
        } else {
          unlockAmoButtons();
        }
        try {
          if (typeof MutationObserver !== "undefined" && document.documentElement) {
            var amoObserver = new MutationObserver(function () {
              unlockAmoButtons();
            });
            amoObserver.observe(document.documentElement, { childList: true, subtree: true });
          }
        } catch (obsErr) {}
        setInterval(unlockAmoButtons, 1500);
      } else if (host === "chromewebstore.google.com" || host === "chrome.google.com") {
        var lastCwsInstallAt = 0;
        function patchCwsButtons() {
          try {
            var candidates = document.querySelectorAll("button, a[role='button'], [data-test-id*='install']");
            candidates.forEach(function (el) {
              var txt = (el.textContent || "").trim().toLowerCase();
              if (
                txt === "add to chrome" ||
                txt === "available on chrome" ||
                txt === "switch to chrome" ||
                txt.indexOf("add to chrome") !== -1 ||
                txt.indexOf("get chrome") !== -1
              ) {
                el.removeAttribute("disabled");
                el.removeAttribute("aria-disabled");
                if (el.childElementCount === 0 || txt.indexOf("chrome") !== -1) {
                  el.dataset.__zenCwsBtn = "1";
                }
              }
            });
          } catch (e) {}
        }
        document.addEventListener("click", function (e) {
          try {
            var btn = e.target && e.target.closest ? e.target.closest("button, a[role='button'], a") : null;
            if (!btn) return;
            var txt = (btn.textContent || "").trim().toLowerCase();
            var isCwsInstall = btn.dataset.__zenCwsBtn === "1" ||
              txt === "add to chrome" ||
              txt === "add to zen" ||
              txt.indexOf("add to chrome") !== -1 ||
              txt.indexOf("available on chrome") !== -1 ||
              txt.indexOf("switch to chrome") !== -1;
            if (!isCwsInstall) return;
            var path = window.location.pathname || "";
            if (path.indexOf("/detail/") === -1) return;
            e.preventDefault();
            e.stopPropagation();
            if (typeof e.stopImmediatePropagation === "function") e.stopImmediatePropagation();
            var now = Date.now();
            if (now - lastCwsInstallAt < 1200) return;
            lastCwsInstallAt = now;
            btn.textContent = "Installing CRX in Zen...";
            sendToHost({
              type: "installAmoExtension",
              url: window.location.href,
              pageUrl: window.location.href,
              title: document.title || ""
            });
            setTimeout(function () {
              btn.textContent = "✓ Added to Zen";
            }, 1400);
          } catch (err) {}
        }, true);
        if (document.readyState === "loading") {
          document.addEventListener("DOMContentLoaded", patchCwsButtons, true);
        } else {
          patchCwsButtons();
        }
        try {
          if (typeof MutationObserver !== "undefined" && document.documentElement) {
            var cwsObserver = new MutationObserver(function () {
              patchCwsButtons();
            });
            cwsObserver.observe(document.documentElement, { childList: true, subtree: true });
          }
        } catch (cwsObsErr) {}
        setInterval(patchCwsButtons, 1500);
      } else if (host.indexOf("greasyfork.org") !== -1 || host.indexOf("openuserjs.org") !== -1 || host.indexOf("sleazyfork.org") !== -1) {
        document.addEventListener("click", function (e) {
          try {
            var target = e.target && e.target.closest
              ? e.target.closest('a[href*=".user.js"], a.install-link')
              : null;
            if (!target) return;
            e.preventDefault();
            e.stopPropagation();
            var href = target.href || window.location.href;
            target.textContent = "Installing...";
            sendToHost({
              type: "installAmoExtension",
              url: href,
              pageUrl: window.location.href,
              title: document.title || ""
            });
            setTimeout(function () {
              target.textContent = "✓ Added to Zen";
            }, 1200);
          } catch (err) {}
        }, true);
      }
    } catch (e) {}
  }

  var aiSidePanelFitActive = false;

  function applyAiSidePanelFitRules() {
    try {
      var styleId = "__zen_ai_sidepanel_fit_css";
      var styleEl = document.getElementById(styleId);
      var css =
        "html, body { max-width: 100% !important; overflow-x: hidden !important; box-sizing: border-box !important; }\n" +
        "main, article, form, section, [role='main'], .prose, .markdown { max-width: 100% !important; min-width: 0 !important; }\n" +
        "pre, code, table { max-width: 100% !important; overflow-x: auto !important; }\n" +
        "pre { white-space: pre-wrap !important; word-break: break-word !important; }\n" +
        "img, video, canvas, iframe { max-width: 100% !important; }\n" +
        "textarea, [contenteditable='true'], input[type='text'], input[type='search'] { max-width: 100% !important; min-width: 0 !important; }\n";
      if (!styleEl) {
        styleEl = document.createElement("style");
        styleEl.id = styleId;
        styleEl.textContent = css;
        (document.head || document.documentElement).appendChild(styleEl);
      } else if (styleEl.textContent !== css) {
        styleEl.textContent = css;
      }

      var containerWidth = window.innerWidth || document.documentElement.clientWidth || 0;
      if (containerWidth > 0 && containerWidth < 355) {
        var meta = document.querySelector('meta[name="viewport"]');
        var desired = "width=360, user-scalable=yes";
        if (!meta) {
          meta = document.createElement("meta");
          meta.setAttribute("name", "viewport");
          meta.setAttribute("content", desired);
          (document.head || document.documentElement).appendChild(meta);
        } else if (meta.getAttribute("content") !== desired) {
          meta.setAttribute("content", desired);
        }
      }
    } catch (e) {}
  }

  function setupAiSidePanelFit() {
    try {
      if (typeof browser === "undefined" || !browser.runtime || !browser.runtime.sendNativeMessage) return;
      browser.runtime.sendNativeMessage("zenPageUx", { type: "checkAiSidePanel" })
        .then(function (resp) {
          if (resp && resp.isAiSidePanel) {
            aiSidePanelFitActive = true;
            applyAiSidePanelFitRules();
            [150, 500, 1200, 2500].forEach(function (ms) {
              setTimeout(applyAiSidePanelFitRules, ms);
            });
            if (typeof MutationObserver !== "undefined" && document.head) {
              try {
                var vpObs = new MutationObserver(function () {
                  if (aiSidePanelFitActive) applyAiSidePanelFitRules();
                });
                vpObs.observe(document.head, { childList: true, subtree: true, attributes: true });
              } catch (obsErr) {}
            }
          }
        })
        .catch(function () {});
    } catch (e) {}
  }

  function scheduleLanguageDetect() {
    setTimeout(detectPageLanguageNow, 450);
    setTimeout(detectPageLanguageNow, 1500);
  }

  function installSpaHooks() {
    try {
      var origPush = history.pushState;
      var origReplace = history.replaceState;
      var onUrlMaybeChanged = function () {
        isPageTranslatedToEn = false;
        lastDetectedLangSig = "";
        lastReportedPassFieldUrl = "";
        setTimeout(scanAndNotifyPasswordFields, 300);
        scheduleLanguageDetect();
      };
      if (typeof origPush === "function") {
        history.pushState = function () {
          var res = origPush.apply(this, arguments);
          onUrlMaybeChanged();
          return res;
        };
      }
      if (typeof origReplace === "function") {
        history.replaceState = function () {
          var res = origReplace.apply(this, arguments);
          onUrlMaybeChanged();
          return res;
        };
      }
      window.addEventListener("popstate", onUrlMaybeChanged, true);
      window.addEventListener("hashchange", onUrlMaybeChanged, true);
    } catch (e) {}
  }

  var reportedMediaStreamUrls = new Set();
  function emitMediaStreamUrl(rawUrl, mimeHint) {
    try {
      if (!rawUrl || typeof rawUrl !== "string") return;
      var absUrl = new URL(rawUrl, window.location.href).href;
      if (!/^https?:\/\//i.test(absUrl)) return;
      var lower = absUrl.toLowerCase();
      var cleanPath = lower.split("?")[0].split("#")[0];
      var mHint = String(mimeHint || "").toLowerCase();
      var isStream =
        cleanPath.endsWith(".m3u8") ||
        cleanPath.endsWith(".mpd") ||
        cleanPath.endsWith(".mp4") ||
        cleanPath.endsWith(".webm") ||
        cleanPath.endsWith(".m4v") ||
        cleanPath.endsWith(".mp3") ||
        cleanPath.endsWith(".m4a") ||
        cleanPath.endsWith(".aac") ||
        cleanPath.endsWith(".ogg") ||
        mHint.indexOf("mpegurl") !== -1 ||
        mHint.indexOf("dash+xml") !== -1 ||
        mHint.indexOf("video/") === 0 ||
        mHint.indexOf("audio/") === 0;
      if (!isStream) return;
      if (reportedMediaStreamUrls.has(absUrl)) return;
      reportedMediaStreamUrls.add(absUrl);
      var kind = cleanPath.endsWith(".m3u8") || mHint.indexOf("mpegurl") !== -1
        ? "hls"
        : (cleanPath.endsWith(".mpd") || mHint.indexOf("dash+xml") !== -1
          ? "dash"
          : (mHint.indexOf("audio/") === 0 || /\.(mp3|m4a|aac|ogg)$/.test(cleanPath) ? "audio" : "video"));
      if (typeof browser !== "undefined" && browser.runtime && browser.runtime.sendNativeMessage) {
        browser.runtime.sendNativeMessage("zenPageUx", {
          type: "mediaStreamDetected",
          url: absUrl,
          mimeType: mimeHint || "",
          kind: kind,
          pageUrl: window.location.href || ""
        }).catch(function () {});
      }
    } catch (e) {}
  }

  function scanDomMediaStreams() {
    try {
      var nodes = document.querySelectorAll("video, audio, video source, audio source");
      for (var i = 0; i < nodes.length; i++) {
        var el = nodes[i];
        var src = el.currentSrc || el.src || el.getAttribute("src");
        var type = el.getAttribute("type") || "";
        if (src) emitMediaStreamUrl(src, type);
      }
    } catch (e) {}
  }

  function setupMediaStreamSniffer() {
    try {
      scanDomMediaStreams();
      if (typeof window.fetch === "function" && !window.fetch.__zenMediaSniffed) {
        var origFetch = window.fetch;
        var wrappedFetch = function (input) {
          try {
            var u = typeof input === "string" ? input : (input && input.url ? input.url : "");
            if (u) emitMediaStreamUrl(u, "");
          } catch (e) {}
          return origFetch.apply(this, arguments);
        };
        wrappedFetch.__zenMediaSniffed = true;
        window.fetch = wrappedFetch;
      }
      if (typeof XMLHttpRequest !== "undefined" && XMLHttpRequest.prototype && !XMLHttpRequest.prototype.open.__zenMediaSniffed) {
        var origOpen = XMLHttpRequest.prototype.open;
        var wrappedOpen = function (method, url) {
          try {
            if (url) emitMediaStreamUrl(String(url), "");
          } catch (e) {}
          return origOpen.apply(this, arguments);
        };
        wrappedOpen.__zenMediaSniffed = true;
        XMLHttpRequest.prototype.open = wrappedOpen;
      }
      document.addEventListener("loadedmetadata", scanDomMediaStreams, true);
      setInterval(scanDomMediaStreams, 2500);
    } catch (e) {}
  }

  connectPort();
  queryAndRestoreScroll();
  setupExtensionStoreBridge();
  setupAiSidePanelFit();
  setupPasswordCaptureBridge();
  setupMediaStreamSniffer();
  installSpaHooks();
  scheduleLanguageDetect();
  document.addEventListener("DOMContentLoaded", function () {
    if (currentMuted) applyMuted(true);
    if (currentPip) applyPipMode(true);
    if (aiSidePanelFitActive) applyAiSidePanelFitRules();
    queryAndRestoreScroll();
    scanAndNotifyPasswordFields();
    scanDomMediaStreams();
    setTimeout(verifyPendingLoginOnPage, 400);
    scheduleLanguageDetect();
  }, true);
  window.addEventListener("pageshow", function (ev) {
    if (ev && ev.persisted) userInteracted = false;
    if (aiSidePanelFitActive) applyAiSidePanelFitRules();
    queryAndRestoreScroll();
    scanAndNotifyPasswordFields();
    scanDomMediaStreams();
    setTimeout(verifyPendingLoginOnPage, 400);
    scheduleLanguageDetect();
  }, true);
  window.addEventListener("load", function () {
    if (aiSidePanelFitActive) applyAiSidePanelFitRules();
    queryAndRestoreScroll();
    scanAndNotifyPasswordFields();
    scanDomMediaStreams();
    setTimeout(verifyPendingLoginOnPage, 500);
    scheduleLanguageDetect();
    sendToHost({ type: "topState", atTop: (window.scrollY || 0) <= 4, url: window.location.href });
  }, true);
})();


