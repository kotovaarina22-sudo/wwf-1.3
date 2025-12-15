fun main() {
    val storage = LibraryStorage()
    val service = LibraryService()
    val ui = ConsoleUI(service)

    val books = storage.loadBooks()

    while (true) {
        ui.showMainMenu()
        when (val choice = readLine()?.trim()) {
            "1" -> ui.showAllBooks(books)
            "2" -> {
                val book = ui.addBookInteractive(books)
                if (book != null) {
                    books += book
                    println("Книга добавлена.")
                }
            }
            "3" -> ui.searchBookInteractive(books)
            "4" -> ui.markAsReadInteractive(books)
            "5" -> ui.showStatistics(books)
            "6" -> ui.showRecommendations(books)
            "0" -> {
                storage.saveBooks(books)
                println("Данные сохранены. До свидания!")
                break
            }
            else -> println("Неизвестная команда.")
        }
    }
}