package ru.toporkov.NauJava;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import ru.toporkov.NauJava.entity.Category;
import ru.toporkov.NauJava.entity.Note;
import ru.toporkov.NauJava.entity.User;
import ru.toporkov.NauJava.repository.CategoryRepository;
import ru.toporkov.NauJava.repository.NoteRepository;
import ru.toporkov.NauJava.repository.UserRepository;
import ru.toporkov.NauJava.service.CategoryService;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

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

    @SpyBean
    private CategoryRepository categoryRepositorySpy;

    private final Set<Long> createdNoteIds = new LinkedHashSet<>();
    private final Set<Long> createdCategoryIds = new LinkedHashSet<>();
    private final Set<Long> createdUserIds = new LinkedHashSet<>();

    @AfterEach
    void cleanupDatabase() {
        RuntimeException cleanupError = null;

        for (Long noteId : createdNoteIds) {
            try {
                if (noteRepository.existsById(noteId)) {
                    noteRepository.deleteById(noteId);
                }
            } catch (RuntimeException ex) {
                if (cleanupError == null) {
                    cleanupError = ex;
                } else {
                    cleanupError.addSuppressed(ex);
                }
            }
        }

        for (Long categoryId : createdCategoryIds) {
            try {
                if (categoryRepository.existsById(categoryId)) {
                    categoryRepository.deleteById(categoryId);
                }
            } catch (RuntimeException ex) {
                if (cleanupError == null) {
                    cleanupError = ex;
                } else {
                    cleanupError.addSuppressed(ex);
                }
            }
        }

        for (Long userId : createdUserIds) {
            try {
                if (userRepository.existsById(userId)) {
                    userRepository.deleteById(userId);
                }
            } catch (RuntimeException ex) {
                if (cleanupError == null) {
                    cleanupError = ex;
                } else {
                    cleanupError.addSuppressed(ex);
                }
            }
        }

        createdNoteIds.clear();
        createdCategoryIds.clear();
        createdUserIds.clear();

        if (cleanupError != null) {
            throw cleanupError;
        }
    }

    private User saveTrackedUser(User user) {
        User saved = userRepository.save(user);
        if (saved.getId() != null) {
            createdUserIds.add(saved.getId());
        }
        return saved;
    }

    private Category saveTrackedCategory(Category category) {
        Category saved = categoryRepository.save(category);
        if (saved.getId() != null) {
            createdCategoryIds.add(saved.getId());
        }
        return saved;
    }

    private Note saveTrackedNote(Note note) {
        Note saved = noteRepository.save(note);
        if (saved.getId() != null) {
            createdNoteIds.add(saved.getId());
        }
        return saved;
    }

    @Test
    void testCustomQueries() {
        User user = new User();
        user.setUsername("TestUser");
        user.setPassword("secret");
        user.setRole("ROLE_USER");
        user.setEmail("test@test.com");
        user.setRegistrationDate(LocalDateTime.now());
        user = saveTrackedUser(user);

        Category cat = new Category();
        cat.setName("Work");
        cat.setDescription("Задачи по работе");
        cat.setPriority(1);
        cat = saveTrackedCategory(cat);

        Note note = new Note();
        note.setTitle("Встреча");
        note.setContent("Попроектировать API");
        note.setStatus("OPEN");
        note.setUser(user);
        note.setCategory(cat);
        saveTrackedNote(note);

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
        user.setPassword("secret");
        user.setRole("ROLE_USER");
        user.setEmail("tx@test.com");
        user.setRegistrationDate(LocalDateTime.now());
        user = saveTrackedUser(user);

        Category cat = new Category();
        cat.setName("Удали меня");
        cat.setDescription("Будет удалена");
        cat.setPriority(2);
        cat = saveTrackedCategory(cat);

        Note note = new Note();
        note.setTitle("Веремнная заметка");
        note.setContent("Временная заметка");
        note.setStatus("OPEN");
        note.setUser(user);
        note.setCategory(cat);
        saveTrackedNote(note);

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
        user.setPassword("secret");
        user.setRole("ROLE_USER");
        user.setEmail("rb@test.com");
        user.setRegistrationDate(LocalDateTime.now());
        user = saveTrackedUser(user);

        String transactionName = "Тест отката транзакции";

        Category cat = new Category();
        cat.setName(transactionName);
        cat.setDescription("Должна откатиться");
        cat.setPriority(3);
        cat = saveTrackedCategory(cat);

        Note note = new Note();
        note.setTitle("Транзакция");
        note.setContent("Что-то о транзакции");
        note.setStatus("OPEN");
        note.setUser(user);
        note.setCategory(cat);
        saveTrackedNote(note);

        Mockito.doThrow(new RuntimeException("forced rollback for test"))
                .when(categoryRepositorySpy)
                .delete(Mockito.argThat(category -> transactionName.equals(category.getName())));

        Assertions.assertThrows(RuntimeException.class, () -> {
            categoryService.deleteCategoryAndNotes(transactionName);
        });

        List<Note> remainingNotes = noteRepository.findByCategoryName(transactionName);
        Assertions.assertFalse(remainingNotes.isEmpty());

        boolean catExists = false;
        for (Category c : categoryRepository.findAll()) {
            if (transactionName.equals(c.getName())) {
                catExists = true;
            }
        }
        Assertions.assertTrue(catExists);
    }
}