package com.vev.exemplo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Implementação de ProdutoLoader que lê produtos de um arquivo.
 */
public class ProdutoFileLoader implements ProdutoLoader {
    private static final String FNAME = "produtos.dat";

    @Override
    public List<Produto> carregar() throws IOException {
        List<Produto> produtos = new ArrayList<>();
        String currDir = Paths.get("").toAbsolutePath().toString();
        String nameComplete = currDir + "/" + FNAME;
        Path path = Paths.get(nameComplete);
        
        try (Scanner sc = new Scanner(Files.newBufferedReader(path, StandardCharsets.UTF_8))) {
            while (sc.hasNext()) {
                String linha = sc.nextLine();
                String[] dados = linha.split(",");
                int codigo = Integer.parseInt(dados[0]);
                String descricao = dados[1];
                float preco = (float)Double.parseDouble(dados[2]);
                String moeda = dados[3];
                Produto p = new Produto(codigo, descricao, preco, moeda);
                produtos.add(p);
            }
        } catch (IOException x) {
            System.err.format("Erro de E/S: %s%n", x);
            throw x;
        }
        
        return produtos;
    }
}
