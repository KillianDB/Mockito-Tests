package com.vev.exemplo;

import java.io.IOException;

public class App {
    public static void main(String[] args) throws IOException {
        CadastroProduto
            .criarComArquivo()
            .todos()
            .forEach(System.out::println);
    }
}
