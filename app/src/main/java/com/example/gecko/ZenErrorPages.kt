package com.example.gecko

import android.net.Uri
import org.mozilla.geckoview.WebRequestError
import java.net.URLEncoder

object ZenErrorPages {

    data class DescribedError(
        val title: String,
        val summary: String,
        val errorCodeLabel: String,
        val isCertificateError: Boolean
    )

    fun describe(error: WebRequestError?): DescribedError {
        val code = error?.code ?: WebRequestError.ERROR_UNKNOWN
        return when (code) {
            WebRequestError.ERROR_OFFLINE -> DescribedError(
                title = "You are offline",
                summary = "Your device does not appear to have an active internet connection.",
                errorCodeLabel = "ERROR_OFFLINE",
                isCertificateError = false
            )
            WebRequestError.ERROR_UNKNOWN_HOST -> DescribedError(
                title = "Server not found",
                summary = "The address could not be resolved. Check the spelling or your DNS/network connection.",
                errorCodeLabel = "ERROR_UNKNOWN_HOST",
                isCertificateError = false
            )
            WebRequestError.ERROR_CONNECTION_REFUSED -> DescribedError(
                title = "Connection refused",
                summary = "The remote server actively refused the connection.",
                errorCodeLabel = "ERROR_CONNECTION_REFUSED",
                isCertificateError = false
            )
            WebRequestError.ERROR_NET_TIMEOUT -> DescribedError(
                title = "Connection timed out",
                summary = "The server took too long to respond. Try reloading in a moment.",
                errorCodeLabel = "ERROR_NET_TIMEOUT",
                isCertificateError = false
            )
            WebRequestError.ERROR_NET_RESET, WebRequestError.ERROR_NET_INTERRUPT -> DescribedError(
                title = "Connection interrupted",
                summary = "The network connection was reset while loading this page.",
                errorCodeLabel = "ERROR_NET_RESET",
                isCertificateError = false
            )
            WebRequestError.ERROR_REDIRECT_LOOP -> DescribedError(
                title = "Too many redirects",
                summary = "This page is redirecting in an infinite loop. Clearing site cookies may fix it.",
                errorCodeLabel = "ERROR_REDIRECT_LOOP",
                isCertificateError = false
            )
            WebRequestError.ERROR_SECURITY_SSL,
            WebRequestError.ERROR_SECURITY_BAD_CERT,
            WebRequestError.ERROR_BAD_HSTS_CERT -> DescribedError(
                title = "Your connection is not private",
                summary = "The site's TLS security certificate could not be verified or is untrusted. Your connection was blocked to protect your data.",
                errorCodeLabel = if (code == WebRequestError.ERROR_BAD_HSTS_CERT) "ERROR_BAD_HSTS_CERT" else "ERROR_SECURITY_BAD_CERT",
                isCertificateError = true
            )
            WebRequestError.ERROR_SAFEBROWSING_PHISHING_URI,
            WebRequestError.ERROR_SAFEBROWSING_MALWARE_URI,
            WebRequestError.ERROR_SAFEBROWSING_HARMFUL_URI,
            WebRequestError.ERROR_SAFEBROWSING_UNWANTED_URI -> DescribedError(
                title = "Deceptive or dangerous site blocked",
                summary = "Safe Browsing flagged this page for phishing, malware, or unwanted software.",
                errorCodeLabel = "SAFEBROWSING_BLOCKED",
                isCertificateError = true
            )
            WebRequestError.ERROR_HTTPS_ONLY -> DescribedError(
                title = "HTTPS-Only connection unavailable",
                summary = "This site did not accept a secure HTTPS connection while HTTPS Everywhere is active.",
                errorCodeLabel = "ERROR_HTTPS_ONLY",
                isCertificateError = false
            )
            else -> DescribedError(
                title = "Unable to load page",
                summary = "Zen Browser encountered a network or content error while opening this address.",
                errorCodeLabel = "ERR_$code",
                isCertificateError = false
            )
        }
    }

