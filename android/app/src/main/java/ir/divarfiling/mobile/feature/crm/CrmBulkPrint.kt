package ir.divarfiling.mobile.feature.crm

import android.content.Context
import android.app.AlertDialog
import android.print.PrintDocumentAdapter
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import ir.divarfiling.mobile.core.design.DateUtils
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.text.TextUtils
import android.widget.Toast

internal object CrmBulkPrint {
    fun open(context: Context, title: String, headers: List<String>, rows: List<List<String>>) {
        if (rows.isEmpty() || headers.isEmpty()) return
        val checked = BooleanArray(headers.size) { true }
        val dialog = AlertDialog.Builder(context)
            .setTitle("تنظیمات چاپ")
            .setMultiChoiceItems(headers.toTypedArray(), checked) { _, index, value -> checked[index] = value }
            .setNegativeButton("انصراف", null)
            .setPositiveButton("پیش‌نمایش چاپ", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val indices = headers.indices.filter { checked[it] }
                if (indices.isEmpty()) {
                    Toast.makeText(context, "حداقل یک ستون انتخاب کنید", Toast.LENGTH_SHORT).show()
                } else {
                    dialog.dismiss()
                    print(context, title, indices.map { headers[it] }, rows.map { row -> indices.map { row.getOrNull(it).orEmpty() } })
                }
            }
        }
        dialog.show()
    }

    private fun print(context: Context, title: String, headers: List<String>, rows: List<List<String>>) {
        val manager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (manager == null) {
            Toast.makeText(context, "سرویس چاپ در دسترس نیست", Toast.LENGTH_SHORT).show()
            return
        }
        fun escape(value: String) = TextUtils.htmlEncode(value)
        val html = buildString {
            append("<html dir='rtl' lang='fa'><head><meta charset='UTF-8'><style>")
            append("body{font-family:sans-serif;font-size:12px;color:#222}table{width:100%;border-collapse:collapse;table-layout:fixed}th,td{border:1px solid #ccc;padding:8px;overflow-wrap:anywhere;text-align:right}th{background:#eee}thead{display:table-header-group}tr{page-break-inside:avoid}h2{font-size:18px}</style></head><body>")
            append("<header style=\"border-bottom:2px solid #444;margin-bottom:16px;padding-bottom:8px\"><strong>فایلینگ دیوار</strong><h2>"+escape(title)+"</h2><div>تاریخ: "+escape(DateUtils.todayJalaliLabel())+" | تعداد: "+escape(DateUtils.toPersianDigits(rows.size.toString()))+"</div></header><table><thead><tr>")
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
                    val delegate = webView.createPrintDocumentAdapter(title)
                    val adapter = object : PrintDocumentAdapter() {
                        override fun onStart() = delegate.onStart()
                        override fun onLayout(oldAttributes: PrintAttributes?, newAttributes: PrintAttributes?, cancellationSignal: CancellationSignal?, callback: LayoutResultCallback?, extras: Bundle?) {
                            delegate.onLayout(oldAttributes, newAttributes, cancellationSignal, callback, extras)
                        }
                        override fun onWrite(pages: Array<out PageRange>?, destination: ParcelFileDescriptor?, cancellationSignal: CancellationSignal?, callback: WriteResultCallback?) {
                            delegate.onWrite(pages, destination, cancellationSignal, callback)
                        }
                        override fun onFinish() {
                            try { delegate.onFinish() } finally { webView.destroy() }
                        }
                    }
                    manager.print(title, adapter,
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
