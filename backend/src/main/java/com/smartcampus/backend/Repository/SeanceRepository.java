package com.smartcampus.backend.Repository;

import com.smartcampus.backend.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;

public interface SeanceRepository extends JpaRepository<Seance, Long> {

    @Query("""
        SELECT COUNT(s) > 0 FROM Seance s
        WHERE s.salle.id = :salleId
          AND s.dateSeance = :dateSeance
          AND s.heureDebut < :heureFin
          AND s.heureFin > :heureDebut
    """)
    boolean existsConflitSalle(@Param("salleId") Long salleId,
                               @Param("dateSeance") LocalDate dateSeance,
                               @Param("heureDebut") LocalTime heureDebut,
                               @Param("heureFin") LocalTime heureFin);

    @Query("""
        SELECT COUNT(s) > 0 FROM Seance s
        WHERE s.enseignant.id = :enseignantId
          AND s.dateSeance = :dateSeance
          AND s.heureDebut < :heureFin
          AND s.heureFin > :heureDebut
    """)
    boolean existsConflitEnseignant(@Param("enseignantId") Long enseignantId,
                                    @Param("dateSeance") LocalDate dateSeance,
                                    @Param("heureDebut") LocalTime heureDebut,
                                    @Param("heureFin") LocalTime heureFin);

    java.util.List<Seance> findByEnseignantIdOrderByDateSeanceAscHeureDebutAsc(Long enseignantId);

    java.util.List<Seance> findByModuleFiliereIdOrderByDateSeanceAscHeureDebutAsc(Long filiereId);
}