    data class TabLoadErrorState(
        val failedUri: String,
        val errorCode: Int,
        val title: String,
        val summary: String,
        val errorCodeLabel: String,
        val isCertificateError: Boolean
    )

    const val ERROR_SURFACE_MARKER = "zen-error-surface"

    fun isErrorSurfaceUrl(url: String?): Boolean {
        val u = url ?: return false
        return u.startsWith("data:text/html", ignoreCase = true) &&
            u.contains(ERROR_SURFACE_MARKER, ignoreCase = true)
    }

    fun buildErrorDataUrl(uri: String?, error: WebRequestError?): String {
        val desc = describe(error)
        val safeUrl = escapeHtml(uri ?: "about:blank")
        val certIssuer = error?.certificate?.issuerX500Principal?.name?.let { escapeHtml(it) }.orEmpty()
        val certHtml = if (certIssuer.isNotBlank()) {
            """<div class="meta"><strong>Issuer:</strong> $certIssuer</div>"""
        } else ""

        val html = """
            <!doctype html>
            <!--$ERROR_SURFACE_MARKER-->
            <html>
            <head>
              <meta charset="utf-8"/>
              <meta name="viewport" content="width=device-width,initial-scale=1"/>
              <title>${escapeHtml(desc.title)}</title>
              <style>
                body {
                  margin: 0;
                  min-height: 100vh;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  padding: 24px;
                  box-sizing: border-box;
                  background: #0A0A0A;
                  color: #F2F2F2;
                  font-family: ui-monospace, 'Courier New', monospace;
                }
                .card {
                  width: 100%;
                  max-width: 440px;
                  background: #121212;
                  border: 2px solid #B5B5B5;
                  padding: 24px 20px;
                }
                .badge {
                  display: inline-block;
                  font-size: 11px;
                  font-weight: 700;
                  letter-spacing: 0.08em;
                  color: #F2F2F2;
                  border: 2px solid #F2F2F2;
                  padding: 4px 10px;
                  margin-bottom: 14px;
                }
                h1 {
                  margin: 0 0 10px 0;
                  font-size: 20px;
                  line-height: 1.3;
                }
                p {
                  margin: 0 0 14px 0;
                  color: #B5B5B5;
                  font-size: 13px;
                  line-height: 1.55;
                }
                .url {
                  background: #0A0A0A;
                  border: 1px solid #3A3A3A;
                  padding: 9px 12px;
                  font-family: monospace;
                  font-size: 12px;
                  color: #8C8C8C;
                  word-break: break-all;
                  margin-bottom: 12px;
                }
                .meta {
                  color: #B5B5B5;
                  font-size: 12px;
                  margin-bottom: 16px;
                  word-break: break-word;
                }
                .actions {
                  display: flex;
                  gap: 10px;
                  margin-top: 8px;
                }
                button {
                  flex: 1;
                  border: 2px solid #F2F2F2;
                  padding: 12px 16px;
                  font-family: monospace;
                  font-size: 13px;
                  font-weight: 700;
                  cursor: pointer;
                }
                .primary {
                  background: #F2F2F2;
                  color: #0A0A0A;
                }
                .secondary {
                  background: #121212;
                  color: #F2F2F2;
                }
              </style>
            </head>
            <body>
              <div class="card">
                <div class="badge">${escapeHtml(desc.errorCodeLabel)}</div>
                <h1>${escapeHtml(desc.title)}</h1>
                <p>${escapeHtml(desc.summary)}</p>
                <div class="url">$safeUrl</div>
                $certHtml
                <div class="actions">
                  <button class="primary" onclick="window.location.reload()">Try Again</button>
                  <button class="secondary" onclick="history.back()">Go Back</button>
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()

        val encoded = URLEncoder.encode(html, "UTF-8").replace("+", "%20")
        return "data:text/html;charset=utf-8,$encoded"
    }

    private fun escapeHtml(raw: String): String =
        raw.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
}
