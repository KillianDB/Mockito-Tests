package com.vev.exemplo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Testes unitários de CadastroProduto usando Mockito.
 * 
 * Demonstra como usar mocks para desacoplar dos testes e garantir
 * que apenas a lógica da classe é testada, não as suas dependências.
 * 
 * Usa a anotação @ExtendWith(MockitoExtension.class) para integração
 * automática do Mockito com JUnit 5.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Testes de CadastroProduto com Mockito")
class CadastroProdutoMockitoTest {

    @Mock
    private ProdutoLoader produtoLoaderMock;

    private CadastroProduto cadastro;
    private List<Produto> produtosFake;

    @BeforeEach
    void setUp() {
        // Cria lista de produtos fake para usar no mock
        produtosFake = criarProdutosFake();
        cadastro = new CadastroProduto(produtoLoaderMock);
    }

    private List<Produto> criarProdutosFake() {
        List<Produto> produtos = new ArrayList<>();
        produtos.add(new Produto(1, "Notebook", 3000.0f, "BRL"));
        produtos.add(new Produto(2, "Mouse", 50.0f, "BRL"));
        produtos.add(new Produto(3, "Teclado", 150.0f, "BRL"));
        produtos.add(new Produto(4, "Monitor", 1200.0f, "BRL"));
        produtos.add(new Produto(5, "Headphone", 200.0f, "USD"));
        return produtos;
    }

    @Nested
    @DisplayName("Teste de carregamento de dados")
    class CarregamentoDados {

        @Test
        @DisplayName("carregaProdutos deve chamar o loader e popular a lista")
        void testCarregaProdutosComSucesso() throws IOException {
            // Arrange
            when(produtoLoaderMock.carregar()).thenReturn(produtosFake);

            // Act
            cadastro.carregaProdutos();

            // Assert
            assertEquals(5, cadastro.todos().size());
            verify(produtoLoaderMock).carregar();
            verify(produtoLoaderMock, times(1)).carregar(); // Verifica que foi chamado exatamente 1 vez
        }

        @Test
        @DisplayName("carregaProdutos deve limpar dados anteriores")
        void testCarregaProdutosLimpaDataosAnteriores() throws IOException {
            // Arrange
            List<Produto> produtos1 = new ArrayList<>();
            produtos1.add(new Produto(1, "Produto 1", 100.0f, "BRL"));

            List<Produto> produtos2 = new ArrayList<>();
            produtos2.add(new Produto(2, "Produto 2", 200.0f, "BRL"));
            produtos2.add(new Produto(3, "Produto 3", 300.0f, "BRL"));

            // Simula dois carregamentos sucessivos
            when(produtoLoaderMock.carregar())
                .thenReturn(produtos1)
                .thenReturn(produtos2);

            // Act
            cadastro.carregaProdutos();
            assertEquals(1, cadastro.todos().size());

            cadastro.carregaProdutos();
            assertEquals(2, cadastro.todos().size());

            // Assert
            verify(produtoLoaderMock, times(2)).carregar();
        }

        @Test
        @DisplayName("carregaProdutos sem dados anteriores começa com lista vazia")
        void testCarregaProdutosSemDadosAnteriores() throws IOException {
            // Arrange & Act
            List<Produto> todos = cadastro.todos();

            // Assert
            assertTrue(todos.isEmpty(), "Lista deve estar vazia antes de carregar produtos");
        }

        @Test
        @DisplayName("Erro ao carregar propagado corretamente")
        void testCarregaProdutosComErro() throws IOException {
            // Arrange
            when(produtoLoaderMock.carregar()).thenThrow(new IOException("Erro ao ler arquivo"));

            // Act & Assert
            assertThrows(IOException.class, () -> cadastro.carregaProdutos());
            verify(produtoLoaderMock).carregar();
        }
    }

    @Nested
    @DisplayName("Teste de recuperação por código")
    class RecuperacaoPorCodigo {

        @BeforeEach
        void setup() throws IOException {
            when(produtoLoaderMock.carregar()).thenReturn(produtosFake);
            cadastro.carregaProdutos();
        }

        @Test
        @DisplayName("recuperaPorCodigo com código existente")
        void testRecuperaPorCodigoExistente() {
            // Act
            Produto produto = cadastro.recuperaPorCodigo(1);

            // Assert
            assertNotNull(produto, "Produto não deve ser null");
            assertEquals(1, produto.getCodigo());
            assertEquals("Notebook", produto.getDescricao());
            assertEquals(3000.0f, produto.getPrecoUnitario());
            assertEquals("BRL", produto.getMoeda());
        }

        @Test
        @DisplayName("recuperaPorCodigo com código inexistente retorna null")
        void testRecuperaPorCodigoInexistente() {
            // Act
            Produto produto = cadastro.recuperaPorCodigo(999);

            // Assert
            assertNull(produto, "Deve retornar null para código inexistente");
        }

