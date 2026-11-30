package br.edu.restaurantes.aplicacao;

import java.util.List;
import java.util.function.Function;

import br.edu.soa.restaurante.dominio.*;

public interface Repositorio {
	<T> T transacao (Function<Sessao, T> trabalho);
	
	interface Sessao {
		
		Mesa mesa(long id, boolean bloquear);
		List<Mesa> mesas();
		Mesa salvarMesa (long id, int numero);
		void ocupaMesa (long id, situacaoMesa situacao);
		void excluirMesa(long id);
		
		
		Categoria categoria(long id);
		List<Categoria> categorias();
		Categoria salvarCategoria(Categoria categoria);
		void excluirCategoria(long id);
		
		
		Produto produto(long id, boolean bloquear);
		List<Produto> produtos();
		Produto salvarProduto(Produto produto);
		void excluirProduto(long id);
		
		
		Pedido pedido (long id, boolean bloquear);
		List<Pedido> pedidos();
		Pedido inserirPedido (long mesaId);
		
		void inserirItem (long pedidoId, Produto produto, int quantidade);
		void quantidadeItem (long pedidoId, long itemId, int quantidade);
		void removerItem (long pedidoId, long itemId);
		void encerrarPedido(long id, situacaoPedido situacao);
	}
	
	
}
