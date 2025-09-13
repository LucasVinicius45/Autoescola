CREATE TABLE instrucoes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    aluno_id BIGINT NOT NULL,
    instrutor_id BIGINT,
    data_hora DATETIME NOT NULL,
    motivo_cancelamento VARCHAR(50),
    cancelada BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_instrucoes PRIMARY KEY (id),

    CONSTRAINT fk_instrucoes_aluno FOREIGN KEY (aluno_id) REFERENCES alunos(id),
    CONSTRAINT fk_instrucoes_instrutor FOREIGN KEY (instrutor_id) REFERENCES instrutores(id)
);
