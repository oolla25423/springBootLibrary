package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookService {
    private final BookRepository bookRepository;

    @Value("${app.upload.dir:${user.dir}/src/main/resources/static/uploads/}")
    private String uploadDir;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Получить все книги
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    // Найти книгу по ID
    public Optional<Book> findById(Long id) {
        return bookRepository.findById(id);
    }

    // Найти книгу по ID
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found with id: " + id));
    }

    // Сохранить книгу
    public Book saveBook(Book book, MultipartFile pdfFile, MultipartFile coverFile) throws IOException {
        if (pdfFile != null && !pdfFile.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + pdfFile.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);

            Files.createDirectories(filePath.getParent());

            Files.write(filePath, pdfFile.getBytes());

            book.setFilePath("/uploads/" + fileName);
        }
        
        if (coverFile != null && !coverFile.isEmpty()) {
            String coverFileName = UUID.randomUUID() + "_" + coverFile.getOriginalFilename();
            Path coverFilePath = Paths.get(uploadDir, coverFileName);

            Files.createDirectories(coverFilePath.getParent());

            Files.write(coverFilePath, coverFile.getBytes());

            book.setCoverImage("/images/covers/" + coverFileName);
        }
        
        return bookRepository.save(book);
    }

    // Обновить книгу
    public Book updateBook(Long id, Book updatedBook, MultipartFile pdfFile, MultipartFile coverFile) throws IOException {
        Book existingBook = getBookById(id);

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setGenre(updatedBook.getGenre());
        existingBook.setDescription(updatedBook.getDescription());
        existingBook.setPublishedYear(updatedBook.getPublishedYear());
        existingBook.setPageCount(updatedBook.getPageCount());

        if (pdfFile != null && !pdfFile.isEmpty()) {
            if (existingBook.getFilePath() != null) {
                Files.deleteIfExists(Paths.get(uploadDir, existingBook.getFilePath().substring("/uploads/".length())));
            }
            String fileName = UUID.randomUUID() + "_" + pdfFile.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, pdfFile.getBytes());
            existingBook.setFilePath("/uploads/" + fileName);
        }
        
        if (coverFile != null && !coverFile.isEmpty()) {
            if (existingBook.getCoverImage() != null) {
                String oldCoverPath = existingBook.getCoverImage().substring("/images/covers/".length());
                Files.deleteIfExists(Paths.get(uploadDir, oldCoverPath));
            }
            String coverFileName = UUID.randomUUID() + "_" + coverFile.getOriginalFilename();
            Path coverFilePath = Paths.get(uploadDir, coverFileName);
            Files.createDirectories(coverFilePath.getParent());
            Files.write(coverFilePath, coverFile.getBytes());
            existingBook.setCoverImage("/images/covers/" + coverFileName);
        }
        
        return bookRepository.save(existingBook);
    }

    // Удалить книгу
    public void deleteBook(Long id) throws IOException {
        Book book = getBookById(id);
        if (book.getFilePath() != null) {
            Files.deleteIfExists(Paths.get(uploadDir, book.getFilePath().substring("/uploads/".length())));
        }
        if (book.getCoverImage() != null) {
            String coverPath = book.getCoverImage().substring("/images/covers/".length());
            Files.deleteIfExists(Paths.get(uploadDir, coverPath));
        }
        bookRepository.deleteById(id);
    }
}