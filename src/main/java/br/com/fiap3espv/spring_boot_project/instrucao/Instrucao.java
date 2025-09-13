package br.com.fiap3espv.spring_boot_project.instrucao;

import br.com.fiap3espv.spring_boot_project.aluno.Aluno;
import br.com.fiap3espv.spring_boot_project.instrutor.Instrutor;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "instrucoes")
public class Instrucao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @NotNull
    private Aluno aluno;

    @ManyToOne
    private Instrutor instrutor;

    @NotNull
    @Future
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    private MotivoCancelamento motivoCancelamento;

    private boolean cancelada = false;

    public Instrucao() {}

    public Instrucao(Aluno aluno, Instrutor instrutor, LocalDateTime dataHora) {
        this.aluno = aluno;
        this.instrutor = instrutor;
        this.dataHora = dataHora;
    }

    public void cancelar(MotivoCancelamento motivo) {
        this.cancelada = true;
        this.motivoCancelamento = motivo;
    }

    // Getters
    public Long getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Instrutor getInstrutor() { return instrutor; }
    public LocalDateTime getDataHora() { return dataHora; }
    public boolean isCancelada() { return cancelada; }
    public MotivoCancelamento getMotivoCancelamento() { return motivoCancelamento; }
}
