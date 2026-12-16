package com.example.kinoman

import android.app.Activity
import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.LinearGradient
import android.graphics.Shader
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
    private var previousPage = "home"
    private var searchQuery = ""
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
        Film(9, "Зелёная миля", "1999", "Драма", "Надзиратель блока смертников встречает необычного заключённого с удивительным даром.", R.drawable.poster_green_mile),
        Film(10, "Побег из Шоушенка", "1994", "Драма", "История дружбы, надежды и стремления к свободе в стенах тюрьмы.", R.drawable.poster_shawshank),
        Film(11, "Крёстный отец", "1972", "Криминал", "Семейная сага о власти, верности и преступном мире.", R.drawable.poster_godfather),
        Film(12, "Форрест Гамп", "1994", "Драма", "Необычная жизнь простодушного человека на фоне важных событий истории.", R.drawable.poster_forest_gump),
        Film(13, "Титаник", "1997", "Мелодрама", "История любви двух молодых людей на борту знаменитого лайнера.", R.drawable.poster_titanic),
        Film(14, "Гладиатор", "2000", "Боевик", "Римский полководец становится гладиатором и ищет справедливости.", R.drawable.poster_gladiator),
        Film(15, "Властелин колец: Братство кольца", "2001", "Фэнтези", "Хоббит отправляется в опасное путешествие, чтобы уничтожить кольцо.", R.drawable.poster_lotr_fellowship),
        Film(16, "Хоббит: Нежданное путешествие", "2012", "Фэнтези", "Бильбо присоединяется к гномам в походе к Одинокой горе.", R.drawable.poster_hobbit),
        Film(17, "Пираты Карибского моря", "2003", "Приключения", "Капитан Джек Воробей ввязывается в опасные морские приключения.", R.drawable.poster_pirates),
        Film(18, "Назад в будущее", "1985", "Фантастика", "Подросток случайно отправляется в прошлое на машине времени.", R.drawable.poster_back_to_future),
        Film(19, "Терминатор 2: Судный день", "1991", "Фантастика", "Защитник из будущего должен уберечь мальчика от опасного киборга.", R.drawable.poster_terminator2),
        Film(20, "Чужой", "1979", "Ужасы", "Экипаж космического корабля сталкивается с неизвестной формой жизни.", R.drawable.poster_alien),
        Film(21, "Сияние", "1980", "Ужасы", "Писатель с семьёй проводит зиму в изолированном отеле.", R.drawable.poster_shining),
        Film(22, "Оно", "2017", "Ужасы", "Компания друзей сталкивается с древним злом в маленьком городе.", R.drawable.poster_it),
        Film(23, "Заклятие", "2013", "Ужасы", "Исследователи паранормального помогают семье в старом доме.", R.drawable.poster_conjuring),
        Film(24, "Достать ножи", "2019", "Детектив", "Частный детектив расследует загадочную смерть главы богатой семьи.", R.drawable.poster_knives_out),
        Film(25, "Семь", "1995", "Триллер", "Два детектива ищут преступника, вдохновлённого семью смертными грехами.", R.drawable.poster_seven),
        Film(26, "Молчание ягнят", "1991", "Триллер", "Молодая сотрудница ФБР обращается за помощью к опасному заключённому.", R.drawable.poster_silence_lambs),
        Film(27, "Престиж", "2006", "Триллер", "Два иллюзиониста становятся соперниками в борьбе за главный секрет.", R.drawable.poster_prestige),
        Film(28, "Одержимость", "2014", "Драма", "Молодой барабанщик стремится добиться совершенства под руководством строгого преподавателя.", R.drawable.poster_whiplash),
        Film(29, "Ла-Ла Ленд", "2016", "Мюзикл", "Музыкант и актриса пытаются построить карьеру и сохранить отношения.", R.drawable.poster_lalaland),
        Film(30, "1+1", "2011", "Комедия", "Необычная дружба меняет жизнь богатого аристократа и его помощника.", R.drawable.poster_intouchables),
        Film(31, "Отель Гранд Будапешт", "2014", "Комедия", "Приключения консьержа и его молодого помощника в необычном отеле.", R.drawable.poster_grand_budapest),
        Film(32, "День сурка", "1993", "Комедия", "Телеведущий снова и снова переживает один и тот же день.", R.drawable.poster_groundhog_day),
        Film(33, "Один дома", "1990", "Комедия", "Мальчик остаётся один дома и защищает его от грабителей.", R.drawable.poster_home_alone),
        Film(34, "Шрек", "2001", "Анимация", "Огр отправляется спасать принцессу и находит неожиданных друзей.", R.drawable.poster_shrek),
        Film(35, "Король Лев", "1994", "Анимация", "Молодой лев проходит путь к принятию своего предназначения.", R.drawable.poster_lion_king),
        Film(36, "ВАЛЛ·И", "2008", "Анимация", "Одинокий робот на заброшенной Земле встречает необычную гостью.", R.drawable.poster_wall_e),
        Film(37, "Тайна Коко", "2017", "Анимация", "Мальчик попадает в мир предков и раскрывает семейную тайну.", R.drawable.poster_coco),
        Film(38, "Унесённые призраками", "2001", "Анимация", "Девочка оказывается в загадочном мире духов и ищет путь домой.", R.drawable.poster_spirited_away),
        Film(39, "Твоё имя", "2016", "Аниме", "Двое подростков загадочным образом начинают меняться телами.", R.drawable.poster_your_name),
        Film(40, "Атака титанов: Хроника", "2020", "Аниме", "Люди пытаются выжить за стенами, защищающими их от титанов.", R.drawable.poster_attack_titan),
        Film(41, "Бойцовский клуб", "1999", "Драма", "Случайное знакомство приводит к созданию подпольного клуба.", R.drawable.poster_fight_club),
        Film(42, "Однажды в Голливуде", "2019", "Драма", "Актёр и его каскадёр пытаются найти своё место в меняющемся Голливуде.", R.drawable.poster_once_hollywood),
        Film(43, "Джокер", "2019", "Драма", "История человека, постепенно теряющего связь с окружающим миром.", R.drawable.poster_joker),
        Film(44, "Социальная сеть", "2010", "Драма", "История создания социальной сети и конфликтов вокруг её успеха.", R.drawable.poster_social_network),
        Film(45, "Марсианин", "2015", "Фантастика", "Астронавт пытается выжить на Марсе в ожидании спасения.", R.drawable.poster_martian),
        Film(46, "Прибытие", "2016", "Фантастика", "Лингвист пытается установить контакт с прибывшими на Землю инопланетянами.", R.drawable.poster_arrival),
        Film(47, "Бегущий по лезвию 2049", "2017", "Фантастика", "Офицер полиции раскрывает тайну, способную изменить устройство общества.", R.drawable.poster_blade_runner2049),
        Film(48, "Грань будущего", "2014", "Фантастика", "Военный снова и снова переживает один день масштабного сражения.", R.drawable.poster_edge_tomorrow),
        Film(49, "Безумный Макс: Дорога ярости", "2015", "Боевик", "Герои пытаются вырваться из жестокого мира пустошей.", R.drawable.poster_mad_max),
        Film(50, "Джон Уик", "2014", "Боевик", "Бывший наёмник возвращается в опасный мир после личной трагедии.", R.drawable.poster_john_wick),
        Film(51, "Тёмный рыцарь", "2008", "Боевик", "Бэтмен сталкивается с противником, стремящимся погрузить город в хаос.", R.drawable.poster_dark_knight),
        Film(52, "Железный человек", "2008", "Фантастика", "Инженер создаёт высокотехнологичный костюм и становится героем.", R.drawable.poster_iron_man),
        Film(53, "Стражи Галактики", "2014", "Фантастика", "Необычная команда космических авантюристов спасает галактику.", R.drawable.poster_guardians),
        Film(54, "Доктор Стрэндж", "2016", "Фэнтези", "Хирург открывает для себя мир магии и параллельных измерений.", R.drawable.poster_doctor_strange),
        Film(55, "Чудо-женщина", "2017", "Фэнтези", "Воительница покидает родной остров и отправляется в мир людей.", R.drawable.poster_wonder_woman),
        Film(56, "В поисках Немо", "2003", "Анимация", "Рыба-клоун отправляется через океан на поиски сына.", R.drawable.poster_finding_nemo),
        Film(57, "Головоломка", "2015", "Анимация", "Эмоции девочки учатся работать вместе после больших перемен.", R.drawable.poster_inside_out),
        Film(58, "Как приручить дракона", "2010", "Анимация", "Юный викинг заводит дружбу с драконом.", R.drawable.poster_how_to_train_dragon),
        Film(59, "Рататуй", "2007", "Анимация", "Крыса мечтает стать поваром в парижском ресторане.", R.drawable.poster_ratatouille),
        Film(60, "Зверополис", "2016", "Анимация", "Крольчиха-полицейский и хитрый лис раскрывают городскую загадку.", R.drawable.poster_zootopia),
        Film(61, "Амели", "2001", "Мелодрама", "Девушка решает незаметно делать окружающих людей счастливее.", R.drawable.poster_amelie),
        Film(62, "Вечное сияние чистого разума", "2004", "Мелодрама", "Пара пытается разобраться в чувствах и воспоминаниях друг о друге.", R.drawable.poster_eternal_sunshine),
        Film(63, "Гордость и предубеждение", "2005", "Мелодрама", "История отношений Элизабет и мистера Дарси.", R.drawable.poster_pride_prejudice),
        Film(64, "Дневник памяти", "2004", "Мелодрама", "История любви, прошедшей через годы и испытания.", R.drawable.poster_notebook),
        Film(65, "В погоне за счастьем", "2006", "Драма", "Отец пытается обеспечить будущее себе и маленькому сыну.", R.drawable.poster_pursuit_happyness),
        Film(66, "Зелёная книга", "2018", "Драма", "Музыкант и его водитель отправляются в поездку по югу США.", R.drawable.poster_green_book),
        Film(67, "Одержимые", "2010", "Ужасы", "Семья сталкивается с необъяснимыми событиями в новом доме.", R.drawable.poster_afflicted),
        Film(68, "Тихое место", "2018", "Ужасы", "Семья вынуждена жить в тишине, скрываясь от опасных существ.", R.drawable.poster_quiet_place),
        Film(69, "Пленницы", "2013", "Триллер", "Отец и детектив по-разному ищут пропавших детей.", R.drawable.poster_prisoners),
        Film(70, "Исчезнувшая", "2014", "Детектив", "Исчезновение женщины превращает семейную историю в сложное расследование.", R.drawable.poster_gone_girl),
        Film(71, "Операция «Ы»", "1965", "Комедия", "Три комедийные истории о приключениях простых людей.", R.drawable.poster_operation_y),
        Film(72, "Иван Васильевич меняет профессию", "1973", "Комедия", "Изобретение машины времени приводит к путанице эпох.", R.drawable.poster_ivan_vasilievich),
        Film(73, "Москва слезам не верит", "1979", "Драма", "История трёх подруг, их выбора и жизни в большом городе.", R.drawable.poster_moscow_tears),
        Film(74, "Брат", "1997", "Криминал", "Молодой человек приезжает в Петербург и оказывается в опасном мире.", R.drawable.poster_brother),
        Film(75, "Левиафан", "2014", "Драма", "Жизнь обычной семьи сталкивается с давлением системы и обстоятельств.", R.drawable.poster_leviathan),
        Film(76, "Движение вверх", "2017", "Спорт", "Баскетбольная команда готовится к важнейшему матчу.", R.drawable.poster_moving_up),
        Film(77, "Легенда № 17", "2013", "Спорт", "История хоккеиста Валерия Харламова и его пути к успеху.", R.drawable.poster_legend17),
        Film(78, "Клаус", "2019", "Анимация", "Необычная дружба меняет жизнь жителей далёкого северного города.", R.drawable.poster_klaus),
        Film(79, "Душа", "2020", "Анимация", "Музыкант отправляется в необычное путешествие, чтобы понять смысл жизни.", R.drawable.poster_soul),
        Film(80, "Человек-паук: Нет пути домой", "2021", "Фантастика", "Питер Паркер сталкивается с последствиями раскрытия своей личности.", R.drawable.poster_spiderman_no_way_home)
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

    private fun returnFromDetail() {
        val destination = previousPage
        selectedFilm = null
        page = destination
        render()
    }

    @Deprecated("Deprecated in Android API; retained for compatibility with the current Activity-based project")
    override fun onBackPressed() {
        if (page == "detail") returnFromDetail() else super.onBackPressed()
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
        input.setText(searchQuery)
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
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { searchQuery = s?.toString().orEmpty(); update(searchQuery) }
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
            setLineSpacing(dp(3).toFloat(), 1f); setPadding(0, dp(4), 0, dp(12))
        })
        val rating = prefs.getFloat("rating_${film.id}", 0f)
        val review = prefs.getString("review_${film.id}", "").orEmpty()
        col.addView(TextView(this).apply {
            text = if (rating > 0f) "Твоя оценка: ${rating.coerceIn(0f, 5f).toInt()}/5 ★" else "Ты ещё не оценивал(а) этот фильм"
            textSize = 14f; typeface = Typeface.DEFAULT_BOLD; setTextColor(accent)
            setPadding(0, dp(4), 0, dp(5))
        })
        if (review.isNotBlank()) col.addView(TextView(this).apply {
            text = "Твой отзыв: $review"; textSize = 13f; setTextColor(secondary)
            setPadding(0, 0, 0, dp(10))
        })
        actionButton(col, if (rating > 0f || review.isNotBlank()) "Изменить оценку и отзыв" else "Поставить оценку и написать отзыв") {
            showRatingDialog(film)
        }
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
        actionButton(col, "←  Назад") { returnFromDetail() }
    }

    private fun openFilm(film: Film) {
        previousPage = page
        selectedFilm = film
        page = "detail"
        render()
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

    // Девять основных постеров хранятся в ресурсах. Для остальных фильмов
    // обложка создаётся программно из названия, года и жанра — отдельные файлы не нужны.
    private fun loadPoster(imageView: ImageView, film: Film) {
        if (film.posterRes != 0) imageView.setImageResource(film.posterRes)
        else imageView.setImageBitmap(createGeneratedPoster(film))
        imageView.contentDescription = "Постер фильма ${film.title}"
    }

    private fun createGeneratedPoster(film: Film): Bitmap {
        val width = 300
        val height = 450
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(0.5f, 0.5f)
        val palette = intArrayOf(
            Color.rgb(45, 32, 75), Color.rgb(25, 55, 75), Color.rgb(76, 38, 58),
            Color.rgb(34, 65, 65), Color.rgb(68, 48, 34), Color.rgb(48, 42, 82)
        )
        val color = palette[(film.id * 7) % palette.size]
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), color, Color.rgb(16, 13, 24), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
        paint.color = Color.argb(35, 255, 255, 255)
        canvas.drawCircle(480f, 170f, 190f, paint)
        paint.color = accent
        paint.textSize = 27f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        canvas.drawText("КИНОМАН  •  КАТАЛОГ", 42f, 72f, paint)
        paint.color = Color.WHITE
        paint.textSize = 48f
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        val words = film.title.split(" ")
        val lines = mutableListOf<String>()
        var line = ""
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > 510f && line.isNotEmpty()) {
                lines.add(line); line = word
            } else line = candidate
        }
        if (line.isNotEmpty()) lines.add(line)
        var y = 565f - (lines.size - 1) * 55f
        lines.forEach { canvas.drawText(it, 42f, y, paint); y += 58f }
        paint.color = 0xFFD8C9F2.toInt()
        paint.textSize = 30f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("${film.year}  •  ${film.genre}", 42f, 810f, paint)
        return bitmap
    }

    private fun showRatingDialog(film: Film) {
        val dialog = Dialog(this)
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(20), dp(22), dp(18))
            background = rounded(intArrayOf(surface, surface), 20)
        }
        panel.addView(TextView(this).apply {
            text = "Оценка фильма"; textSize = 21f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(primary); setPadding(0, 0, 0, dp(6))
        })
        panel.addView(TextView(this).apply {
            text = film.title; textSize = 14f; setTextColor(secondary)
        })
        val current = prefs.getFloat("rating_${film.id}", 0f)
        val ratingBar = RatingBar(this, null, android.R.attr.ratingBarStyle).apply {
            numStars = 5
            stepSize = 1f
            rating = if (current > 0f) current.coerceIn(1f, 5f) else 3f
        }
        panel.addView(ratingBar, LinearLayout.LayoutParams(-2, -2).apply {
            gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(12); bottomMargin = dp(12)
        })
        val reviewInput = EditText(this).apply {
            hint = "Твой отзыв (необязательно)"
            setHintTextColor(secondary); setTextColor(primary)
            textSize = 14f; minLines = 3; maxLines = 5; gravity = Gravity.TOP
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(intArrayOf(bg, bg), 12)
            setText(prefs.getString("review_${film.id}", "").orEmpty())
        }
        panel.addView(reviewInput, LinearLayout.LayoutParams(-1, -2))
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.END
        }
        val cancel = TextView(this).apply {
            text = "Отмена"; textSize = 14f; setTextColor(secondary); gravity = Gravity.CENTER
            setPadding(dp(14), dp(14), dp(14), dp(10)); setOnClickListener { dialog.dismiss() }
        }
        val save = TextView(this).apply {
            text = "Сохранить"; textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            setTextColor(bg); gravity = Gravity.CENTER
            background = rounded(intArrayOf(accent, 0xFF9B7AD8.toInt()), 12)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener {
                prefs.edit()
                    .putFloat("rating_${film.id}", ratingBar.rating)
                    .putString("review_${film.id}", reviewInput.text.toString().trim())
                    .apply()
                dialog.dismiss()
                render()
            }
        }
        buttons.addView(cancel)
        buttons.addView(save)
        panel.addView(buttons, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        dialog.setContentView(panel)
        dialog.show()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout((resources.displayMetrics.widthPixels * 0.9f).toInt(), -2)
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

    // Панель поддержки прокручивается и ограничивается высотой экрана,
    // поэтому её содержимое остаётся доступным и в горизонтальной ориентации.
    private fun showSupportSheet() {
        val dialog = Dialog(this)
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(12), dp(22), dp(24))
            background = GradientDrawable().apply {
                setColor(surface)
                cornerRadii = floatArrayOf(dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat(), dp(24).toFloat(), 0f, 0f, 0f, 0f)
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

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(Color.TRANSPARENT)
            addView(panel, LinearLayout.LayoutParams(-1, -2))
        }
        dialog.setContentView(scroll)
        dialog.setCanceledOnTouchOutside(true)
        dialog.show()
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setDimAmount(0.55f)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            val maxHeight = (resources.displayMetrics.heightPixels * 0.9f).toInt()
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, maxHeight)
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
