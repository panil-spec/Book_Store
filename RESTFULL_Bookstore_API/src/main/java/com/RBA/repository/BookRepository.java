package com.RBA.repository;

import java.util.List;

import org.springframework.data.domain.Sort.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Repository;

import com.RBA.entity.Book;
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
	 List<Book> findByTitleContaining(String title);
}
