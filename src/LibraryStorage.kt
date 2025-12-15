import java.io.File

class LibraryStorage {

    fun loadBooks(): MutableList<Book> {
        val file = File("library.txt")
        if (!file.exists()) return mutableListOf()
        return file.readLines().mapNotNull { line ->
            try {
                val parts = line.split('|')
                if (parts.size != 8) return@mapNotNull null
                val id = parts[0].toInt()
                val title = parts[1]
                val author = parts[2]
                val year = parts[3].toInt()
                val genre = parts[4]
                val isRead = parts[5].toBoolean()
                val rating = if (parts[6].isNotEmpty()) parts[6].toInt() else null
                val location = parts[7]
                Book(id, title, author, year, genre, isRead, rating, location)
            } catch (e: Exception) {
                null
            }
        }.toMutableList()
    }

    fun saveBooks(books: List<Book>) {
        val lines = books.map { b ->
            "${b.id}|${b.title}|${b.author}|${b.year}|${b.genre}|${b.isRead}|${b.rating ?: ""}|${b.location}"
        }
        File("library.txt").writeText(lines.joinToString("\n"))
    }
}