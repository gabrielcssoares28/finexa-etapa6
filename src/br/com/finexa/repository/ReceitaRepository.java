package br.com.finexa.repository;

import br.com.finexa.model.Receita;
import java.math.BigDecimal;
import java.util.List;

public interface ReceitaRepository {

    Receita salvar(Receita receita);

    BigDecimal calcularTotalPorUsuario(int idUsuario);

    List<Receita> listarPorUsuario(int idUsuario);
}