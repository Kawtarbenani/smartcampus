CREATE TABLE note (
id BIGINT AUTO_INCREMENT PRIMARY KEY,
note_cc DOUBLE NOT NULL,
note_examen DOUBLE NOT NULL,
moyenne_module DOUBLE NOT NULL,
etudiant_id BIGINT NOT NULL,
module_id BIGINT NOT NULL,
CONSTRAINT fk_note_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiant(id) 
ON DELETE CASCADE,
CONSTRAINT fk_note_module FOREIGN KEY (module_id) REFERENCES module(id) ON 
DELETE CASCADE,
CONSTRAINT uq_note_etudiant_module UNIQUE (etudiant_id, module_id)
);
CREATE TABLE deliberation (
id BIGINT AUTO_INCREMENT PRIMARY KEY,
moyenne_generale DOUBLE NOT NULL,
statut VARCHAR(30) NOT NULL,
etudiant_id BIGINT NOT NULL,
semestre_id BIGINT NOT NULL,
CONSTRAINT fk_delib_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiant(id) 
ON DELETE CASCADE,
CONSTRAINT fk_delib_semestre FOREIGN KEY (semestre_id) REFERENCES semestre(id) 
ON DELETE CASCADE,
CONSTRAINT uq_delib_etudiant_semestre UNIQUE (etudiant_id, semestre_id)
);