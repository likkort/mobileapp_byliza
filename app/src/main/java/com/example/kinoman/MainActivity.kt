package com.example.kinoman

import android.app.Activity
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.*
import org.json.JSONArray

data class Film(
    val id: Int, val title: String, val year: String, val genre: String,
    val description: String, val posterRes: Int
)

class MainActivity : Activity() {
    private val bg = Color.rgb(16, 13, 24)
    private val surface = Color.rgb(29, 23, 40)
    private val accent = Color.rgb(185, 154, 239)
    private val primary = Color.rgb(247, 242, 255)
    private val secondary = Color.rgb(184, 174, 199)
    private lateinit var content: FrameLayout
    private lateinit var bottom: LinearLayout
    private lateinit var prefs: android.content.SharedPreferences
    private var page = "home"
    private var selectedFilm: Film? = null
    private val favorites = linkedSetOf<Int>()
    private val watched = linkedSetOf<Int>()

    private val films by lazy { listOf(
        Film(1, "Интерстеллар", "2014", "Фантастика", "Команда исследователей отправляется в космическое путешествие, чтобы найти новый дом для человечества.", R.drawable.poster_interstellar),
        Film(2, "Начало", "2010", "Триллер", "Профессионал проникает в сны людей и получает необычное задание — внедрить идею.", R.drawable.poster_inception),
        Film(3, "Дюна", "2021", "Фантастика", "История Пола Атрейдеса, которому предстоит отправиться на опасную пустынную планету.", R.drawable.poster_dune),
        Film(4, "Гарри Поттер", "2001", "Фэнтези", "Юный волшебник узнаёт о своём происхождении и поступает в школу магии.", R.drawable.poster_harry_potter),
        Film(5, "Матрица", "1999", "Фантастика", "Программист обнаруживает, что привычная реальность совсем не такая, какой кажется.", R.drawable.poster_matrix),
        Film(6, "Паразиты", "2019", "Драма", "Две семьи из разных социальных миров оказываются связаны неожиданным образом.", R.drawable.poster_parasite),
        Film(7, "Остров проклятых", "2010", "Детектив", "Два федеральных маршала расследуют исчезновение пациентки закрытой клиники.", R.drawable.poster_shutter_island),
        Film(8, "Человек-паук", "2018", "Анимация", "Подросток открывает в себе необычные способности и знакомится с другими версиями героя.", R.drawable.poster_spider_verse),
        Film(9, "Зелёная миля", "1999", "Драма", "Надзиратель блока смертников встречает необычного заключённого с удивительным даром.", R.drawable.poster_green_mile)
    ) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        content = findViewById(R.id.content)
        bottom = findViewById(R.id.bottomBar)
        prefs = getSharedPreferences("kinoman_local", MODE_PRIVATE)
        favorites.addAll(loadIds("favorites"))
        watched.addAll(loadIds("watched"))
        // Демонстрационный список при первом запуске. Далее изменения сохраняются на устройстве.
        if (!prefs.contains("favorites")) {
            favorites.addAll(listOf(1, 2, 3, 4, 5, 6))
            saveIds("favorites", favorites)
        }
        findViewById<View>(R.id.menuButton).setOnClickListener { showSupportSheet() }
        showPage("home")
    }

    private fun loadIds(key: String): List<Int> {
        val arr = JSONArray(prefs.getString(key, "[]") ?: "[]")
        return (0 until arr.length()).map { arr.getInt(it) }
    }

    private fun saveIds(key: String, values: Set<Int>) {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun showPage(name: String) {
        page = name
        selectedFilm = null
        render()
    }

    private fun render() {
        content.removeAllViews()
        when (page) {
            "home" -> renderHome()
            "search" -> renderSearch()
            "profile" -> renderProfile()
            "watched" -> renderFilmGrid("Просмотрено", watched.toList(), false)
            "detail" -> renderDetail()
        }
        renderBottom()
    }

    private fun renderBottom() {
        bottom.removeAllViews()
        val tabs = listOf(Triple("⌕", "Поиск", "search"), Triple("⌂", "Home", "home"), Triple("●", "Профиль", "profile"))
        tabs.forEach { (symbol, label, key) ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
                setOnClickListener { showPage(key) }
            }
            item.addView(TextView(this).apply {
                text = symbol; textSize = 29f; gravity = Gravity.CENTER
                setTextColor(if (page == key || (page == "detail" && key == "home")) accent else Color.BLACK)
            })
            item.addView(TextView(this).apply {
                text = label; textSize = 12f; gravity = Gravity.CENTER; setTextColor(Color.BLACK)
            })
            bottom.addView(item)
        }
    }

