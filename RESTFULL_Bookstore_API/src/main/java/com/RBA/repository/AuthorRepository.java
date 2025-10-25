package com.RBA.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.RBA.entity.Author;
@Repository
public interface AuthorRepository extends JpaRepository<Author, Integer> {
}
