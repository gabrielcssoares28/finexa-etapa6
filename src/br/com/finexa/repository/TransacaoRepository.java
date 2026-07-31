package br.com.finexa.repository;

import br.com.finexa.model.Transacao;
import java.util.List;

public interface TransacaoRepository {

    List<Transacao> listarHistoricoPorUsuario(int idUsuario);
}