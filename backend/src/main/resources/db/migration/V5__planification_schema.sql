CREATE TABLE salle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    capacite INT NOT NULL,
    type VARCHAR(50) NOT NULL
);

CREATE TABLE seance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    date_seance DATE NOT NULL,
    heure_debut TIME NOT NULL,
    heure_fin TIME NOT NULL,
    groupe VARCHAR(50) NOT NULL,
    module_id BIGINT NOT NULL,
    enseignant_id BIGINT NOT NULL,
    salle_id BIGINT NOT NULL,
    CONSTRAINT fk_seance_module FOREIGN KEY (module_id) REFERENCES module(id) ON DELETE CASCADE,
    CONSTRAINT fk_seance_enseignant FOREIGN KEY (enseignant_id) REFERENCES enseignant(id) ON DELETE CASCADE,
    CONSTRAINT fk_seance_salle FOREIGN KEY (salle_id) REFERENCES salle(id) ON DELETE CASCADE
);

INSERT INTO salle (code, nom, capacite, type) VALUES
('A1', 'Salle A1', 40, 'COURS'),
('B2', 'Salle TP B2', 25, 'TP'),
('AMPHI-1', 'Grand Amphithéâtre 1', 150, 'AMPHI');