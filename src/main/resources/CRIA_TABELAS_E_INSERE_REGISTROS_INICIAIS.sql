CREATE TABLE funcionario ( rowid BIGINT AUTO_INCREMENT PRIMARY KEY, nm_funcionario VARCHAR(255) NOT NULL);
INSERT INTO funcionario (nm_funcionario) VALUES ('João'), ('Maria'), ('José'), ('Joana');

CREATE TABLE agenda ( rowid BIGINT AUTO_INCREMENT PRIMARY KEY,  nm_agenda VARCHAR(255) NOT NULL,  periodo_disponivel INTEGER NOT NULL, CONSTRAINT ck_agenda_periodo_disponivel  CHECK (periodo_disponivel IN (1, 2, 3)));

INSERT INTO agenda (nm_agenda, periodo_disponivel) VALUES ('Agenda Manhã', 1), ('Agenda Tarde', 2), ('Agenda Integral', 3);