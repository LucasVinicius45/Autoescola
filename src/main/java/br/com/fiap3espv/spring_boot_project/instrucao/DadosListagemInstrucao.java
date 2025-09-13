package br.com.fiap3espv.spring_boot_project.instrucao;

import java.time.LocalDateTime;


public record DadosListagemInstrucao(
        Long id,
        String nomeAluno,
        String nomeInstrutor,
        LocalDateTime dataHora,
        boolean cancelada,
        MotivoCancelamento motivoCancelamento
) {
    public DadosListagemInstrucao(Instrucao instrucao) {
        this(
                instrucao.getId(),
                instrucao.getAluno().getNome(),
                instrucao.getInstrutor() != null ? instrucao.getInstrutor().getNome() : null,
                instrucao.getDataHora(),
                instrucao.isCancelada(),
                instrucao.getMotivoCancelamento()
        );
    }
}
