package br.com.fiap3espv.spring_boot_project.controller;

import br.com.fiap3espv.spring_boot_project.aluno.AlunoRepository;
import br.com.fiap3espv.spring_boot_project.instrucao.*;
import br.com.fiap3espv.spring_boot_project.instrutor.Instrutor;
import br.com.fiap3espv.spring_boot_project.instrutor.InstrutorRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/instrucoes")
public class InstrucaoController {

    @Autowired
    private InstrucaoRepository instrucaoRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private InstrutorRepository instrutorRepository;

    // 📌 Agendar instrução
    @PostMapping
    @Transactional
    public ResponseEntity<?> agendar(@RequestBody @Valid DadosAgendamentoInstrucao dados) {
        var aluno = alunoRepository.findById(dados.idAluno())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        if (!aluno.isAtivo()) {
            return ResponseEntity.badRequest().body("Aluno está inativo.");
        }

        Instrutor instrutor = null;
        if (dados.idInstrutor() != null) {
            instrutor = instrutorRepository.findById(dados.idInstrutor())
                    .orElseThrow(() -> new RuntimeException("Instrutor não encontrado"));
            if (!instrutor.getAtivo()) {
                return ResponseEntity.badRequest().body("Instrutor está inativo.");
            }
        }

        LocalDateTime dataHora = dados.dataHora();

        // 📌 Validações de negócio
        if (dataHora.getMinute() != 0) {
            return ResponseEntity.badRequest().body("As instruções devem começar em hora cheia.");
        }

        if (dataHora.getHour() < 6 || dataHora.getHour() > 21) {
            return ResponseEntity.badRequest().body("Horário fora do expediente (06h às 21h).");
        }

        if (dataHora.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return ResponseEntity.badRequest().body("Não é possível agendar aos domingos.");
        }

        if (dataHora.isBefore(LocalDateTime.now().plusMinutes(30))) {
            return ResponseEntity.badRequest().body("Agendamento deve ter no mínimo 30 minutos de antecedência.");
        }

        // Máximo de 2 instruções no mesmo dia por aluno
        long countAlunoDia = instrucaoRepository.findAll().stream()
                .filter(i -> i.getAluno().getId().equals(aluno.getId()))
                .filter(i -> i.getDataHora().toLocalDate().equals(dataHora.toLocalDate()))
                .count();

        if (countAlunoDia >= 2) {
            return ResponseEntity.badRequest().body("Aluno já possui 2 instruções neste dia.");
        }

        // Se não escolheu instrutor → sortear um disponível
        if (instrutor == null) {
            var instrutoresDisponiveis = instrutorRepository.findAll().stream()
                    .filter(Instrutor::getAtivo)
                    .filter(i -> instrucaoRepository.findAll().stream()
                            .noneMatch(instr -> instr.getInstrutor() != null &&
                                    instr.getInstrutor().getId().equals(i.getId()) &&
                                    instr.getDataHora().equals(dataHora)))
                    .toList();

            if (instrutoresDisponiveis.isEmpty()) {
                return ResponseEntity.badRequest().body("Nenhum instrutor disponível nesse horário.");
            }

            instrutor = instrutoresDisponiveis.get(new Random().nextInt(instrutoresDisponiveis.size()));
        } else {

            // Se instrutor já tiver instrução nesse horário → erro
            Instrutor finalInstrutor = instrutor;
            boolean ocupado = instrucaoRepository.findAll().stream()
                    .anyMatch(i -> i.getInstrutor() != null &&
                            i.getInstrutor().getId().equals(finalInstrutor.getId()) &&
                            i.getDataHora().equals(dataHora));

            if (ocupado) {
                return ResponseEntity.badRequest().body("Instrutor já possui instrução nesse horário.");
            }
        }

        // Criar e salvar instrução
        var instrucao = new Instrucao(aluno, instrutor, dataHora);
        instrucaoRepository.save(instrucao);

        return ResponseEntity.ok(new DadosListagemInstrucao(instrucao));
    }

    // 📌 Listar instruções
    @GetMapping
    public ResponseEntity<Page<DadosListagemInstrucao>> listar(
            @PageableDefault(size = 10, sort = {"dataHora"}) Pageable paginacao) {
        var page = instrucaoRepository.findAll(paginacao).map(DadosListagemInstrucao::new);
        return ResponseEntity.ok(page);
    }

    // 📌 Cancelar instrução
    @DeleteMapping
    @Transactional
    public ResponseEntity<?> cancelar(@RequestBody @Valid DadosCancelamentoInstrucao dados) {
        var instrucao = instrucaoRepository.findById(dados.idInstrucao())
                .orElseThrow(() -> new RuntimeException("Instrução não encontrada"));

        if (instrucao.isCancelada()) {
            return ResponseEntity.badRequest().body("Instrução já está cancelada.");
        }

        if (instrucao.getDataHora().isBefore(LocalDateTime.now().plusHours(24))) {
            return ResponseEntity.badRequest().body("Cancelamento só é permitido com 24h de antecedência.");
        }

        instrucao.cancelar(dados.motivo());
        return ResponseEntity.noContent().build();
    }
}
