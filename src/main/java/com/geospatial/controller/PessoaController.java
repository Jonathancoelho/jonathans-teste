package com.geospatial.controller;

import com.geospatial.model.Pessoa;
import com.geospatial.service.PessoaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/person")
public class PessoaController {


    private final PessoaService service;


    public PessoaController(PessoaService service) {
        this.service = service;
    }


    @GetMapping
    public List<Pessoa> listarTodas() {

        return service.listarTodas();

    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pessoa criar(@RequestBody Pessoa pessoa) {

        return service.criarPessoa(pessoa);

    }

    @GetMapping("/{id}")
    public Pessoa buscarPorId(@PathVariable Integer id) {

        return service.buscarPorId(id);

    }

    @PutMapping("/{id}")
    public Pessoa atualizar(@PathVariable Integer id, @RequestBody Pessoa pessoa) {

        return service.atualizarPessoa(id, pessoa);

    }

    @PatchMapping("/{id}")
    public Pessoa atualizarAtributo(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> updates) {


        if (updates.size() != 1) {
            throw new IllegalArgumentException("Deve conter exatamente um atributo para patch");
        }

        String atributo = updates.keySet().iterator().next();
        Object valor = updates.get(atributo);

        return service.atualizarAtributo(id, atributo, valor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Integer id) {

        service.removerPessoa(id);

    }

    @GetMapping("/{id}/age")
    public long idade(
            @PathVariable Integer id,
            @RequestParam("output") String output) {

        return service.calcularIdade(id, output);

    }

    @GetMapping("/{id}/salary")
    public BigDecimal salario(
            @PathVariable Integer id,
            @RequestParam("output") String output) {

        return service.calcularSalario(id, output);

    }



}