        @Test
        @DisplayName("recuperaPorCodigo com múltiplos produtos")
        void testRecuperaPorCodigoMultiplosProdutos() {
            // Act
            Produto produto2 = cadastro.recuperaPorCodigo(2);
            Produto produto5 = cadastro.recuperaPorCodigo(5);

            // Assert
            assertEquals("Mouse", produto2.getDescricao());
            assertEquals("Headphone", produto5.getDescricao());
        }
    }

    @Nested
    @DisplayName("Teste de filtragem por moeda")
    class FiltroMoeda {

        @BeforeEach
        void setup() throws IOException {
            when(produtoLoaderMock.carregar()).thenReturn(produtosFake);
            cadastro.carregaProdutos();
        }

        @Test
        @DisplayName("produtosVendidosEm BRL retorna todos produtos em BRL")
        void testProdutosVendidosEmBRL() {
            // Act
            List<Produto> produtosBRL = cadastro.produtosVendidosEm("BRL");

            // Assert
            assertEquals(4, produtosBRL.size());
            assertTrue(produtosBRL.stream().allMatch(p -> "BRL".equals(p.getMoeda())));
        }

        @Test
        @DisplayName("produtosVendidosEm USD retorna apenas produtos em USD")
        void testProdutosVendidosEmUSD() {
            // Act
            List<Produto> produtosUSD = cadastro.produtosVendidosEm("USD");

            // Assert
            assertEquals(1, produtosUSD.size());
            assertEquals("Headphone", produtosUSD.get(0).getDescricao());
            assertEquals("USD", produtosUSD.get(0).getMoeda());
        }

        @Test
        @DisplayName("produtosVendidosEm com moeda inexistente retorna lista vazia")
        void testProdutosVendidosEmMoedaInexistente() {
            // Act
            List<Produto> produtosEUR = cadastro.produtosVendidosEm("EUR");

            // Assert
            assertTrue(produtosEUR.isEmpty());
        }

        @Test
        @DisplayName("produtosVendidosEm é case-sensitive")
        void testProdutosVendidosEmCaseSensitive() {
            // Act
            List<Produto> produtosMinusculo = cadastro.produtosVendidosEm("brl");
            List<Produto> produtosMaiusculo = cadastro.produtosVendidosEm("BRL");

            // Assert
            assertTrue(produtosMinusculo.isEmpty());
            assertFalse(produtosMaiusculo.isEmpty());
        }
    }

    @Nested
    @DisplayName("Teste de filtragem por preço")
    class FiltroPorPreco {

        @BeforeEach
        void setup() throws IOException {
            when(produtoLoaderMock.carregar()).thenReturn(produtosFake);
            cadastro.carregaProdutos();
        }

        @Test
        @DisplayName("produtosMaisBaratosQue retorna produtos com preço menor")
        void testProdutosMaisBaratosQue() {
            // Act
            List<Produto> produtosBaratos = cadastro.produtosMaisBaratosQue(200.0f);

            // Assert
            assertEquals(2, produtosBaratos.size());
            assertTrue(produtosBaratos.stream().allMatch(p -> p.getPrecoUnitario() < 200.0f));
        }

        @Test
        @DisplayName("produtosMaisBaratosQue com valor alto retorna todos")
        void testProdutosMaisBaratosQueComValorAlto() {
            // Act
            List<Produto> produtosBaratos = cadastro.produtosMaisBaratosQue(5000.0f);

            // Assert
            assertEquals(5, produtosBaratos.size());
        }

        @Test
        @DisplayName("produtosMaisBaratosQue com valor zero retorna lista vazia")
        void testProdutosMaisBaratosQueComValorZero() {
            // Act
            List<Produto> produtosBaratos = cadastro.produtosMaisBaratosQue(0.0f);

            // Assert
            assertTrue(produtosBaratos.isEmpty());
        }

        @Test
        @DisplayName("produtosMaisBaratosQue exclui produtos com preço igual")
        void testProdutosMaisBaratosQueExcluiPrecosIguais() {
            // Act - Mouse custa exatamente 50.0f
            List<Produto> produtos = cadastro.produtosMaisBaratosQue(50.0f);

            // Assert
            assertFalse(produtos.stream().anyMatch(p -> p.getPrecoUnitario() == 50.0f));
        }

        @Test
        @DisplayName("produtosMaisBaratosQue com valor negativo retorna lista vazia")
        void testProdutosMaisBaratosQueComValorNegativo() {
            // Act
            List<Produto> produtosBaratos = cadastro.produtosMaisBaratosQue(-100.0f);

            // Assert
            assertTrue(produtosBaratos.isEmpty());
        }
    }

    @Nested
    @DisplayName("Teste do método todos()")
    class MetodoTodos {

