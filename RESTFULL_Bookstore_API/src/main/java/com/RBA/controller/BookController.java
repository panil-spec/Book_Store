package com.RBA.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;                // ✅ correct Pageable
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.RBA.entity.Author;
import com.RBA.entity.Book;
import com.RBA.repository.AuthorRepository;
import com.RBA.repository.BookRepository;

import io.swagger.annotations.ApiOperation;                 // ✅ for Swagger


import io.swagger.annotations.ApiOperation;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @ApiOperation("Fetch all books with optional title filter, pagination, and sorting")
    @GetMapping(produces = "application/json")
    public Page<Book> getAllBooks(
            @RequestParam(required = false) String title,
            @PageableDefault(sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {

        if (title != null && !title.isEmpty()) {
            List<Book> filtered = bookRepository.findByTitleContaining(title);
            return new PageImpl<Book>(filtered, pageable, (long) filtered.size());
        }

        return bookRepository.findAll(pageable);
    }

    @ApiOperation("Create a new book linked to an existing author")
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<Book> createBook(@RequestBody Book book) {

        if (book.getAuthor() == null || book.getAuthor().getId() == null) {
            return ResponseEntity.badRequest().build();
        }

        Author author = authorRepository.findById(book.getAuthor().getId())
                .orElseThrow(() -> new RuntimeException("Author not found with id: " + book.getAuthor().getId()));

        // Set author to the book
        book.setAuthor(author);

        Book savedBook = bookRepository.save(book);
        return ResponseEntity.ok(savedBook);
    }

    @ApiOperation("Fetch a book by ID")
    @GetMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
        return bookRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @ApiOperation("Update a book by ID")
    @PutMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book bookDetails) {
        return bookRepository.findById(id).map(book -> {
            book.setTitle(bookDetails.getTitle());
            book.setGenre(bookDetails.getGenre());
            book.setPrice(bookDetails.getPrice());

            if (bookDetails.getAuthor() != null && bookDetails.getAuthor().getId() != null) {
                Author author = authorRepository.findById(bookDetails.getAuthor().getId())
                        .orElseThrow(() -> new RuntimeException("Author not found with id: " + bookDetails.getAuthor().getId()));
                book.setAuthor(author);
            }

            return ResponseEntity.ok(bookRepository.save(book));
        }).orElse(ResponseEntity.notFound().build());
    }

    @ApiOperation("Delete a book by ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}