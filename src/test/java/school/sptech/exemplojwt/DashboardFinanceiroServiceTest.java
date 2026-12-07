package school.sptech.exemplojwt;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.dto.dashboard.*;
import school.sptech.exemplojwt.entity.*;
import school.sptech.exemplojwt.repository.ItemPedidoRepository;
import school.sptech.exemplojwt.repository.PedidoRepository;
import school.sptech.exemplojwt.service.DashboardFinanceiroService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DashboardFinanceiroServiceTest {

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private DashboardFinanceiroService service;

    // -------------------------------------------------------------------------
    // Helpers de fixture
    // -------------------------------------------------------------------------

    private Produto criarProduto(Long id, String nome) {
        Produto p = new Produto();
        p.setId(id);
        p.setNome(nome);
        return p;
    }

    private ItemPedido criarItemPedido(Long id, Produto produto, int quantidade, double precoUnitario) {
        Pedido pedido = new Pedido();
        pedido.setStatus(StatusPedido.ENTREGUE);
        pedido.setCriado_em(LocalDateTime.now());

        ItemPedido ip = new ItemPedido();
        ip.setId(id);
        ip.setProduto(produto);
        ip.setPedido(pedido);
        ip.setQuantidade(quantidade);
        ip.setPreco_unitario(precoUnitario);
        return ip;
    }

    private void mockItens(List<ItemPedido> itens) {
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(itens);
    }

    private void mockItensDuasChamadas(List<ItemPedido> primeira, List<ItemPedido> segunda) {
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(primeira)
                .thenReturn(segunda);
    }

    // -------------------------------------------------------------------------
    // calcularVendas
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("calcularVendas: sem itens deve retornar 0")
    void calcularVendasSemItens() {
        mockItens(Collections.emptyList());

        double resultado = service.calcularVendas(LocalDateTime.now().minusDays(1), LocalDateTime.now());

        Assertions.assertEquals(0.0, resultado);
    }

    @Test
    @DisplayName("calcularVendas: deve somar preco_unitario * quantidade de cada item")
    void calcularVendasComItens() {
        Produto prod = criarProduto(1L, "Prato A");
        List<ItemPedido> itens = List.of(
                criarItemPedido(1L, prod, 2, 30.0),  // 60
                criarItemPedido(2L, prod, 3, 20.0));  // 60
        mockItens(itens);

        double resultado = service.calcularVendas(LocalDateTime.now().minusDays(1), LocalDateTime.now());

        Assertions.assertEquals(120.0, resultado, 0.01);
    }

    // -------------------------------------------------------------------------
    // calcularVariacaoPercent
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("calcularVariacaoPercent: referência zero e atual positivo deve retornar 100%")
    void variacaoComReferenciaZeroFinanceiro() {
        double resultado = service.calcularVariacaoPercent(0, 1000);
        Assertions.assertEquals(100.0, resultado);
    }

    @Test
    @DisplayName("calcularVariacaoPercent: ambos zero deve retornar 0%")
    void variacaoAmbosZeroFinanceiro() {
        double resultado = service.calcularVariacaoPercent(0, 0);
        Assertions.assertEquals(0.0, resultado);
    }

    @Test
    @DisplayName("calcularVariacaoPercent: crescimento de 50% deve retornar 50%")
    void variacaoCrescimentoCinquentaPorCento() {
        double resultado = service.calcularVariacaoPercent(1000, 1500);
        Assertions.assertEquals(50.0, resultado, 0.001);
    }

    // -------------------------------------------------------------------------
    // kpis
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("kpis: sem vendas no período deve retornar todos os KPIs zerados")
    void kpisSemVendas() {
        mockItens(Collections.emptyList());

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        FinanceiroKpisDto dto = service.kpis(inicio, fim);

        Assertions.assertEquals(0.0, dto.getVendasTotais());
        Assertions.assertEquals(0.0, dto.getDespesasOperacionais());
        Assertions.assertEquals(0.0, dto.getLucroLiquido());
        Assertions.assertEquals(0.0, dto.getMargemLiquidaPercent());
    }

    @Test
    @DisplayName("kpis: com vendas deve calcular despesas como 40% das vendas")
    void kpisDespesasSaoCinquentaPorCentoDasVendas() {
        Produto prod = criarProduto(1L, "Prato");
        mockItensDuasChamadas(
                List.of(criarItemPedido(1L, prod, 10, 100.0)), // período atual → R$ 1.000
                Collections.emptyList());                       // período anterior → R$ 0

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        FinanceiroKpisDto dto = service.kpis(inicio, fim);

        Assertions.assertEquals(1000.0, dto.getVendasTotais(), 0.01);
        Assertions.assertEquals(400.0, dto.getDespesasOperacionais(), 0.01);  // 40%
        Assertions.assertEquals(600.0, dto.getLucroLiquido(), 0.01);
        Assertions.assertEquals(60.0, dto.getMargemLiquidaPercent(), 0.01);    // 60%
    }

    @Test
    @DisplayName("kpis: com período anterior sem vendas deve retornar variação 100%")
    void kpisVariacaoComPeriodoAnteriorZerado() {
        Produto prod = criarProduto(1L, "Prato");
        mockItensDuasChamadas(
                List.of(criarItemPedido(1L, prod, 5, 50.0)), // atual
                Collections.emptyList());                     // anterior

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        FinanceiroKpisDto dto = service.kpis(inicio, fim);

        Assertions.assertEquals(100.0, dto.getVariacaoVendasPercent(), 0.01);
        Assertions.assertEquals(0.0, dto.getVendasPeriodoAnterior(), 0.01);
    }

    @Test
    @DisplayName("kpis: com período anterior maior deve retornar variação negativa")
    void kpisVariacaoNegativa() {
        Produto prod = criarProduto(1L, "Prato");
        mockItensDuasChamadas(
                List.of(criarItemPedido(1L, prod, 5, 100.0)),  // atual → R$ 500
                List.of(criarItemPedido(2L, prod, 10, 100.0))); // anterior → R$ 1.000

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        FinanceiroKpisDto dto = service.kpis(inicio, fim);

        Assertions.assertEquals(-50.0, dto.getVariacaoVendasPercent(), 0.01);
    }

    // -------------------------------------------------------------------------
    // metas
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("metas: sem vendas deve ter progresso 0 em todos os indicadores")
    void metasSemVendas() {
        mockItens(Collections.emptyList());

        MetaFinanceiraDto dto = service.metas(12, 2026);

        Assertions.assertEquals(0.0, dto.getProgressoVendasPercent());
        Assertions.assertEquals(0.0, dto.getProgressoLucroPercent());
        Assertions.assertFalse(dto.isDentroDoEsperado());
    }

    @Test
    @DisplayName("metas: vendas suficientes devem resultar em dentroDoEsperado true")
    void metasDentroDoEsperado() {
        Produto prod = criarProduto(1L, "Prato");
        // Vende R$ 18.000 → progresso = 90% → dentro do esperado (>= 80%)
        mockItens(List.of(criarItemPedido(1L, prod, 180, 100.0)));

        MetaFinanceiraDto dto = service.metas(12, 2026);

        Assertions.assertTrue(dto.isDentroDoEsperado());
        Assertions.assertEquals(18000.0, dto.getVendasRealizadas(), 0.01);
    }

    @Test
    @DisplayName("metas: valores retornados devem refletir metas fixas do backend")
    void metasValoresFixos() {
        mockItens(Collections.emptyList());

        MetaFinanceiraDto dto = service.metas(1, 2026);

        Assertions.assertEquals(DashboardFinanceiroService.META_VENDAS_MENSAL, dto.getMetaVendas());
        Assertions.assertEquals(DashboardFinanceiroService.META_DESPESAS_MENSAL, dto.getMetaDespesas());
        Assertions.assertEquals(DashboardFinanceiroService.META_LUCRO_MENSAL, dto.getMetaLucro());
    }

    // -------------------------------------------------------------------------
    // desempenhoCardapio
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("desempenhoCardapio: sem itens deve retornar lista vazia")
    void desempenhoCardapioVazio() {
        mockItens(Collections.emptyList());

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        List<DesempenhoCardapioItemDto> resultado = service.desempenhoCardapio(inicio, fim);

        Assertions.assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("desempenhoCardapio: um único prato deve ter 100% de contribuição")
    void desempenhoCardapioUmPrato() {
        Produto prod = criarProduto(1L, "Único");
        mockItens(List.of(criarItemPedido(1L, prod, 5, 40.0)));

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        List<DesempenhoCardapioItemDto> resultado = service.desempenhoCardapio(inicio, fim);

        Assertions.assertEquals(1, resultado.size());
        Assertions.assertEquals(100.0, resultado.get(0).getContribuicaoPercent(), 0.01);
        Assertions.assertEquals(200.0, resultado.get(0).getFaturamento(), 0.01); // 5 * 40
    }

    @Test
    @DisplayName("desempenhoCardapio: dois pratos com mesmo faturamento devem ter ~50% de contribuição cada")
    void desempenhoCardapioDoisPratosIguais() {
        Produto prod1 = criarProduto(1L, "Prato A");
        Produto prod2 = criarProduto(2L, "Prato B");
        mockItens(List.of(
                criarItemPedido(1L, prod1, 5, 40.0),  // R$ 200
                criarItemPedido(2L, prod2, 5, 40.0))); // R$ 200

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        List<DesempenhoCardapioItemDto> resultado = service.desempenhoCardapio(inicio, fim);

        Assertions.assertEquals(2, resultado.size());
        Assertions.assertEquals(50.0, resultado.get(0).getContribuicaoPercent(), 0.01);
        Assertions.assertEquals(50.0, resultado.get(1).getContribuicaoPercent(), 0.01);
    }

    @Test
    @DisplayName("desempenhoCardapio: deve ordenar por quantidade decrescente")
    void desempenhoCardapioOrdemDecrescente() {
        Produto prod1 = criarProduto(1L, "Menos vendido");
        Produto prod2 = criarProduto(2L, "Mais vendido");
        mockItens(List.of(
                criarItemPedido(1L, prod1, 2, 50.0),
                criarItemPedido(2L, prod2, 20, 10.0)));

        LocalDate inicio = LocalDate.of(2026, 12, 1);
        LocalDate fim = LocalDate.of(2026, 12, 7);
        List<DesempenhoCardapioItemDto> resultado = service.desempenhoCardapio(inicio, fim);

        Assertions.assertEquals("Mais vendido", resultado.get(0).getNome());
    }

    // -------------------------------------------------------------------------
    // historicoAnual
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("historicoAnual: deve retornar exatamente 12 meses")
    void historicoAnualRetornaDozeItens() {
        mockItens(Collections.emptyList());

        List<HistoricoMensalItemDto> resultado = service.historicoAnual(2026);

        Assertions.assertEquals(12, resultado.size());
    }

    @Test
    @DisplayName("historicoAnual: meses devem estar numerados de 1 a 12")
    void historicoAnualMesesDeUmADoze() {
        mockItens(Collections.emptyList());

        List<HistoricoMensalItemDto> resultado = service.historicoAnual(2026);

        for (int i = 0; i < 12; i++) {
            Assertions.assertEquals(i + 1, resultado.get(i).getMes());
        }
    }

    @Test
    @DisplayName("historicoAnual: despesas devem ser 40% das entradas")
    void historicoAnualDespesasQuarentaPorCento() {
        Produto prod = criarProduto(1L, "Prato");
        // Sempre retorna R$ 1.000 (qualquer mês)
        mockItens(List.of(criarItemPedido(1L, prod, 10, 100.0)));

        List<HistoricoMensalItemDto> resultado = service.historicoAnual(2025);

        for (HistoricoMensalItemDto item : resultado) {
            Assertions.assertEquals(item.getEntradas() * 0.40, item.getSaidas(), 0.01);
        }
    }

    @Test
    @DisplayName("historicoAnual: com todos os meses zerados não deve marcar maior nem menor movimento")
    void historicoAnualSemDadosNaoMarcaMaiorNemMenor() {
        mockItens(Collections.emptyList());

        List<HistoricoMensalItemDto> resultado = service.historicoAnual(2026);

        long maiores = resultado.stream().filter(HistoricoMensalItemDto::isMaiorMovimento).count();
        long menores = resultado.stream().filter(HistoricoMensalItemDto::isMenorMovimento).count();

        Assertions.assertEquals(0, maiores);
        Assertions.assertEquals(0, menores);
    }

    @Test
    @DisplayName("historicoAnual: nome do mês deve estar capitalizado e em português")
    void historicoAnualNomeMesEmPortugues() {
        mockItens(Collections.emptyList());

        List<HistoricoMensalItemDto> resultado = service.historicoAnual(2026);

        // Verifica alguns meses conhecidos
        Assertions.assertTrue(resultado.get(0).getNomeMes().startsWith("Jan"));  // Janeiro
        Assertions.assertTrue(resultado.get(11).getNomeMes().startsWith("Dez")); // Dezembro
    }

    // -------------------------------------------------------------------------
    // avaliacoes
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("avaliacoes: deve retornar notas e comentários definidos no backend")
    void avaliacoesRetornaDadosMock() {
        AvaliacaoClienteDto dto = service.avaliacoes();

        Assertions.assertEquals(4.3, dto.getNotaMediaComida(), 0.01);
        Assertions.assertEquals(4.7, dto.getNotaMediaAtendimento(), 0.01);
        Assertions.assertFalse(dto.getComentariosRecentes().isEmpty());
    }

    @Test
    @DisplayName("avaliacoes: notas devem estar no intervalo válido [0, 5]")
    void avaliacoesNotasNoIntervaloValido() {
        AvaliacaoClienteDto dto = service.avaliacoes();

        Assertions.assertTrue(dto.getNotaMediaComida() >= 0 && dto.getNotaMediaComida() <= 5);
        Assertions.assertTrue(dto.getNotaMediaAtendimento() >= 0 && dto.getNotaMediaAtendimento() <= 5);
    }
}