    private fun baseColumn(): LinearLayout {
        val scroll = ScrollView(this).apply { isFillViewport = true; setBackgroundColor(bg) }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(24))
        }
        scroll.addView(column)
        content.addView(scroll)
        return column
    }

    private fun heading(parent: LinearLayout, title: String, subtitle: String? = null) {
        parent.addView(TextView(this).apply {
            text = title; textSize = 25f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(primary); setPadding(0, dp(7), 0, dp(5))
        })
        if (subtitle != null) parent.addView(TextView(this).apply {
            text = subtitle; textSize = 13f; setTextColor(secondary)
            setPadding(0, 0, 0, dp(15))
        })
    }

    // Главная страница сразу показывает watchlist — отдельный переход в профиль не нужен.
    private fun renderHome() {
        val col = baseColumn()
        heading(col, "Watchlist", "Твоя коллекция фильмов")
        if (favorites.isEmpty()) {
            emptyState(col, "Список пока пуст", "Найди фильм в каталоге и добавь его в избранное.")
            actionButton(col, "Найти фильмы") { showPage("search") }
        } else {
            addGrid(col, films.filter { favorites.contains(it.id) }, true, fixedThreeColumns = true)
        }
        heading(col, "Открой что-нибудь новое", "Подборка фильмов")
        val recommendations = films.filter { !favorites.contains(it.id) }
        if (recommendations.isEmpty()) {
            TextView(this).apply {
                text = "Вы добавили все фильмы из ассортимента, ожидайте новые"
                textSize = 14f
                setTextColor(secondary)
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(18), dp(12), dp(24))
            }.also { col.addView(it, LinearLayout.LayoutParams(-1, -2)) }
        } else {
            addGrid(col, recommendations.take(3), false, fixedThreeColumns = true)
        }
    }

    private fun renderSearch() {
        val col = baseColumn()
        heading(col, "Поиск", "Найди фильм по названию или жанру")
        val input = EditText(this).apply {
            hint = "Название фильма или жанр"
            setHintTextColor(secondary); setTextColor(primary); textSize = 15f
            setSingleLine(true); setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(intArrayOf(surface, surface), 14)
        }
        col.addView(input, LinearLayout.LayoutParams(-1, dp(50)).apply { bottomMargin = dp(12) })
        val result = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(result)
        fun update(query: String) {
            result.removeAllViews()
            val found = films.filter { it.title.contains(query, true) || it.genre.contains(query, true) }
            if (found.isEmpty()) emptyState(result, "Ничего не найдено", "Попробуй изменить запрос.")
            else addGrid(result, found, false, fixedThreeColumns = false)
        }
        update("")
        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { update(s.toString()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
    }

    private fun renderProfile() {
        val col = baseColumn()
        heading(col, "Профиль", "Твоя личная киноколлекция")
        val avatar = TextView(this).apply {
            text = "К"; textSize = 42f; gravity = Gravity.CENTER
            setTextColor(bg); typeface = Typeface.DEFAULT_BOLD
            background = rounded(intArrayOf(accent, 0xFF8B70C2.toInt()), 100)
        }
        col.addView(avatar, LinearLayout.LayoutParams(dp(88), dp(88)).apply {
            gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(18); bottomMargin = dp(12)
        })
        col.addView(TextView(this).apply {
            text = "Киноман"; textSize = 21f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(primary); gravity = Gravity.CENTER
        })
        statCard(col, "♡  Фильмов в watchlist", "${favorites.size} фильмов") { showPage("home") }
        statCard(col, "✓  Просмотрено", "${watched.size} фильмов") { showPage("watched") }
        statCard(col, "⌕  Найти фильм", "Открыть каталог") { showPage("search") }
        TextView(this).apply {
            text = "Все списки хранятся только на этом устройстве."
            textSize = 12f; setTextColor(secondary); gravity = Gravity.CENTER
            setPadding(0, dp(28), 0, 0)
        }.also { col.addView(it) }
    }

    private fun renderFilmGrid(title: String, ids: List<Int>, removable: Boolean) {
        val col = baseColumn(); heading(col, title)
        val list = films.filter { ids.contains(it.id) }
        if (list.isEmpty()) emptyState(col, "Здесь пока пусто", "Отмеченные фильмы появятся здесь.")
        else addGrid(col, list, removable, fixedThreeColumns = true)
    }

    private fun renderDetail() {
        val film = selectedFilm ?: return showPage("home")
        val col = baseColumn()
        val poster = ImageView(this).apply {
            // FIT_CENTER показывает постер целиком, не увеличивая и не обрезая края.
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = rounded(intArrayOf(surface, surface), 16)
            clipToOutline = true
            adjustViewBounds = false
            tag = film.id
        }
        val posterWidth = resources.displayMetrics.widthPixels - dp(36)
        val posterHeight = (posterWidth * 1.5f).toInt()
        col.addView(poster, LinearLayout.LayoutParams(-1, posterHeight).apply {
            bottomMargin = dp(14)
        })
        loadPoster(poster, film)
        heading(col, film.title, "${film.year}  •  ${film.genre}")
        col.addView(TextView(this).apply {
            text = film.description; textSize = 15f; setTextColor(secondary)
            setLineSpacing(dp(3).toFloat(), 1f); setPadding(0, dp(4), 0, dp(18))
        })
        lateinit var favoriteButton: TextView
        favoriteButton = actionButton(
            col,
            if (favorites.contains(film.id)) "♥  Убрать из избранного" else "♡  Добавить в избранное"
        ) {
            if (favorites.contains(film.id)) favorites.remove(film.id) else favorites.add(film.id)
            saveIds("favorites", favorites)
            favoriteButton.text = if (favorites.contains(film.id)) {
                "♥  Убрать из избранного"
            } else {
                "♡  Добавить в избранное"
            }
        }

        lateinit var watchedButton: TextView
        watchedButton = actionButton(
            col,
            if (watched.contains(film.id)) "✓  Убрать из просмотренных" else "Отметить как просмотренный"
        ) {
            if (watched.contains(film.id)) watched.remove(film.id) else watched.add(film.id)
            saveIds("watched", watched)
            watchedButton.text = if (watched.contains(film.id)) {
                "✓  Убрать из просмотренных"
            } else {
                "Отметить как просмотренный"
            }
        }
        actionButton(col, "←  Назад") { showPage("search") }
    }

    private fun openFilm(film: Film) {
        selectedFilm = film; page = "detail"; render()
    }

    private fun addGrid(parent: LinearLayout, items: List<Film>, showRemove: Boolean, fixedThreeColumns: Boolean) {
        if (items.isEmpty()) return

        val rows = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        parent.addView(rows, LinearLayout.LayoutParams(-1, -2))

        val availableWidth = resources.displayMetrics.widthPixels - dp(36)
        val gap = dp(10)

        fun cardWidthFor(count: Int): Int {
            // В Watchlist сетка всегда рассчитана на три колонки:
            // количество фильмов не меняет размер постеров.
            // В поиске оставляем адаптивный размер для одного или двух результатов.
            return if (fixedThreeColumns) {
                (availableWidth - gap * 2) / 3
            } else {
                when (count) {
                    1 -> (availableWidth * 0.62f).toInt().coerceAtMost(dp(230))
                    2 -> (availableWidth - gap) / 2
                    else -> (availableWidth - gap * 2) / 3
                }
            }
        }

        fun createCard(film: Film, width: Int): View {
            val height = (width * 1.5f).toInt()
            val card = FrameLayout(this).apply {
                background = rounded(intArrayOf(surface, surface), 12)
                clipToOutline = true
                setOnClickListener { openFilm(film) }
            }

            val image = ImageView(this).apply {
                // FIT_CENTER увеличивает постер до максимально возможного размера
                // внутри области, сохраняя пропорции и показывая все края.
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = "Постер фильма ${film.title}"
                tag = film.id
            }
            card.addView(image, FrameLayout.LayoutParams(-1, -1))
            loadPoster(image, film)

            if (showRemove) {
                val remove = TextView(this).apply {
                    text = "×"
                    textSize = 21f
                    gravity = Gravity.CENTER
                    setTextColor(Color.BLACK)
                    background = rounded(intArrayOf(Color.WHITE, Color.WHITE), 30)
                    setOnClickListener {
                        favorites.remove(film.id)
                        saveIds("favorites", favorites)
                        render()
                    }
                }
                card.addView(remove, FrameLayout.LayoutParams(dp(27), dp(27), Gravity.TOP or Gravity.END).apply {
                    setMargins(0, dp(5), dp(5), 0)
                })
            }
            return card
        }

        items.chunked(3).forEach { rowItems ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                // В Watchlist последняя неполная строка не растягивается:
                // карточки остаются того же размера и выравниваются слева.
                gravity = if (fixedThreeColumns) Gravity.START else Gravity.CENTER
            }
            val width = cardWidthFor(rowItems.size)
            val height = (width * 1.5f).toInt()
            rows.addView(row, LinearLayout.LayoutParams(-1, height + dp(12)))

            rowItems.forEachIndexed { index, film ->
                val params = LinearLayout.LayoutParams(width, height).apply {
                    if (index > 0) leftMargin = gap
                    topMargin = dp(5)
                    bottomMargin = dp(7)
                }
                row.addView(createCard(film, width), params)
            }
        }
    }

    // Постеры хранятся в res/drawable-nodpi и входят в APK.
    // Поэтому изображения открываются без интернета и не требуют кэширования.
    private fun loadPoster(imageView: ImageView, film: Film) {
        imageView.setImageResource(film.posterRes)
        imageView.contentDescription = "Постер фильма ${film.title}"
    }

    private fun statCard(parent: LinearLayout, title: String, detail: String, click: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(13), dp(16), dp(13))
            background = rounded(intArrayOf(surface, surface), 14); setOnClickListener { click() }
        }
        row.addView(TextView(this).apply { text = title; textSize = 16f; setTextColor(primary); typeface = Typeface.DEFAULT_BOLD })
        row.addView(TextView(this).apply { text = detail; textSize = 12f; setTextColor(secondary) })
        parent.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
    }

    private fun actionButton(parent: LinearLayout, label: String, click: () -> Unit): TextView {
        val button = TextView(this).apply {
            text = label; textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setTextColor(bg)
            background = rounded(intArrayOf(accent, 0xFF9B7AD8.toInt()), 14)
            setPadding(dp(12), dp(14), dp(12), dp(14))
            setOnClickListener { click() }
        }
        parent.addView(button, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        return button
    }

    private fun emptyState(parent: LinearLayout, title: String, message: String) {
        parent.addView(TextView(this).apply {
            text = title; textSize = 18f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(primary); gravity = Gravity.CENTER; setPadding(0, dp(45), 0, dp(8))
        })
        parent.addView(TextView(this).apply {
            text = message; textSize = 13f; setTextColor(secondary); gravity = Gravity.CENTER
        })
    }

    // Нижняя выдвижная панель вместо маленького центрального диалога.
    private fun showSupportSheet() {
        val dialog = Dialog(this)
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(12), dp(22), dp(24))
            background = GradientDrawable().apply {
                setColor(surface); cornerRadii = floatArrayOf(dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat(), 0f, 0f, 0f, 0f)
            }
        }
        val handle = View(this).apply {
            background = rounded(intArrayOf(0xFF776B88.toInt(), 0xFF776B88.toInt()), 20)
        }
        panel.addView(handle, LinearLayout.LayoutParams(dp(42), dp(5)).apply { gravity = Gravity.CENTER; bottomMargin = dp(18) })
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; orientation = LinearLayout.HORIZONTAL }
        top.addView(TextView(this).apply {
            text = "Связь с нами"; textSize = 22f; typeface = Typeface.DEFAULT_BOLD; setTextColor(primary)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(TextView(this).apply {
            text = "✕"; textSize = 21f; setTextColor(secondary); gravity = Gravity.CENTER
            setOnClickListener { dialog.dismiss() }
        }, LinearLayout.LayoutParams(dp(40), dp(40)))
        panel.addView(top)
        panel.addView(TextView(this).apply {
            text = "Если возник вопрос или нужна помощь — напиши нам."
            textSize = 13f; setTextColor(secondary); setPadding(0, dp(5), 0, dp(18))
        })
        sheetRow(panel, "✉", "Служба поддержки", "Написать обращение") {
            openEmail("support@kinoman.ru", "Обращение в службу поддержки")
        }
        sheetRow(panel, "＠", "Корпоративная почта", "support@kinoman.ru · нажми, чтобы скопировать") {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Email", "support@kinoman.ru"))
            Toast.makeText(this, "Адрес почты скопирован", Toast.LENGTH_SHORT).show()
        }
        panel.addView(TextView(this).apply {
            text = "КИНОМАН  •  Спасибо, что выбираешь нас"
            textSize = 11f; setTextColor(secondary); gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(2))
        })
        dialog.setContentView(panel)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setDimAmount(0.55f)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.52f).toInt())
            setGravity(Gravity.BOTTOM)
        }
        dialog.show()
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, (resources.displayMetrics.heightPixels * 0.52f).toInt())
            setGravity(Gravity.BOTTOM)
        }
    }

    private fun sheetRow(parent: LinearLayout, icon: String, title: String, detail: String, click: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(14), dp(12), dp(14))
            background = rounded(intArrayOf(0xFF332A43.toInt(), 0xFF332A43.toInt()), 15)
            setOnClickListener { click() }
        }
        row.addView(TextView(this).apply {
            text = icon; textSize = 24f; setTextColor(accent); gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(dp(42), dp(42)))
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
        texts.addView(TextView(this).apply { text = title; textSize = 15f; typeface = Typeface.DEFAULT_BOLD; setTextColor(primary) })
        texts.addView(TextView(this).apply { text = detail; textSize = 11f; setTextColor(secondary) })
        row.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(this).apply { text = "›"; textSize = 25f; setTextColor(secondary) })
        parent.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun openEmail(address: String, subject: String) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$address"))
        intent.putExtra(Intent.EXTRA_SUBJECT, subject)
        try { startActivity(intent) }
        catch (_: Exception) { Toast.makeText(this, "На устройстве не найдено почтовое приложение", Toast.LENGTH_SHORT).show() }
    }

    private fun rounded(colors: IntArray, radius: Int): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply { cornerRadius = dp(radius).toFloat() }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
