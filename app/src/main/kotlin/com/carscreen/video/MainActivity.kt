package com.carscreen.video

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setBackgroundColor(Color.parseColor("#0B1F1E"))
        }

        fun text(t: String, size: Float, bold: Boolean = false, color: String = "#E6F4F1") =
            TextView(this).apply {
                text = t; textSize = size; setTextColor(Color.parseColor(color))
                if (bold) typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.START
                setPadding(0, 0, 0, pad / 2)
            }

        fun button(t: String, onClick: () -> Unit) = Button(this).apply {
            text = t; setOnClickListener { onClick() }
        }

        root.addView(text("🚗 سينما السيارة", 26f, true))
        root.addView(text("اختر فيديوهات من هاتفك أو ضع رابطاً، ثم افتح التطبيق على شاشة السيارة.", 15f))

        root.addView(button("📁 اختيار فيديوهات من الهاتف") {
            startActivityForResult(
                Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "video/*"
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                    addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }, 1
            )
        })

        val url = EditText(this).apply {
            hint = "أو رابط فيديو مباشر (mp4 / m3u8)"
            setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }
        root.addView(url)
        root.addView(button("🔗 إضافة الرابط") {
            val u = url.text.toString().trim()
            if (u.startsWith("http")) {
                Store.save(this, Store.load(this) + u); url.setText(""); refresh()
            } else Toast.makeText(this, "الرابط يجب أن يبدأ بـ http", Toast.LENGTH_SHORT).show()
        })
        root.addView(button("🗑 مسح القائمة") { Store.save(this, emptyList()); refresh() })
        root.addView(button("🔄 تحديث الظهور في السيارة") { poke(true) })

        status = text("", 15f, color = "#9FD8CF")
        root.addView(status)

        root.addView(text(
            "الخطوات لمرة واحدة:\n" +
            "1) إعدادات Android Auto ← اضغط على «الإصدار» 10 مرات لتفعيل وضع المطوّر.\n" +
            "2) ⋮ ← إعدادات المطوّر ← فعّل «مصادر غير معروفة».\n" +
            "3) وصّل الهاتف بالسيارة بالكيبل، وستجد «سينما السيارة» ضمن التطبيقات (تصنيف الملاحة).\n\n" +
            "للاستعمال والسيارة واقفة فقط.", 14f, color = "#C9D6D4"))

        setContentView(ScrollView(this).apply { addView(root); setBackgroundColor(Color.parseColor("#0B1F1E")) })
        refresh()
    }

    // تعطيل ثم تفعيل خدمة السيارة يُطلق PACKAGE_CHANGED فيعيد Android Auto فحص التطبيق
    // (الفحص الأول يحدث قبل تحميل إعداد «مصادر غير معروفة» في بداية الجلسة).
    private fun poke(toast: Boolean) {
        val cn = android.content.ComponentName(this, CarVideoService::class.java)
        val pm = packageManager
        pm.setComponentEnabledSetting(cn,
            android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            android.content.pm.PackageManager.DONT_KILL_APP)
        window.decorView.postDelayed({
            pm.setComponentEnabledSetting(cn,
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                android.content.pm.PackageManager.DONT_KILL_APP)
            if (toast) Toast.makeText(this, "تم. افتح قائمة التطبيقات في السيارة", Toast.LENGTH_LONG).show()
        }, 1500)
    }

    private fun refresh() {
        val n = Store.load(this).size
        status.text = if (n == 0) "القائمة فارغة." else "عدد العناصر في القائمة: $n"
        PlayerHolder.reload(this)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 1 || resultCode != RESULT_OK || data == null) return
        val uris = mutableListOf<android.net.Uri>()
        data.data?.let { uris += it }
        data.clipData?.let { c -> for (i in 0 until c.itemCount) uris += c.getItemAt(i).uri }
        uris.forEach {
            try { contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
        }
        Store.save(this, Store.load(this) + uris.map { it.toString() })
        refresh()
    }
}
