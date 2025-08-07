package com.example.library.controller;

import com.example.library.model.Book;
import com.example.library.model.Comment;
import com.example.library.service.BookService;
import com.example.library.service.CommentService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;
    private final BookService bookService;
    private static final Logger logger = LoggerFactory.getLogger(CommentController.class);

    public CommentController(CommentService commentService, BookService bookService) {
        this.commentService = commentService;
        this.bookService = bookService;
    }

    @GetMapping("/book/{bookId}")
    public String getCommentsByBookId(@PathVariable Long bookId, Model model) {
        List<Comment> comments = commentService.findByBookId(bookId);
        model.addAttribute("comments", comments);
        return "catalog/details :: #comments-section"; // Частичное обновление
    }

    @PostMapping
    public String addComment(@RequestParam("commentAuthor") String author, 
                             @RequestParam String text, 
                             @RequestParam Long bookId) {
        logger.info("Received comment request - Author: {}, Text: {}, BookId: {}", author, text, bookId);
        
        Book book = bookService.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        Comment comment = new Comment();
        comment.setAuthor(author);
        comment.setText(text);
        comment.setBook(book);

        commentService.save(comment);
        logger.info("Comment saved successfully with ID: {}", comment.getId());

        return "redirect:/catalog/details/" + bookId;
    }

    @GetMapping("/delete/{commentId}")
    public String deleteComment(@PathVariable Long commentId, @RequestParam Long bookId) {
        commentService.deleteById(commentId);
        return "redirect:/catalog/details/" + bookId;
    }
}
