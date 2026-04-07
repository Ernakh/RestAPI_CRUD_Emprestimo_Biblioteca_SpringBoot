/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.SimulaAC1;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService service;

    public EmprestimoController(EmprestimoService service) {
        this.service = service;
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrar(@RequestBody Emprestimo emprestimo) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.cadastrar(emprestimo));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(mensagem(e.getMessage()));
        }
    }

    @GetMapping("/listar")
    public ResponseEntity<List<Emprestimo>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/buscar/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(service.buscarPorId(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensagem(e.getMessage()));
        }
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<?> atualizar(@PathVariable Integer id, @RequestBody Emprestimo emprestimo) {
        try {
            return ResponseEntity.ok(service.atualizar(id, emprestimo));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensagem(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(mensagem(e.getMessage()));
        }
    }

    @DeleteMapping("/remover/{id}")
    public ResponseEntity<?> remover(@PathVariable Integer id) {
        try {
            service.remover(id);
            return ResponseEntity.ok(mensagem("Empréstimo removido com sucesso."));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensagem(e.getMessage()));
        }
    }

    @PatchMapping("/devolver/{id}")
    public ResponseEntity<?> devolver(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(service.devolver(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(mensagem(e.getMessage()));
        }
    }

    @GetMapping("/em-aberto")
    public ResponseEntity<List<Emprestimo>> listarEmAberto() {
        return ResponseEntity.ok(service.listarEmAberto());
    }

    @GetMapping("/atrasados")
    public ResponseEntity<List<Emprestimo>> listarAtrasados() {
        return ResponseEntity.ok(service.listarAtrasados());
    }

    @GetMapping("/curso/{curso}")
    public ResponseEntity<List<Emprestimo>> buscarPorCurso(@PathVariable String curso) {
        return ResponseEntity.ok(service.buscarPorCurso(curso));
    }

    private Map<String, String> mensagem(String texto) {
        Map<String, String> resposta = new HashMap<>();
        resposta.put("mensagem", texto);
        return resposta;
    }
}