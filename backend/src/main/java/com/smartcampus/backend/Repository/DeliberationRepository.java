package com.smartcampus.backend.Repository;
import com.smartcampus.backend.entity.Deliberation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface DeliberationRepository extends JpaRepository<Deliberation, Long>
{
    Optional<Deliberation> findByEtudiantIdAndSemestreId(Long etudiantId, Long
            semestreId);
    List<Deliberation> findByEtudiantId(Long etudiantId);
    List<Deliberation> findBySemestreId(Long semestreId);
}