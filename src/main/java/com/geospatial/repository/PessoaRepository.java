package com.geospatial.repository;

import com.geospatial.exception.ConflictException;
import com.geospatial.exception.NotFoundException;
import com.geospatial.model.Pessoa;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Component
public class PessoaRepository {


  private final Map<Integer, Pessoa> store = new ConcurrentHashMap<>();


  @PostConstruct
  public void init() {


    store.put(1, new Pessoa(1, "Ana Silva", LocalDate.of(1985, 3, 12), LocalDate.of(2010, 6, 20)));
    store.put(2, new Pessoa(2, "Bruno Souza", LocalDate.of(1990, 7, 5), LocalDate.of(2015, 1, 10)));
    store.put(3, new Pessoa(3, "Carlos Pereira", LocalDate.of(1982, 11, 30), LocalDate.of(2008, 9, 15)));


  }

  public Collection<Pessoa> findAll() {

    return store.values();

  }

  public Pessoa findById(Integer id) {

    Pessoa pessoa = store.get(id);
    if (pessoa == null) {

      throw new NotFoundException("Pessoa com id " + id + " não encontrada");

    }

    return pessoa;
  }

  public Pessoa save(Pessoa pessoa) {

    Integer id = pessoa.getId();

    if (id != null && store.containsKey(id)) {

      throw new ConflictException("Já existe pessoa com id " + id);

    }
    if (id == null) {

      id = store.keySet().stream().max(Comparator.naturalOrder()).orElse(0) + 1;
      pessoa.setId(id);

    }
    store.put(id, pessoa);

    return pessoa;
  }

  public Pessoa update(Integer id, Pessoa pessoaAtualizada) {

    if (!store.containsKey(id)) {

      throw new NotFoundException("Pessoa com id " + id + " não encontrada para atualização");

    }
    pessoaAtualizada.setId(id);

    store.put(id, pessoaAtualizada);

    return pessoaAtualizada;
  }

  public void deleteById(Integer id) {

    if (store.remove(id) == null) {

      throw new NotFoundException("Pessoa com id " + id + " não encontrada para exclusão");
    }
  }
}
