package ir.divarfiling.mobile.feature.crm

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.text.TextUtils
import android.widget.Toast

internal object CrmBulkPrint {
    fun open(context: Context, title: String, headers: List<String>, rows: List<List<String>>) {
        if (rows.isEmpty()) return
        val manager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (manager == null) {
            Toast.makeText(context, "سرویس چاپ در دسترس نیست", Toast.LENGTH_SHORT).show()
            return
        }
        fun escape(value: String) = TextUtils.htmlEncode(value)
        val html = buildString {
            append("<html dir='rtl' lang='fa'><head><meta charset='UTF-8'><style>")
            append("body{font-family:sans-serif;font-size:12px;color:#222}table{width:100%;border-collapse:collapse;table-layout:fixed}th,td{border:1px solid #ccc;padding:8px;overflow-wrap:anywhere;text-align:right}th{background:#eee}thead{display:table-header-group}tr{page-break-inside:avoid}h2{font-size:18px}</style></head><body>")
            append("<h2>"+escape(title)+"</h2><table><thead><tr>")
            headers.forEach { append("<th>"+escape(it)+"</th>") }
            append("</tr></thead><tbody>")
            rows.forEach { row ->
                append("<tr>")
                headers.indices.forEach { index -> append("<td>"+escape(row.getOrNull(index).orEmpty())+"</td>") }
                append("</tr>")
            }
            append("</tbody></table></body></html>")
        }
        val view = WebView(context)
        view.settings.javaScriptEnabled = false
        view.settings.blockNetworkLoads = true
        var started = false
        view.webViewClient = object : WebViewClient() {
            override fun onPageFinished(webView: WebView, url: String?) {
                if (started) return
                started = true
                try {
                    manager.print(title, webView.createPrintDocumentAdapter(title),
                        PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
                } catch (_: Exception) {
                    webView.destroy()
                    Toast.makeText(context, "امکان شروع چاپ نیست", Toast.LENGTH_SHORT).show()
                }
            }
        }
        view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
