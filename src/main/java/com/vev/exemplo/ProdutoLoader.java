package com.vev.exemplo;

import java.io.IOException;
import java.util.List;

/**
 * Interface para carregar produtos de uma fonte de dados.
 * Permite desacoplamento da implementação específica de armazenamento.
 */
public interface ProdutoLoader {
    /**
     * Carrega a lista de produtos da fonte de dados
     * @return Lista de produtos
     * @throws IOException se houver erro ao carregar
     */
    List<Produto> carregar() throws IOException;
}
