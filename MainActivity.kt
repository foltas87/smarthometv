package cz.smarthometv

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private var accent = Color.rgb(75, 170, 235)
    private var backgroundColor = Color.rgb(16, 24, 39)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        showHome()
    }

    private fun showHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(34, 22, 34, 22)
            setBackgroundColor(backgroundColor)
            isFocusableInTouchMode = true
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "SMART HOME TV"
            textSize = 27f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        val date = TextView(this).apply {
            text = SimpleDateFormat("EEEE  d. M.  HH:mm", Locale("cs", "CZ")).format(Date())
            textSize = 16f
            setTextColor(Color.LTGRAY)
        }
        header.addView(date)
        root.addView(header)
        addPanel("VÍTEJ DOMA", "Počasí pro Hlučín a aktuální novinky doplníme v další verzi.")
        addSection("ZÁBAVA")
        val entertainment = row()
        addTile(entertainment, "KODI", "Spustit Kodi") { launchPackage("org.xbmc.kodi") }
        addTile(entertainment, "PRIMA+", "Otevřít aplikaci") { launchByName("prima") }
        addTile(entertainment, "ONEPLAY", "Otevřít aplikaci") { launchByName("oneplay") }
        root.addView(entertainment)
        addSection("CHYTRÁ DOMÁCNOST")
        val smart = row()
        addTile(smart, "TAPO C200", "Kamera – nastavení připojení") { info("Tapo C200", "Lokální obraz doplníme po nastavení IP adresy a kamerového účtu.") }
        addTile(smart, "IKEA ZÁSUVKA", "TRÅDFRI Gateway") { info("IKEA TRÅDFRI", "Pro ovládání bude potřeba lokální adresa gateway a ověřené přístupové údaje.") }
        root.addView(smart)
        addSection("MOJE APLIKACE")
        val apps = row()
        addTile(apps, "VŠECHNY APLIKACE", "Zobrazit nainstalované aplikace") { showApps() }
        addTile(apps, "NASTAVENÍ VZHLEDU", "Barvy a pozadí") { showAppearance() }
        root.addView(apps)
        val note = TextView(this).apply {
            text = "Ovládání: šipky • OK • Zpět"
            textSize = 13f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 0)
        }
        root.addView(note)
        setContentView(root)
        root.requestFocus()
    }

    private fun addSection(label: String) {
        val t = TextView(this).apply {
            text = label
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accent)
            setPadding(2, 22, 0, 8)
        }
        root.addView(t)
    }

    private fun addPanel(heading: String, body: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(Color.rgb(38, 59, 84))
        }
        val h = TextView(this).apply { text = heading; textSize = 15f; setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD }
        val b = TextView(this).apply { text = body; textSize = 16f; setTextColor(Color.LTGRAY); setPadding(0, 5, 0, 0) }
        box.addView(h); box.addView(b)
        val p = LinearLayout.LayoutParams(-1, -2); p.topMargin = 18
        root.addView(box, p)
    }

    private fun row() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun addTile(parent: LinearLayout, name: String, detail: String, action: () -> Unit) {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(10, 14, 10, 14)
            setBackgroundColor(Color.rgb(38, 59, 84))
            isFocusable = true
            isClickable = true
            setOnClickListener { action() }
            setOnFocusChangeListener { v, focused ->
                v.setBackgroundColor(if (focused) accent else Color.rgb(38, 59, 84))
                v.scaleX = if (focused) 1.035f else 1f
                v.scaleY = if (focused) 1.035f else 1f
            }
        }
        val t = TextView(this).apply { text = name; textSize = 17f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE); gravity = Gravity.CENTER }
        val d = TextView(this).apply { text = detail; textSize = 11f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER; setPadding(0, 6, 0, 0) }
        tile.addView(t); tile.addView(d)
        val lp = LinearLayout.LayoutParams(0, 88, 1f); lp.setMargins(5, 2, 5, 2)
        parent.addView(tile, lp)
    }

    private fun launchPackage(pkg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) startActivity(intent) else info("Aplikace není nalezena", "Kodi zatím není v zařízení nainstalované.")
    }

    private fun launchByName(part: String) {
        val matches = installedLaunchables().filter { it.second.contains(part, true) }
        if (matches.isNotEmpty()) startActivity(matches.first().third)
        else info("Aplikace nenalezena", "Nainstaluj aplikaci a najdeš ji také v části Moje aplikace.")
    }

    private fun installedLaunchables(): List<Triple<String, String, Intent>> {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL).mapNotNull {
            val label = it.loadLabel(pm).toString()
            val launch = pm.getLaunchIntentForPackage(it.activityInfo.packageName) ?: return@mapNotNull null
            Triple(it.activityInfo.packageName, label, launch)
        }.distinctBy { it.first }.sortedBy { it.second.lowercase() }
    }

    private fun showApps() {
        val list = installedLaunchables()
        val scroll = ScrollView(this)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(30, 20, 30, 20); setBackgroundColor(backgroundColor) }
        val heading = TextView(this).apply { text = "MOJE APLIKACE  •  Zpět = domů"; textSize = 23f; setTextColor(Color.WHITE); setPadding(0, 0, 0, 18) }
        col.addView(heading)
        list.forEach { item ->
            val b = Button(this).apply { text = item.second; textSize = 18f; isAllCaps = false; setOnClickListener { startActivity(item.third) } }
            col.addView(b, LinearLayout.LayoutParams(-1, 64))
        }
        scroll.addView(col); setContentView(scroll)
    }

    private fun showAppearance() {
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(34, 25, 34, 25); setBackgroundColor(backgroundColor) }
        val heading = TextView(this).apply { text = "VZHLED"; textSize = 25f; setTextColor(Color.WHITE); setPadding(0, 0, 0, 18) }
        col.addView(heading)
        val colors = listOf("Modrá" to Color.rgb(75,170,235), "Fialová" to Color.rgb(155,110,220), "Zelená" to Color.rgb(65,170,125), "Oranžová" to Color.rgb(225,145,65))
        colors.forEach { (name, color) ->
            val b = Button(this).apply { text = name; isAllCaps = false; setOnClickListener { accent = color; showHome() } }
            col.addView(b, LinearLayout.LayoutParams(-1, 58))
        }
        val back = Button(this).apply { text = "Zpět"; setOnClickListener { showHome() } }
        col.addView(back)
        setContentView(col)
    }

    private fun info(title: String, message: String) {
        android.app.AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("OK", null).show()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() { showHome() }
}
