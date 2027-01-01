package ir.divarfiling.mobile.feature.crm

import android.content.Context
import android.app.Activity
import android.content.ContextWrapper
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import android.webkit.RenderProcessGoneDetail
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
    private fun activityOf(context: Context): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> if (context.baseContext !== context) activityOf(context.baseContext) else null
        else -> null
    }

    fun open(context: Context, title: String, headers: List<String>, rows: List<List<String>>) {
        val activity = activityOf(context) ?: return
        if (activity.isFinishing || activity.isDestroyed) return
        if (rows.isEmpty() || headers.isEmpty()) return
        val checked = BooleanArray(headers.size) { true }
        val dialog = AlertDialog.Builder(activity)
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
                    print(activity, title, indices.map { headers[it] }, rows.map { row -> indices.map { row.getOrNull(it).orEmpty() } })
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
        val view = try { WebView(context) } catch (_: Exception) {
            Toast.makeText(context, "پیش‌نمایش چاپ در دسترس نیست", Toast.LENGTH_SHORT).show()
            return
        }
        view.settings.javaScriptEnabled = false
        view.settings.blockNetworkLoads = true
        view.settings.allowFileAccess = false
        view.settings.allowContentAccess = false
        var started = false
        var released = false
        fun release() {
            if (released) return
            released = true
            view.stopLoading()
            view.destroy()
        }
        view.webViewClient = object : WebViewClient() {
            override fun onReceivedError(webView: WebView, request: WebResourceRequest, error: WebResourceError) {
                if (request.isForMainFrame && !started) {
                    release()
                    Toast.makeText(context, "بارگذاری پیش‌نمایش ناموفق بود", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onRenderProcessGone(webView: WebView, detail: RenderProcessGoneDetail): Boolean {
                release()
                return true
            }
            override fun onPageFinished(webView: WebView, url: String?) {
                if (started || released) return
                val activity = activityOf(context)
                if (activity == null || activity.isFinishing || activity.isDestroyed) { release(); return }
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
                            try { delegate.onFinish() } finally { release() }
                        }
                    }
                    manager.print(title, adapter,
                        PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build())
                } catch (_: Exception) {
                    release()
                    Toast.makeText(context, "امکان شروع چاپ نیست", Toast.LENGTH_SHORT).show()
                }
            }
        }
        try {
            view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        } catch (_: Exception) {
            release()
            Toast.makeText(context, "بارگذاری پیش‌نمایش ناموفق بود", Toast.LENGTH_SHORT).show()
        }
    }
}
