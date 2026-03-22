package ru.toporkov.NauJava;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import ru.toporkov.NauJava.entity.Category;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.entity.User;
import ru.toporkov.NauJava.repository.CategoryRepository;
import ru.toporkov.NauJava.repository.NoteRepository;
import ru.toporkov.NauJava.repository.UserRepository;
import ru.toporkov.NauJava.service.CategoryService;
import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest
class TransactionAndQueryTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void testCustomQueries() {
        User user = new User();
        user.setUsername("TestUser");
        user.setEmail("test@test.com");
        user.setRegistrationDate(LocalDateTime.now());
        userRepository.save(user);

        Category cat = new Category();
        cat.setName("Work");
        cat.setDescription("Задачи по работе");
        cat.setPriority(1);
        categoryRepository.save(cat);

        Note note = new Note();
        note.setTitle("Встреча");
        note.setContent("Попроектировать API");
        note.setStatus("OPEN");
        note.setUser(user);
        note.setCategory(cat);
        noteRepository.save(note);

        List<Note> byLookup = noteRepository.findByTitleAndContentContaining("Встреча", "API");
        Assertions.assertFalse(byLookup.isEmpty());

        List<Note> byJpql = noteRepository.findByCategoryName("Work");
        Assertions.assertFalse(byJpql.isEmpty());

        List<Note> byCriteria1 = noteRepository.findByTitleAndContentCriteria("Встреча", "API");
        Assertions.assertFalse(byCriteria1.isEmpty());

        List<Note> byCriteria2 = noteRepository.findByCategoryNameCriteria("Work");
        Assertions.assertFalse(byCriteria2.isEmpty());
    }

    @Test
    void testTransactionCommit() {
        User user = new User();
        user.setUsername("TxUser");
        user.setEmail("tx@test.com");
        user.setRegistrationDate(LocalDateTime.now());
        userRepository.save(user);

        Category cat = new Category();
        cat.setName("Удали меня");
        cat.setDescription("Будет удалена");
        cat.setPriority(2);
        categoryRepository.save(cat);

        Note note = new Note();
        note.setTitle("Веремнная заметка");
        note.setContent("Временная заметка");
        note.setStatus("OPEN");
        note.setUser(user);
        note.setCategory(cat);
        noteRepository.save(note);

        categoryService.deleteCategoryAndNotes("Удали меня");

        List<Note> remainingNotes = noteRepository.findByCategoryName("Удали меня");
        Assertions.assertTrue(remainingNotes.isEmpty());

        boolean catExists = false;
        for (Category c : categoryRepository.findAll()) {
            if ("Удали меня".equals(c.getName())) {
                catExists = true;
            }
        }
        Assertions.assertFalse(catExists);
    }

    @Test
    void testTransactionRollback() {
        User user = new User();
        user.setUsername("RollbackUser");
        user.setEmail("rb@test.com");
        user.setRegistrationDate(LocalDateTime.now());
        userRepository.save(user);

        Category cat = new Category();
        cat.setName("Тест отката транзакции");
        cat.setDescription("Должна откатиться");
        cat.setPriority(3);
        categoryRepository.save(cat);

        Note note = new Note();
        note.setTitle("Транзакция");
        note.setContent("Что-то о транзакции");
        note.setStatus("OPEN");
        note.setUser(user);
        note.setCategory(cat);
        noteRepository.save(note);

        Assertions.assertThrows(RuntimeException.class, () -> {
            categoryService.deleteCategoryAndNotes("Тест отката транзакции");
        });

        List<Note> remainingNotes = noteRepository.findByCategoryName("Тест отката транзакции");
        Assertions.assertFalse(remainingNotes.isEmpty());

        boolean catExists = false;
        for (Category c : categoryRepository.findAll()) {
            if ("Тест отката транзакции".equals(c.getName())) {
                catExists = true;
            }
        }
        Assertions.assertTrue(catExists);
    }
}