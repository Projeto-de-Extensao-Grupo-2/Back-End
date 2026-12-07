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
import school.sptech.exemplojwt.repository.FichaTecnicaRepository;
import school.sptech.exemplojwt.repository.ItemPedidoRepository;
import school.sptech.exemplojwt.service.DashboardPrevisaoService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DashboardPrevisaoServiceTest {

    @Mock
    private ItemPedidoRepository itemPedidoRepository;

    @Mock
    private FichaTecnicaRepository fichaTecnicaRepository;

    @InjectMocks
    private DashboardPrevisaoService service;

    // -------------------------------------------------------------------------
    // Helpers de fixture
    // -------------------------------------------------------------------------

    private Produto criarProduto(Long id, String nome) {
        Produto p = new Produto();
        p.setId(id);
        p.setNome(nome);
        return p;
    }

    private Ingrediente criarIngrediente(Long id, String nome, String unidade) {
        Ingrediente i = new Ingrediente();
        i.setId(id);
        i.setNome(nome);
        i.setUnidade_medida(unidade);
        return i;
    }

    private FichaTecnica criarFicha(Long id, Produto produto, Ingrediente ingrediente, double qtdUsada) {
        FichaTecnica f = new FichaTecnica();
        f.setId(id);
        f.setProduto(produto);
        f.setIngrediente(ingrediente);
        f.setQuantidade_usada(qtdUsada);
        return f;
    }

    private ItemPedido criarItemPedido(Long id, Produto produto, int quantidade) {
        Pedido pedido = new Pedido();
        pedido.setStatus(StatusPedido.ENTREGUE);
        pedido.setCriado_em(LocalDateTime.now());

        ItemPedido ip = new ItemPedido();
        ip.setId(id);
        ip.setProduto(produto);
        ip.setPedido(pedido);
        ip.setQuantidade(quantidade);
        ip.setPreco_unitario(25.0);
        return ip;
    }

    private void mockItemPorStatus(List<ItemPedido> itens) {
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(itens);
    }

    // -------------------------------------------------------------------------
    // calcularVariacaoPercent
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("calcularVariacaoPercent: referência zero e atual positivo deve retornar 100%")
    void variacaoComReferenciaZeroEAtualPositivo() {
        double resultado = service.calcularVariacaoPercent(0, 50);
        Assertions.assertEquals(100.0, resultado);
    }

    @Test
    @DisplayName("calcularVariacaoPercent: referência zero e atual zero deve retornar 0%")
    void variacaoComAmboosZero() {
        double resultado = service.calcularVariacaoPercent(0, 0);
        Assertions.assertEquals(0.0, resultado);
    }

    @Test
    @DisplayName("calcularVariacaoPercent: referência e atual iguais deve retornar 0%")
    void variacaoComValoresIguais() {
        double resultado = service.calcularVariacaoPercent(100, 100);
        Assertions.assertEquals(0.0, resultado);
    }

    @Test
    @DisplayName("calcularVariacaoPercent: atual maior que referência deve retornar variação positiva")
    void variacaoPositiva() {
        double resultado = service.calcularVariacaoPercent(100, 110);
        Assertions.assertEquals(10.0, resultado, 0.001);
    }

    @Test
    @DisplayName("calcularVariacaoPercent: atual menor que referência deve retornar variação negativa")
    void variacaoNegativa() {
        double resultado = service.calcularVariacaoPercent(100, 80);
        Assertions.assertEquals(-20.0, resultado, 0.001);
    }

    // -------------------------------------------------------------------------
    // calcularProximidadePercent
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("calcularProximidadePercent: previsto e real iguais deve retornar 100%")
    void proximidadePerfeita() {
        double resultado = service.calcularProximidadePercent(10, 10);
        Assertions.assertEquals(100.0, resultado);
    }

    @Test
    @DisplayName("calcularProximidadePercent: previsto zero e real zero deve retornar 100%")
    void proximidadeAmbosZero() {
        double resultado = service.calcularProximidadePercent(0, 0);
        Assertions.assertEquals(100.0, resultado);
    }

    @Test
    @DisplayName("calcularProximidadePercent: previsto zero e real positivo deve retornar 0%")
    void proximidadePrevistoZeroRealPositivo() {
        double resultado = service.calcularProximidadePercent(0, 5);
        Assertions.assertEquals(0.0, resultado);
    }

    @Test
    @DisplayName("calcularProximidadePercent: diferença grande deve retornar valor baixo (mínimo 0)")
    void proximidadeDiferencaGrande() {
        double resultado = service.calcularProximidadePercent(5, 100);
        Assertions.assertEquals(0.0, resultado); // clamped a 0
    }

    // -------------------------------------------------------------------------
    // somarQuantidadesDia
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("somarQuantidadesDia: sem itens no dia deve retornar 0")
    void somarQuantidadesDiaSemItens() {
        mockItemPorStatus(Collections.emptyList());
        int resultado = service.somarQuantidadesDia(LocalDate.now());
        Assertions.assertEquals(0, resultado);
    }

    @Test
    @DisplayName("somarQuantidadesDia: deve somar quantidades de todos os itens retornados")
    void somarQuantidadesDiaComItens() {
        Produto prod = criarProduto(1L, "Frango");
        List<ItemPedido> itens = List.of(
                criarItemPedido(1L, prod, 3),
                criarItemPedido(2L, prod, 7));
        mockItemPorStatus(itens);

        int resultado = service.somarQuantidadesDia(LocalDate.now());
        Assertions.assertEquals(10, resultado);
    }

    // -------------------------------------------------------------------------
    // pratosVendidosHoje
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("pratosVendidosHoje: sem vendas em nenhum dia deve retornar total 0 e media 0")
    void pratosVendidosHojeSemDados() {
        mockItemPorStatus(Collections.emptyList());

        PrevisaoPratosVendidosDto dto = service.pratosVendidosHoje();

        Assertions.assertEquals(0, dto.getTotalHoje());
        Assertions.assertEquals(0.0, dto.getMediaMesmoDiaSemana());
        Assertions.assertEquals(0.0, dto.getVariacaoPercent());
    }

    @Test
    @DisplayName("pratosVendidosHoje: com vendas hoje e sem histórico deve retornar variação 100%")
    void pratosVendidosHojeComVendasSemHistorico() {
        Produto prod = criarProduto(1L, "Pizza");
        // Primeira chamada (hoje) retorna itens; demais (semanas passadas) retornam vazio
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod, 10)))
                .thenReturn(Collections.emptyList())
                .thenReturn(Collections.emptyList())
                .thenReturn(Collections.emptyList())
                .thenReturn(Collections.emptyList());

        PrevisaoPratosVendidosDto dto = service.pratosVendidosHoje();

        Assertions.assertEquals(10, dto.getTotalHoje());
        Assertions.assertEquals(0.0, dto.getMediaMesmoDiaSemana());
        Assertions.assertEquals(100.0, dto.getVariacaoPercent());
    }

    // -------------------------------------------------------------------------
    // calcularNecessidadePorIngrediente
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("calcularNecessidadePorIngrediente: lista vazia deve retornar mapa vazio")
    void necessidadeSemItens() {
        var resultado = service.calcularNecessidadePorIngrediente(Collections.emptyList());
        Assertions.assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("calcularNecessidadePorIngrediente: deve multiplicar quantidade_usada por quantidade do item")
    void necessidadeComItensEFicha() {
        Produto prod = criarProduto(1L, "Risoto");
        Ingrediente ing = criarIngrediente(1L, "Arroz", "kg");
        FichaTecnica ficha = criarFicha(1L, prod, ing, 0.5);

        Mockito.when(fichaTecnicaRepository.findByProdutoId(1L)).thenReturn(List.of(ficha));

        ItemPedido ip = criarItemPedido(1L, prod, 4);
        var resultado = service.calcularNecessidadePorIngrediente(List.of(ip));

        Assertions.assertEquals(1, resultado.size());
        Assertions.assertEquals(2.0, resultado.get(1L), 0.001); // 0.5 * 4 = 2.0
    }

    @Test
    @DisplayName("calcularNecessidadePorIngrediente: múltiplos itens do mesmo ingrediente devem acumular")
    void necessidadeAcumulaIngredienteRepetido() {
        Produto prod = criarProduto(1L, "Frango");
        Ingrediente ing = criarIngrediente(1L, "Sal", "kg");
        FichaTecnica ficha = criarFicha(1L, prod, ing, 0.1);

        Mockito.when(fichaTecnicaRepository.findByProdutoId(1L)).thenReturn(List.of(ficha));

        ItemPedido ip1 = criarItemPedido(1L, prod, 2);
        ItemPedido ip2 = criarItemPedido(2L, prod, 3);
        var resultado = service.calcularNecessidadePorIngrediente(List.of(ip1, ip2));

        Assertions.assertEquals(0.5, resultado.get(1L), 0.001); // 0.1 * (2 + 3)
    }

    @Test
    @DisplayName("calcularNecessidadePorIngrediente: produto sem ficha técnica deve retornar mapa vazio")
    void necessidadeProdutoSemFicha() {
        Produto prod = criarProduto(99L, "SemFicha");
        Mockito.when(fichaTecnicaRepository.findByProdutoId(99L)).thenReturn(Collections.emptyList());

        ItemPedido ip = criarItemPedido(1L, prod, 5);
        var resultado = service.calcularNecessidadePorIngrediente(List.of(ip));

        Assertions.assertTrue(resultado.isEmpty());
    }

    // -------------------------------------------------------------------------
    // insumosParaAmanha
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("insumosParaAmanha: sem vendas deve retornar lista vazia e pesoTotal 0")
    void insumosParaAmanhaVazio() {
        mockItemPorStatus(Collections.emptyList());

        PrevisaoInsumosResponseDto dto = service.insumosParaAmanha();

        Assertions.assertTrue(dto.getInsumos().isEmpty());
        Assertions.assertEquals(0.0, dto.getPesoTotalKg());
    }

    @Test
    @DisplayName("insumosParaAmanha: com vendas deve retornar insumo calculado corretamente")
    void insumosParaAmanhaComVendas() {
        Produto prod = criarProduto(1L, "Macarrão");
        Ingrediente ing = criarIngrediente(1L, "Trigo", "kg");
        FichaTecnica ficha = criarFicha(1L, prod, ing, 0.3);

        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod, 10)))
                .thenReturn(Collections.emptyList());

        Mockito.when(fichaTecnicaRepository.findByProdutoId(1L)).thenReturn(List.of(ficha));
        Mockito.when(fichaTecnicaRepository.findAll()).thenReturn(List.of(ficha));

        PrevisaoInsumosResponseDto dto = service.insumosParaAmanha();

        Assertions.assertEquals(1, dto.getInsumos().size());
        Assertions.assertEquals(3.0, dto.getPesoTotalKg(), 0.001); // 0.3 * 10
        Assertions.assertEquals("Trigo", dto.getInsumos().get(0).getNome());
    }

    // -------------------------------------------------------------------------
    // insumosParaSeteDias
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("insumosParaSeteDias: sem vendas deve retornar lista vazia e pesoTotal 0")
    void insumosParaSeteDiasVazio() {
        mockItemPorStatus(Collections.emptyList());

        PrevisaoInsumosResponseDto dto = service.insumosParaSeteDias();

        Assertions.assertTrue(dto.getInsumos().isEmpty());
        Assertions.assertEquals(0.0, dto.getPesoTotalKg());
    }

    // -------------------------------------------------------------------------
    // pratosMaisVendidos
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("pratosMaisVendidos: sem vendas deve retornar lista vazia")
    void pratosMaisVendidosSemVendas() {
        mockItemPorStatus(Collections.emptyList());

        List<PratoMaisVendidoDto> resultado = service.pratosMaisVendidos(null, 10);

        Assertions.assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("pratosMaisVendidos: deve ordenar por quantidade decrescente")
    void pratosMaisVendidosOrdemDecrescente() {
        Produto prod1 = criarProduto(1L, "Frango");
        Produto prod2 = criarProduto(2L, "Peixe");

        // Hoje: frango 5, peixe 10 — semana anterior: vazio
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod1, 5), criarItemPedido(2L, prod2, 10)))
                .thenReturn(Collections.emptyList());

        List<PratoMaisVendidoDto> resultado = service.pratosMaisVendidos(null, 0);

        Assertions.assertEquals(2, resultado.size());
        Assertions.assertEquals("Peixe", resultado.get(0).getNome()); // maior quantidade primeiro
    }

    @Test
    @DisplayName("pratosMaisVendidos: limite deve restringir o tamanho da lista")
    void pratosMaisVendidosComLimite() {
        Produto prod1 = criarProduto(1L, "A");
        Produto prod2 = criarProduto(2L, "B");
        Produto prod3 = criarProduto(3L, "C");

        List<ItemPedido> itens = List.of(
                criarItemPedido(1L, prod1, 10),
                criarItemPedido(2L, prod2, 8),
                criarItemPedido(3L, prod3, 6));

        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(itens)
                .thenReturn(Collections.emptyList());

        List<PratoMaisVendidoDto> resultado = service.pratosMaisVendidos(null, 2);

        Assertions.assertEquals(2, resultado.size());
    }

    @Test
    @DisplayName("pratosMaisVendidos: com data fornecida deve usar essa data como referência")
    void pratosMaisVendidosComDataEspecifica() {
        Produto prod = criarProduto(1L, "Salada");
        LocalDate dataEspecifica = LocalDate.of(2026, 11, 15);

        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod, 7)))
                .thenReturn(Collections.emptyList());

        List<PratoMaisVendidoDto> resultado = service.pratosMaisVendidos(dataEspecifica, 10);

        Assertions.assertEquals(1, resultado.size());
        Assertions.assertEquals(7, resultado.get(0).getQuantidadeHoje());
    }

    // -------------------------------------------------------------------------
    // comparacaoConsumo
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("comparacaoConsumo: sem vendas deve retornar lista vazia")
    void comparacaoConsumoSemVendas() {
        mockItemPorStatus(Collections.emptyList());

        List<ComparacaoConsumoDto> resultado = service.comparacaoConsumo();

        Assertions.assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("comparacaoConsumo: deve calcular proximidade corretamente quando previsto == real")
    void comparacaoConsumoProximidadePerfeita() {
        Produto prod = criarProduto(1L, "Sopa");
        Ingrediente ing = criarIngrediente(1L, "Sal", "g");
        FichaTecnica ficha = criarFicha(1L, prod, ing, 0.05);

        // Ontem, anteontem e hoje têm 10 itens → consumo = 0.5 sempre
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod, 10)));

        Mockito.when(fichaTecnicaRepository.findByProdutoId(1L)).thenReturn(List.of(ficha));
        Mockito.when(fichaTecnicaRepository.findAll()).thenReturn(List.of(ficha));

        List<ComparacaoConsumoDto> resultado = service.comparacaoConsumo();

        Assertions.assertFalse(resultado.isEmpty());
        Assertions.assertEquals(100.0, resultado.get(0).getProximidadePercent(), 0.01);
    }

    // -------------------------------------------------------------------------
    // listaCompras
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("listaCompras: sem vendas deve retornar lista vazia")
    void listaComprasSemVendas() {
        mockItemPorStatus(Collections.emptyList());

        List<ItemListaComprasDto> resultado = service.listaCompras();

        Assertions.assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("listaCompras: necessidade alta deve ter urgência IMEDIATA")
    void listaComprasUrgenciaImediata() {
        Produto prod = criarProduto(1L, "Churrasco");
        Ingrediente ing = criarIngrediente(1L, "Carne", "kg");
        FichaTecnica ficha = criarFicha(1L, prod, ing, 2.0); // 2 kg por prato

        // Ontem: 10 pratos → necessidade = 20 kg → urgência IMEDIATA (> 10)
        // 7 dias: também retornará algo
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod, 10)));

        Mockito.when(fichaTecnicaRepository.findByProdutoId(1L)).thenReturn(List.of(ficha));
        Mockito.when(fichaTecnicaRepository.findAll()).thenReturn(List.of(ficha));

        List<ItemListaComprasDto> resultado = service.listaCompras();

        Assertions.assertFalse(resultado.isEmpty());
        Assertions.assertEquals("IMEDIATA", resultado.get(0).getUrgencia());
    }

    @Test
    @DisplayName("listaCompras: necessidade moderada deve ter urgência DIA_SEGUINTE")
    void listaComprasUrgenciaDiaSeguinte() {
        Produto prod = criarProduto(1L, "Sopa");
        Ingrediente ing = criarIngrediente(1L, "Caldo", "l");
        FichaTecnica ficha = criarFicha(1L, prod, ing, 0.5); // 0.5 l por prato

        // Ontem: 8 pratos → necessidade = 4 l → urgência DIA_SEGUINTE (> 3 e <= 10)
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod, 8)));

        Mockito.when(fichaTecnicaRepository.findByProdutoId(1L)).thenReturn(List.of(ficha));
        Mockito.when(fichaTecnicaRepository.findAll()).thenReturn(List.of(ficha));

        List<ItemListaComprasDto> resultado = service.listaCompras();

        Assertions.assertFalse(resultado.isEmpty());
        Assertions.assertEquals("DIA_SEGUINTE", resultado.get(0).getUrgencia());
    }

    @Test
    @DisplayName("listaCompras: necessidade baixa deve ter urgência SEMANAL")
    void listaComprasUrgenciaSemanal() {
        Produto prod = criarProduto(1L, "Café");
        Ingrediente ing = criarIngrediente(1L, "Pó de café", "g");
        FichaTecnica ficha = criarFicha(1L, prod, ing, 0.3); // 0.3 g por prato

        // Ontem: 2 pratos → necessidade = 0.6 g → urgência SEMANAL (<= 3)
        Mockito.when(itemPedidoRepository.findByStatusPedidoAndPeriodo(
                        Mockito.eq(StatusPedido.ENTREGUE),
                        Mockito.any(LocalDateTime.class),
                        Mockito.any(LocalDateTime.class)))
                .thenReturn(List.of(criarItemPedido(1L, prod, 2)));

        Mockito.when(fichaTecnicaRepository.findByProdutoId(1L)).thenReturn(List.of(ficha));
        Mockito.when(fichaTecnicaRepository.findAll()).thenReturn(List.of(ficha));

        List<ItemListaComprasDto> resultado = service.listaCompras();

        Assertions.assertFalse(resultado.isEmpty());
        Assertions.assertEquals("SEMANAL", resultado.get(0).getUrgencia());
    }
}
