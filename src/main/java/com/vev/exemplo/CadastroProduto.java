package com.vev.exemplo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Classe responsável por gerenciar o cadastro de produtos.
 * 
 * Melhorias para testabilidade:
 * - Removido o padrão Singleton fraco
 * - Inicialização de dados desacoplada do construtor
 * - Injeção de dependência via construtor
 * - Sem estado global
 */
public class CadastroProduto {
    private List<Produto> produtos;
    private final ProdutoLoader produtoLoader;

    /**
     * Construtor que aceita um ProdutoLoader para injeção de dependência.
     * Os dados NÃO são carregados automaticamente - use carregaProdutos() para isso.
     * 
     * @param produtoLoader implementação do carregador de produtos
     */
    public CadastroProduto(ProdutoLoader produtoLoader) {
        this.produtoLoader = produtoLoader;
        this.produtos = new ArrayList<>();
    }

    /**
     * Factory method para criar uma instância com carregador de arquivo.
     * Útil para uso em produção.
     * 
     * @return nova instância com ProdutoFileLoader
     * @throws IOException se houver erro ao carregar dados
     */
    public static CadastroProduto criarComArquivo() throws IOException {
        CadastroProduto cadastro = new CadastroProduto(new ProdutoFileLoader());
        cadastro.carregaProdutos();
        return cadastro;
    }

    /**
     * Carrega os produtos usando o ProdutoLoader injetado.
     * Pode ser chamada explicitamente para controlar o momento do carregamento.
     * 
     * @throws IOException se houver erro ao carregar
     */
    public void carregaProdutos() throws IOException {
        this.produtos = produtoLoader.carregar();
    }

    /**
     * Recupera um produto pelo código.
     * 
     * @param codigo código do produto
     * @return o produto encontrado ou null se não existir
     */
    public Produto recuperaPorCodigo(int codigo) {
        return produtos.stream()
            .filter(prod -> prod.getCodigo() == codigo)
            .findAny()
            .orElse(null);
    }

    /**
     * Retorna todos os produtos carregados.
     * 
     * @return lista cópia dos produtos
     */
    public List<Produto> todos() {
        return new ArrayList<>(produtos);
    }

    /**
     * Filtra produtos pela moeda de venda.
     * 
     * @param moeda código da moeda (ex: "BRL", "USD")
     * @return lista de produtos vendidos na moeda especificada
     */
    public List<Produto> produtosVendidosEm(String moeda) {
        return produtos.stream()
            .filter(prod -> prod.getMoeda().equals(moeda))
            .collect(Collectors.toList());
    }

    /**
     * Filtra produtos por preço máximo.
     * 
     * @param valor preço máximo desejado
     * @return lista de produtos com preço inferior ao valor especificado
     */
    public List<Produto> produtosMaisBaratosQue(float valor) {
        return produtos.stream()
            .filter(prod -> prod.getPrecoUnitario() < valor)
            .collect(Collectors.toList());
    }
}
