
package br.edu.restaurantes.aplicacao;

import br.edu.soa.restaurante.dominio.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.List;
import java.util.function.Function;

public final class Restaurante {
	
    private final Repositorio repositorio;

    public Restaurante(Repositorio repositorio) { 
    	this.repositorio = repositorio; 
	}


    public List<Mesa> listarMesas() { 
    	return repositorio.transacao(Repositorio.Sessao::mesas); 
	}
    
 
    public Mesa consultarMesa(long id) { 
    	return repositorio.transacao(s -> s.mesa(id, false));
	}

    public Mesa salvarMesa(long id, int numero) {
    	
        if (id < 0 || numero < 1 || numero > 9999) throw Falha.invalido("Número da mesa entre 1 e 9999; ID não negativo.");
        return repositorio.transacao(s -> {
            if (id > 0 && s.mesa(id, true).situacao() == situacaoMesa.OCUPADO)
                throw Falha.conflito("MESA_OCUPADA", "Libere a mesa antes de alterar seu número.");
            return s.salvarMesa(id, numero);
        });
    }
    
 
    public void excluirMesa(long id) {
        repositorio.transacao(s -> {
            if (s.mesa(id, true).situacao() == situacaoMesa.OCUPADO)
                throw Falha.conflito("MESA_OCUPADA", "Mesa possui pedido aberto.");
            s.excluirMesa(id); return null;
        });
    }
}