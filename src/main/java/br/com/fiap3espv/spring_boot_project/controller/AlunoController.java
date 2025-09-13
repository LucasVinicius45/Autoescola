package br.com.fiap3espv.spring_boot_project.controller;

import br.com.fiap3espv.spring_boot_project.aluno.*;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/alunos")
public class AlunoController {

    @Autowired
    private AlunoRepository repository;

    // Cadastrar aluno
    @PostMapping
    @Transactional
    public ResponseEntity<DadosListagemAluno> cadastrar(@RequestBody @Valid DadosCadastroAluno dados) {
        var aluno = new Aluno(dados);
        repository.save(aluno);
        return ResponseEntity.ok(new DadosListagemAluno(aluno));
    }

    // Listar alunos (paginado e ordenado por nome)
    @GetMapping
    public ResponseEntity<Page<DadosListagemAluno>> listar(
            @PageableDefault(size = 10, sort = {"nome"}) Pageable paginacao) {
                var page = repository.findAll(paginacao).map(DadosListagemAluno::new);
                return ResponseEntity.ok(page);
    }

    // Atualizar dados do aluno
    @PutMapping
    @Transactional
    public ResponseEntity<DadosListagemAluno> atualizar(@RequestBody @Valid DadosAtualizacaoAluno dados) {
        var aluno = repository.getReferenceById(dados.id());
        aluno.atualizarInformacoes(dados);
        return ResponseEntity.ok(new DadosListagemAluno(aluno));
    }

    // Exclusão lógica (inativar aluno)
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        var aluno = repository.getReferenceById(id);
        aluno.excluir();
        return ResponseEntity.noContent().build();
    }
}
