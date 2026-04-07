/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.SimulaAC1;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class EmprestimoService {

    private final List<Emprestimo> emprestimos = new ArrayList<>();
    private Integer proximoId = 1;

    public Emprestimo cadastrar(Emprestimo emprestimo) {
        validarCamposBasicos(emprestimo);
        verificarLivroDisponivel(emprestimo.getLivro(), null);

        emprestimo.setId(proximoId++);
        emprestimo.setStatus(StatusEmprestimo.EMPRESTADO);

        emprestimos.add(emprestimo);
        return emprestimo;
    }

    public List<Emprestimo> listar() {
        atualizarStatusAutomaticamente();
        return emprestimos;
    }

    public Emprestimo buscarPorId(Integer id) {
        Emprestimo emprestimo = buscarExistente(id);
        atualizarStatusDoEmprestimo(emprestimo);
        return emprestimo;
    }

    public Emprestimo atualizar(Integer id, Emprestimo novoEmprestimo) {
        Emprestimo existente = buscarExistente(id);

        validarCamposBasicos(novoEmprestimo);
        verificarLivroDisponivel(novoEmprestimo.getLivro(), id);

        existente.setAluno(novoEmprestimo.getAluno());
        existente.setLivro(novoEmprestimo.getLivro());
        existente.setAutor(novoEmprestimo.getAutor());
        existente.setDataEmprestimo(novoEmprestimo.getDataEmprestimo());
        existente.setDataPrevistaDevolucao(novoEmprestimo.getDataPrevistaDevolucao());
        existente.setCurso(novoEmprestimo.getCurso());

        if (novoEmprestimo.getStatus() != null) {
            existente.setStatus(novoEmprestimo.getStatus());
        }

        atualizarStatusDoEmprestimo(existente);
        return existente;
    }

    public void remover(Integer id) {
        Emprestimo emprestimo = buscarExistente(id);
        emprestimos.remove(emprestimo);
    }

    public Emprestimo devolver(Integer id) {
        Emprestimo emprestimo = buscarExistente(id);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        return emprestimo;
    }

    public List<Emprestimo> listarEmAberto() {
        atualizarStatusAutomaticamente();

        List<Emprestimo> emAberto = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getStatus() == StatusEmprestimo.EMPRESTADO
                    || emprestimo.getStatus() == StatusEmprestimo.ATRASADO) {
                emAberto.add(emprestimo);
            }
        }
        return emAberto;
    }

    public List<Emprestimo> listarAtrasados() {
        atualizarStatusAutomaticamente();

        List<Emprestimo> atrasados = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getStatus() == StatusEmprestimo.ATRASADO) {
                atrasados.add(emprestimo);
            }
        }
        return atrasados;
    }

    public List<Emprestimo> buscarPorCurso(String curso) {
        atualizarStatusAutomaticamente();

        List<Emprestimo> listaCurso = new ArrayList<>();
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getCurso() != null
                    && emprestimo.getCurso().equalsIgnoreCase(curso)) {
                listaCurso.add(emprestimo);
            }
        }
        return listaCurso;
    }

    private Emprestimo buscarExistente(Integer id) {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getId().equals(id)) {
                return emprestimo;
            }
        }
        throw new NoSuchElementException("Empréstimo não encontrado.");
    }

    private void validarCamposBasicos(Emprestimo emprestimo) {
        if (emprestimo.getAluno() == null || emprestimo.getAluno().trim().isEmpty()) {
            throw new IllegalArgumentException("O aluno não pode estar vazio.");
        }

        if (emprestimo.getLivro() == null || emprestimo.getLivro().trim().isEmpty()) {
            throw new IllegalArgumentException("O livro não pode estar vazio.");
        }

        if (emprestimo.getAutor() == null || emprestimo.getAutor().trim().isEmpty()) {
            throw new IllegalArgumentException("O autor não pode estar vazio.");
        }

        if (emprestimo.getCurso() == null || emprestimo.getCurso().trim().isEmpty()) {
            throw new IllegalArgumentException("O curso não pode estar vazio.");
        }

        if (emprestimo.getDataEmprestimo() == null) {
            throw new IllegalArgumentException("A data de empréstimo não pode estar vazia.");
        }

        if (emprestimo.getDataPrevistaDevolucao() == null) {
            throw new IllegalArgumentException("A data prevista de devolução não pode estar vazia.");
        }

        if (emprestimo.getDataPrevistaDevolucao().isBefore(emprestimo.getDataEmprestimo())) {
            throw new IllegalArgumentException("A data prevista de devolução não pode ser anterior à data de empréstimo.");
        }
    }

    private void verificarLivroDisponivel(String livro, Integer idIgnorado) {
        for (Emprestimo emprestimo : emprestimos) {
            boolean mesmoLivro = emprestimo.getLivro().equalsIgnoreCase(livro);
            boolean mesmoId = idIgnorado != null && emprestimo.getId().equals(idIgnorado);
            boolean livroEmAberto = emprestimo.getStatus() == StatusEmprestimo.EMPRESTADO
                    || emprestimo.getStatus() == StatusEmprestimo.ATRASADO;

            if (mesmoLivro && !mesmoId && livroEmAberto) {
                throw new IllegalArgumentException("Este livro já está emprestado e não pode ser emprestado novamente.");
            }
        }
    }

    private void atualizarStatusAutomaticamente() {
        for (Emprestimo emprestimo : emprestimos) {
            atualizarStatusDoEmprestimo(emprestimo);
        }
    }

    private void atualizarStatusDoEmprestimo(Emprestimo emprestimo) {
        if (emprestimo.getStatus() == StatusEmprestimo.EMPRESTADO
                && emprestimo.getDataPrevistaDevolucao().isBefore(LocalDate.now())) {
            emprestimo.setStatus(StatusEmprestimo.ATRASADO);
        }
    }
}