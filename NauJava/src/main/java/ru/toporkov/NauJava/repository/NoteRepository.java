package ru.toporkov.NauJava.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import ru.toporkov.NauJava.entity.Note;
import java.util.List;

public interface NoteRepository extends CrudRepository<Note, Long>, NoteRepositoryCustom {

    List<Note> findByTitleAndContentContaining(String title, String contentPart);

    @Query("SELECT n FROM Note n WHERE n.category.name = :categoryName")
    List<Note> findByCategoryName(@Param("categoryName") String categoryName);
}