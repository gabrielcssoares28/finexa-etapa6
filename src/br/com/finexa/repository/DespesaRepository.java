package br.com.finexa.repository;

import br.com.finexa.model.Despesa;
import java.math.BigDecimal;
import java.util.List;

public interface DespesaRepository {

    Despesa salvar(Despesa despesa);

    BigDecimal calcularTotalPorUsuario(int idUsuario);

    List<Despesa> listarPorUsuario(int idUsuario);
}