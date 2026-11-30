
package br.edu.restaurantes.aplicacao;


public final class Falha extends RuntimeException {

    public enum Tipo {
        VALIDACAO,      
        NAO_ENCONTRADO,   
        CONFLITO,        
        INTERNO          
    }

    private final String codigo;
    private final Tipo tipo;

    public Falha(String codigo, Tipo tipo, String mensagem) {
       
        super(mensagem);
        this.codigo = codigo;
        this.tipo = tipo;
    }

    public String codigo() {
        return codigo;
    }

    public Tipo tipo() {
        return tipo;
    }

    public static Falha invalido(String mensagem) {
        return new Falha("ENTRADA_INVALIDA", Tipo.VALIDACAO, mensagem);
    }

    public static Falha conflito(String codigo, String mensagem) {
        return new Falha(codigo, Tipo.CONFLITO, mensagem);
    }
}