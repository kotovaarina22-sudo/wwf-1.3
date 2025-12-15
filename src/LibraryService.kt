class LibraryService {

    fun searchByTitle(books: List<Book>, query: String): List<Book> =
        books.filter { it.title.contains(query, ignoreCase = true) }

    fun searchByAuthor(books: List<Book>, query: String): List<Book> =
        books.filter { it.author.contains(query, ignoreCase = true) }

    fun searchByGenre(books: List<Book>, genre: String): List<Book> =
        books.filter { it.genre.equals(genre, ignoreCase = true) }

    fun searchByYear(books: List<Book>, year: Int): List<Book> =
        books.filter { it.year == year }

    fun getStatistics(books: List<Book>): ReadingStat {
        val total = books.size
        val read = books.count { it.isRead }
        val genreCounts = books.groupingBy { it.genre }.eachCount()
        val favoriteGenre = genreCounts.maxByOrNull { it.value }?.key ?: "—"
        return ReadingStat(total, read, favoriteGenre)
    }

    fun getRecommendations(books: List<Book>): List<Book> {
        if (books.isEmpty()) return emptyList()
        val genreCounts = books.groupingBy { it.genre }.eachCount()
        val topGenre = genreCounts.maxByOrNull { it.value }?.key ?: return emptyList()
        return books.filter { it.genre == topGenre && !it.isRead }.take(3)
    }

    fun markAsRead(book: Book, rating: Int?): Book {
        return book.copy(isRead = true, rating = if (rating in 1..5) rating else null)
    }

    fun isValidYear(year: Int): Boolean = year in 0..2100
}