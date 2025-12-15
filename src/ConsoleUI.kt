class ConsoleUI(private val service: LibraryService) {

    fun showMainMenu() {
        println()
        println("=== ДОМАШНЯЯ БИБЛИОТЕКА ===")
        println("1. Все книги")
        println("2. Добавить книгу")
        println("3. Найти книгу")
        println("4. Отметить как прочитанную")
        println("5. Статистика")
        println("6. Рекомендации")
        println("0. Выход")
        print("Выберите действие: ")
    }

    fun showAllBooks(books: List<Book>) {
        if (books.isEmpty()) {
            println("Нет книг.")
            return
        }
        for (book in books) {
            val status = if (book.isRead) "[✓]" else "[ ]"
            val ratingStr = if (book.rating != null) "★${book.rating}" else "–"
            println("$status ${book.id}. ${book.title} — ${book.author} (${book.year}) | ${book.genre} | $ratingStr | ${book.location}")
        }
    }

    fun addBookInteractive(books: List<Book>): Book? {
        print("Название: ")
        val title = readLine()?.trim() ?: ""
        if (title.isEmpty()) {
            println("Название обязательно.")
            return null
        }

        print("Автор: ")
        val author = readLine()?.trim() ?: ""
        if (author.isEmpty()) {
            println("Автор обязателен.")
            return null
        }

        var year: Int
        do {
            print("Год издания: ")
            val input = readLine()?.trim()
            year = input?.toIntOrNull() ?: -1
            if (!service.isValidYear(year)) println("Год должен быть от 0 до 2100.")
        } while (!service.isValidYear(year))

        print("Жанр: ")
        val genre = readLine()?.trim() ?: "Не указан"

        print("Местоположение (полка, шкаф): ")
        val location = readLine()?.trim() ?: ""

        val id = (books.maxOfOrNull { it.id } ?: 0) + 1
        return Book(id, title, author, year, genre, false, null, location)
    }

    fun searchBookInteractive(books: List<Book>) {
        println("Поиск по:")
        println("1. Названию")
        println("2. Автору")
        println("3. Жанру")
        println("4. Году")
        print("Ваш выбор: ")
        val results = when (readLine()?.trim()) {
            "1" -> {
                print("Часть названия: ")
                service.searchByTitle(books, readLine()?.trim() ?: "")
            }
            "2" -> {
                print("Часть автора: ")
                service.searchByAuthor(books, readLine()?.trim() ?: "")
            }
            "3" -> {
                print("Жанр: ")
                service.searchByGenre(books, readLine()?.trim() ?: "")
            }
            "4" -> {
                print("Год: ")
                val y = readLine()?.trim()?.toIntOrNull()
                if (y == null) emptyList() else service.searchByYear(books, y)
            }
            else -> {
                println("Отмена.")
                return
            }
        }
        if (results.isEmpty()) {
            println("Ничего не найдено.")
        } else {
            for (book in results) {
                val status = if (book.isRead) "[✓]" else "[ ]"
                val ratingStr = if (book.rating != null) "★${book.rating}" else "–"
                println("$status ${book.id}. ${book.title} — ${book.author} (${book.year}) | ${book.genre} | $ratingStr | ${book.location}")
            }
        }
    }

    fun markAsReadInteractive(books: MutableList<Book>) {
        print("ID книги: ")
        val id = readLine()?.trim()?.toIntOrNull()
        if (id == null) {
            println("Некорректный ID.")
            return
        }

        val book = books.find { it.id == id }
        if (book == null) {
            println("Книга не найдена.")
            return
        }

        if (book.isRead) {
            println("Книга уже прочитана.")
            return
        }

        print("Поставить оценку (1–5, Enter — без оценки): ")
        var rating: Int? = null
        val input = readLine()?.trim()
        if (input?.isNotEmpty() == true) {
            rating = input.toIntOrNull()
            if (rating !in 1..5) {
                println("Оценка должна быть от 1 до 5. Оценка не сохранена.")
                rating = null
            }
        }

        val updated = service.markAsRead(book, rating)
        books.remove(book)
        books += updated
        println("Книга отмечена как прочитанная.")
    }

    fun showStatistics(books: List<Book>) {
        val stat = service.getStatistics(books)
        println()
        println("Статистика:")
        println("Всего книг: ${stat.totalBooks}")
        println("Прочитано: ${stat.readBooks}")
        println("Любимый жанр: ${stat.favoriteGenre}")

        val genreCounts = books.groupingBy { it.genre }.eachCount()
        if (genreCounts.isNotEmpty()) {
            println()
            println("По жанрам:")
            val sorted = genreCounts.entries.sortedByDescending { it.value }
            for (entry in sorted) {
                val genre = entry.key
                val total = entry.value
                val readInGenre = books.count { it.genre == genre && it.isRead }
                println("  $genre: $total (прочитано: $readInGenre)")
            }
        }
    }

    fun showRecommendations(books: List<Book>) {
        val recs = service.getRecommendations(books)
        if (recs.isEmpty()) {
            println("Рекомендации недоступны.")
            return
        }
        val genreCounts = books.groupingBy { it.genre }.eachCount()
        val topGenre = genreCounts.maxByOrNull { it.value }?.key ?: "—"
        println("Рекомендуем прочитать (жанр: $topGenre):")
        for (book in recs) {
            println("  ${book.title} — ${book.author} (${book.year}) | ${book.location}")
        }
    }
}