        @BeforeEach
        void setup() throws IOException {
            when(produtoLoaderMock.carregar()).thenReturn(produtosFake);
            cadastro.carregaProdutos();
        }

        @Test
        @DisplayName("todos retorna cópia da lista")
        void testTodosRetornaCopia() {
            // Act
            List<Produto> todos1 = cadastro.todos();
            List<Produto> todos2 = cadastro.todos();

            // Assert
            assertNotSame(todos1, todos2, "Deve retornar cópias diferentes");
            assertEquals(todos1.size(), todos2.size());
        }

        @Test
        @DisplayName("modificar retorno de todos não afeta o cadastro")
        void testTodosModificacaoNaoAfetaCadastro() {
            // Arrange
            List<Produto> todos = cadastro.todos();
            int sizeBefore = cadastro.todos().size();

            // Act
            todos.clear();

            // Assert
            assertEquals(sizeBefore, cadastro.todos().size());
            assertFalse(cadastro.todos().isEmpty());
        }

        @Test
        @DisplayName("todos sem carregamento retorna lista vazia")
        void testTodosSemCarregamento() {
            // Arrange
            CadastroProduto cadastroVazio = new CadastroProduto(produtoLoaderMock);

            // Act
            List<Produto> todos = cadastroVazio.todos();

            // Assert
            assertTrue(todos.isEmpty());
        }
    }

    @Nested
    @DisplayName("Cenários de teste integrados")
    class CenariosIntegrados {

        @BeforeEach
        void setup() throws IOException {
            when(produtoLoaderMock.carregar()).thenReturn(produtosFake);
            cadastro.carregaProdutos();
        }

        @Test
        @DisplayName("Combinação de filtros: BRL E preço < 500")
        void testCombinacaoFiltros() {
            // Act
            List<Produto> resultado = cadastro.produtosVendidosEm("BRL")
                .stream()
                .filter(p -> p.getPrecoUnitario() < 500.0f)
                .collect(Collectors.toList());

            // Assert
            assertEquals(2, resultado.size());
            assertTrue(resultado.stream().allMatch(p -> 
                "BRL".equals(p.getMoeda()) && p.getPrecoUnitario() < 500.0f));
        }

        @Test
        @DisplayName("Verificar número de chamadas ao mock após múltiplas operações")
        void testVerificacaoMultiplasChamadas() throws IOException {
            // Resetar mock e recarregar
            reset(produtoLoaderMock);
            when(produtoLoaderMock.carregar()).thenReturn(produtosFake);

            // Act
            cadastro.carregaProdutos(); // 1ª chamada
            cadastro.recuperaPorCodigo(1);
            cadastro.produtosVendidosEm("BRL");
            cadastro.produtosMaisBaratosQue(1000.0f);

            // Assert - O loader deve ter sido chamado apenas 1 vez no carregamento
            verify(produtoLoaderMock, times(1)).carregar();
        }

        @Test
        @DisplayName("Mock pode simular falha no carregamento e recuperação")
        void testSimulacaoFalhaCarregamento() throws IOException {
            // Arrange - Mock que falha na primeira chamada, sucede na segunda
            ProdutoLoader mockComFalha = mock(ProdutoLoader.class);
            when(mockComFalha.carregar())
                .thenThrow(new IOException("Conexão falhou"))
                .thenReturn(produtosFake);

            CadastroProduto cadastroComFalha = new CadastroProduto(mockComFalha);

            // Act & Assert - primeira tentativa falha
            assertThrows(IOException.class, cadastroComFalha::carregaProdutos);

            // Act & Assert - segunda tentativa sucede
            cadastroComFalha.carregaProdutos();
            assertEquals(5, cadastroComFalha.todos().size());

            verify(mockComFalha, times(2)).carregar();
        }
    }

    @Nested
    @DisplayName("Testes com dados vazios")
    class DadosVazios {

        @Test
        @DisplayName("Carregamento de lista vazia")
        void testCarregamentoListaVazia() throws IOException {
            // Arrange
            when(produtoLoaderMock.carregar()).thenReturn(new ArrayList<>());

            // Act
            cadastro.carregaProdutos();

            // Assert
            assertTrue(cadastro.todos().isEmpty());
        }

        @Test
        @DisplayName("Operações em cadastro vazio")
        void testOperacoesEmCadastroVazio() throws IOException {
            // Arrange
            when(produtoLoaderMock.carregar()).thenReturn(new ArrayList<>());
            cadastro.carregaProdutos();

            // Act & Assert
            assertNull(cadastro.recuperaPorCodigo(1));
            assertTrue(cadastro.produtosVendidosEm("BRL").isEmpty());
            assertTrue(cadastro.produtosMaisBaratosQue(1000.0f).isEmpty());
        }
    }
}
