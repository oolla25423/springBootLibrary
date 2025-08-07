package com.example.library.controller;

import com.example.library.model.Book;
import com.example.library.model.Comment;
import com.example.library.service.AuthorService;
import com.example.library.service.BookService;
import com.example.library.service.CommentService;
import com.example.library.service.GenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    @Autowired
    private BookService bookService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private GenreService genreService;

    @Autowired
    private CommentService commentService;

    @GetMapping
    public String listBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        model.addAttribute("authors", authorService.getAllAuthors());
        model.addAttribute("genres", genreService.getAllGenres());
        return "catalog/list";
    }

    @GetMapping("/details/{id}")
    public String showBookDetails(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        List<Comment> comments = commentService.findByBookId(id);

        model.addAttribute("book", book);
        model.addAttribute("comments", comments);

        return "catalog/details";

    }
}
