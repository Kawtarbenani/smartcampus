package com.smartcampus.backend.Repository;
import com.smartcampus.backend.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface NoteRepository extends JpaRepository<Note, Long> {
    Optional<Note> findByEtudiantIdAndModuleId(Long etudiantId, Long moduleId);
    List<Note> findByModuleId(Long moduleId);
    List<Note> findByEtudiantId(Long etudiantId);
    List<Note> findByEtudiantIdAndModuleSemestreId(Long etudiantId, Long
            semestreId);
}