package com.primaryschool.nbgps.data.remote

/**
 * Envelope returned by the NBGPS Google Apps Script Web App.
 *
 * Every endpoint replies with the same JSON shape:
 * ```json
 * { "ok": true,  "data": ... }
 * { "ok": false, "error": "..." }
 * ```
 *
 * Repositories collapse this into [NetworkResponse] for the UI.
 */
data class SheetResponse<T>(
    val ok: Boolean = false,
    val data: T? = null,
    val error: String? = null
)
