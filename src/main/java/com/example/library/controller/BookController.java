package com.example.library.controller;

import com.example.library.model.Book;
import com.example.library.service.AuthorService;
import com.example.library.service.BookService;
import com.example.library.service.GenreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;
    private final AuthorService authorService;
    private final GenreService genreService;

    public BookController(BookService bookService, AuthorService authorService, GenreService genreService) {
        this.bookService = bookService;
        this.authorService = authorService;
        this.genreService = genreService;
    }

    // Список всех книг
    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "books/list";
    }

    // Форма для создания новой книги
    @GetMapping("/new")
    public String showBookForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("authors", authorService.getAllAuthors());
        model.addAttribute("genres", genreService.getAllGenres());
        return "books/form";
    }

    // Сохранение новой книги
    @PostMapping
    public String saveBook(@ModelAttribute Book book, 
                          @RequestParam("pdfFile") MultipartFile pdfFile,
                          @RequestParam("coverFile") MultipartFile coverFile) throws IOException {
        bookService.saveBook(book, pdfFile, coverFile);
        return "redirect:/books";
    }

    // Форма для редактирования книги
    @GetMapping("/edit/{id}")
    public String showEditBookForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        model.addAttribute("authors", authorService.getAllAuthors());
        model.addAttribute("genres", genreService.getAllGenres());
        return "books/form";
    }

    // Обновление книги
    @PostMapping("/update/{id}")
    public String updateBook(@PathVariable Long id, @ModelAttribute Book book, 
                            @RequestParam("pdfFile") MultipartFile pdfFile,
                            @RequestParam("coverFile") MultipartFile coverFile) throws IOException {
        bookService.updateBook(id, book, pdfFile, coverFile);
        return "redirect:/books";
    }

    // Удаление книги
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) throws IOException {
        bookService.deleteBook(id);
        return "redirect:/books";
    }
}
