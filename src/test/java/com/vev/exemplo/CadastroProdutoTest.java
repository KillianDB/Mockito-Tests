package com.vev.exemplo;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Exemplos de testes unitários de CadastroProduto usando ProdutoLoaderDouble.
 * 
 * Este arquivo mantém o padrão do Test Double manual para fins educacionais,
 * mas CadastroProdutoMockitoTest.java demonstra a abordagem moderna com Mockito.
 * 
 * Alterações para a nova interface de CadastroProduto:
 * - Construtor não carrega dados automaticamente
 * - carregaProdutos() deve ser chamado explicitamente após construção
 * - Sem estado global (Singleton removido)
 */
public class CadastroProdutoTest {
    
    private CadastroProduto cadastro;
    private ProdutoLoaderDouble loader;

    @Before
    public void setUp() throws IOException {
        // Usa o double ao invés do carregador de arquivo
        loader = new ProdutoLoaderDouble();
        cadastro = new CadastroProduto(loader);
        // IMPORTANTE: agora é necessário carregar os dados explicitamente
        cadastro.carregaProdutos();
    }

    @Test
    public void testRecuperaPorCodigoExistente() throws IOException {
        Produto p = cadastro.recuperaPorCodigo(1);
        assertNotNull(p);
        assertEquals(1, p.getCodigo());
        assertEquals("Notebook", p.getDescricao());
        assertEquals(3000.0f, p.getPrecoUnitario(), 0.01f);
    }

    @Test
    public void testRecuperaPorCodigoInexistente() throws IOException {
        Produto p = cadastro.recuperaPorCodigo(999);
        assertNull(p);
    }

    @Test
    public void testTodos() throws IOException {
        List<Produto> todos = cadastro.todos();
        assertEquals(5, todos.size());
    }

    @Test
    public void testProdutosVendidosEmBRL() throws IOException {
        List<Produto> produtosBRL = cadastro.produtosVendidosEm("BRL");
        assertEquals(4, produtosBRL.size());
        for (Produto p : produtosBRL) {
            assertEquals("BRL", p.getMoeda());
        }
    }

    @Test
    public void testProdutosVendidosEmUSD() throws IOException {
        List<Produto> produtosUSD = cadastro.produtosVendidosEm("USD");
        assertEquals(1, produtosUSD.size());
        assertEquals("Headphone", produtosUSD.get(0).getDescricao());
    }

    @Test
    public void testProdutosMaisBaratosQue() throws IOException {
        List<Produto> produtosBaratos = cadastro.produtosMaisBaratosQue(200.0f);
        assertEquals(2, produtosBaratos.size());
        for (Produto p : produtosBaratos) {
            assertTrue(p.getPrecoUnitario() < 200.0f);
        }
    }

    @Test
    public void testProdutosMaisBaratosQueComValorAlto() throws IOException {
        List<Produto> produtosBaratos = cadastro.produtosMaisBaratosQue(5000.0f);
        assertEquals(5, produtosBaratos.size());
    }

    @Test
    public void testCustomDoubleComProdutosPersonalizados() throws IOException {
        // Criando um double customizado com dados específicos
        List<Produto> customProdutos = new ArrayList<>();
        customProdutos.add(new Produto(10, "Produto A", 100.0f, "BRL"));
        customProdutos.add(new Produto(20, "Produto B", 200.0f, "USD"));
        
        ProdutoLoaderDouble customLoader = new ProdutoLoaderDouble(customProdutos);
        CadastroProduto customCadastro = new CadastroProduto(customLoader);
        // Agora precisa chamar carregaProdutos() explicitamente
        customCadastro.carregaProdutos();
        
        assertEquals(2, customCadastro.todos().size());
        assertNotNull(customCadastro.recuperaPorCodigo(10));
    }
}
