package com.geospatial.service;

import com.geospatial.model.Pessoa;
import com.geospatial.repository.PessoaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PessoaService {

    private static final BigDecimal SALARIO_INICIAL = new BigDecimal("1558.00");
    private static final BigDecimal PERCENTUAL_ANUAL = new BigDecimal("1.18");
    private static final BigDecimal BONUS_ANUAL = new BigDecimal("500.00");

    private static final BigDecimal SALARIO_MINIMO = new BigDecimal("1302.00");

    private final PessoaRepository repository;

    public PessoaService(PessoaRepository repository) {
        this.repository = repository;
    }

    public List<Pessoa> listarTodas() {

        return repository.findAll().stream().sorted(Comparator.comparing(Pessoa::getNome))
                .collect(Collectors.toList());
    }

    public Pessoa buscarPorId(Integer id) {

        return repository.findById(id);

    }

    public Pessoa criarPessoa(Pessoa pessoa) {

        return repository.save(pessoa);

    }

    public Pessoa atualizarPessoa(Integer id, Pessoa pessoa) {

        return repository.update(id, pessoa);

    }

    public Pessoa atualizarAtributo(Integer id, String atributo, Object valor) {

        Pessoa existente = repository.findById(id);

        switch (atributo) {
            case "nome":

                existente.setNome((String) valor);

                break;
            case "dataDeNascimento":

                existente.setDataDeNascimento(LocalDate.parse((String) valor));

                break;
            case "dataDeAdmissao":

                existente.setDataDeAdmissao(LocalDate.parse((String) valor));

                break;
            default:

                throw new IllegalArgumentException("Atributo '" + atributo + "' não reconhecido");

        }
        return repository.update(id, existente);
    }

    public void removerPessoa(Integer id) {

        repository.deleteById(id);

    }

    public long calcularIdade(Integer id, String output) {

        Pessoa pessoa = repository.findById(id);
        LocalDate hoje = LocalDate.now();

        return switch (output) {
            case "days" ->

                ChronoUnit.DAYS.between(pessoa.getDataDeNascimento(), hoje);

            case "months" ->

                ChronoUnit.MONTHS.between(pessoa.getDataDeNascimento(), hoje);

            case "years" ->

                Period.between(pessoa.getDataDeNascimento(), hoje).getYears();

            default ->
                throw new IllegalArgumentException("Parâmetro output inválido: " + output);
        };
    }

    public BigDecimal calcularSalario(Integer id, String output) {

        Pessoa pessoa = repository.findById(id);
        LocalDate hoje = LocalDate.now();
        int anosServico = Period.between(pessoa.getDataDeAdmissao(), hoje).getYears();


        BigDecimal salario = SALARIO_INICIAL;

        for (int i = 0; i < anosServico; i++) {
            salario = salario.multiply(PERCENTUAL_ANUAL).add(BONUS_ANUAL);
        }

        salario = salario.setScale(2, RoundingMode.HALF_UP);

        return switch (output) {
            case "full" ->

                salario;

            case "min" ->

                salario.divide(SALARIO_MINIMO, 2, RoundingMode.CEILING);

            default ->
                throw new IllegalArgumentException("Parâmetro output inválido: " + output);
        };
    }
}
