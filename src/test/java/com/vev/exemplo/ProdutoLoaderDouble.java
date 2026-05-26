package com.vev.exemplo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Double/Mock de ProdutoLoader para testes unitários.
 * Permite testar CadastroProduto sem dependência de arquivo.
 */
public class ProdutoLoaderDouble implements ProdutoLoader {
    private List<Produto> produtosFake;

    public ProdutoLoaderDouble(List<Produto> produtosFake) {
        this.produtosFake = produtosFake;
    }

    public ProdutoLoaderDouble() {
        this(criarProdutosFake());
    }

    @Override
    public List<Produto> carregar() throws IOException {
        return new ArrayList<>(produtosFake);
    }

    private static List<Produto> criarProdutosFake() {
        List<Produto> produtos = new ArrayList<>();
        produtos.add(new Produto(1, "Notebook", 3000.0f, "BRL"));
        produtos.add(new Produto(2, "Mouse", 50.0f, "BRL"));
        produtos.add(new Produto(3, "Teclado", 150.0f, "BRL"));
        produtos.add(new Produto(4, "Monitor", 1200.0f, "BRL"));
        produtos.add(new Produto(5, "Headphone", 200.0f, "USD"));
        return produtos;
    }
}
