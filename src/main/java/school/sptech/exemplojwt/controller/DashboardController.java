package school.sptech.exemplojwt.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import school.sptech.exemplojwt.dto.dashboard.*;
import school.sptech.exemplojwt.service.DashboardFinanceiroService;
import school.sptech.exemplojwt.service.DashboardPrevisaoService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
@Tag(name = "Dashboard", description = "Indicadores de previsão de consumo e desempenho financeiro")
public class DashboardController {

    private final DashboardPrevisaoService previsaoService;
    private final DashboardFinanceiroService financeiroService;

    public DashboardController(DashboardPrevisaoService previsaoService,
                               DashboardFinanceiroService financeiroService) {
        this.previsaoService = previsaoService;
        this.financeiroService = financeiroService;
    }

    // =========================================================================
    // Previsão
    // =========================================================================

    @GetMapping("/previsao/pratos-vendidos-hoje")
    @Operation(
            summary = "Pratos vendidos hoje",
            description = "Retorna o total de pratos vendidos no dia (soma de itens de pedidos com status ENTREGUE), "
                    + "a média do mesmo dia da semana nas últimas " + 4 + " semanas e a variação percentual.")
    @ApiResponse(responseCode = "200", description = "Dados de previsão calculados",
            content = @Content(schema = @Schema(implementation = PrevisaoPratosVendidosDto.class)))
    public ResponseEntity<PrevisaoPratosVendidosDto> pratosVendidosHoje() {
        return ResponseEntity.status(200).body(previsaoService.pratosVendidosHoje());
    }

    @GetMapping("/previsao/insumos-amanha")
    @Operation(
            summary = "Previsão de insumos para amanhã",
            description = "Retorna quanto de cada ingrediente será necessário amanhã. "
                    + "Cálculo: pratos vendidos hoje × quantidade_usada da ficha técnica. "
                    + "Variação em relação à necessidade de hoje (base: vendas de ontem × ficha).")
    @ApiResponse(responseCode = "200", description = "Necessidade prevista de insumos para amanhã",
            content = @Content(schema = @Schema(implementation = PrevisaoInsumosResponseDto.class)))
    public ResponseEntity<PrevisaoInsumosResponseDto> insumosParaAmanha() {
        return ResponseEntity.status(200).body(previsaoService.insumosParaAmanha());
    }

    @GetMapping("/previsao/insumos-7-dias")
    @Operation(
            summary = "Previsão de insumos para 7 dias",
            description = "Retorna quanto de cada ingrediente será necessário na semana. "
                    + "Cálculo: pratos vendidos nos últimos 7 dias × quantidade_usada da ficha técnica. "
                    + "Variação em relação à semana anterior.")
    @ApiResponse(responseCode = "200", description = "Necessidade prevista de insumos para a semana",
            content = @Content(schema = @Schema(implementation = PrevisaoInsumosResponseDto.class)))
    public ResponseEntity<PrevisaoInsumosResponseDto> insumosParaSeteDias() {
        return ResponseEntity.status(200).body(previsaoService.insumosParaSeteDias());
    }

    @GetMapping("/previsao/pratos-mais-vendidos")
    @Operation(
            summary = "Pratos mais vendidos",
            description = "Ranking de pratos com a quantidade vendida na data informada (padrão: hoje), "
                    + "a quantidade no mesmo dia da semana anterior e o percentual de crescimento.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ranking de pratos calculado",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PratoMaisVendidoDto.class))))
    })
    public ResponseEntity<List<PratoMaisVendidoDto>> pratosMaisVendidos(
            @Parameter(description = "Data de referência (padrão: hoje). Formato: yyyy-MM-dd", example = "2026-12-07")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @Parameter(description = "Número máximo de pratos retornados (0 = todos)", example = "10")
            @RequestParam(defaultValue = "10") int limite) {
        return ResponseEntity.status(200).body(previsaoService.pratosMaisVendidos(data, limite));
    }

    @GetMapping("/previsao/comparacao-consumo")
    @Operation(
            summary = "Comparação de consumo de ingredientes",
            description = "Por ingrediente: consumo real de ontem, o que estava previsto para ontem "
                    + "(base: vendas de anteontem), a previsão para hoje e o percentual de proximidade "
                    + "entre previsto e real.")
    @ApiResponse(responseCode = "200", description = "Comparação de consumo calculada",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ComparacaoConsumoDto.class))))
    public ResponseEntity<List<ComparacaoConsumoDto>> comparacaoConsumo() {
        return ResponseEntity.status(200).body(previsaoService.comparacaoConsumo());
    }

    @GetMapping("/previsao/lista-compras")
    @Operation(
            summary = "Lista de compras",
            description = "Ingredientes a comprar separados por urgência: IMEDIATA (necessidade de hoje), "
                    + "DIA_SEGUINTE (compra para o dia seguinte) e SEMANAL (planejamento da semana).")
    @ApiResponse(responseCode = "200", description = "Lista de compras gerada",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ItemListaComprasDto.class))))
    public ResponseEntity<List<ItemListaComprasDto>> listaCompras() {
        return ResponseEntity.status(200).body(previsaoService.listaCompras());
    }

    // =========================================================================
    // Financeiro
    // =========================================================================

    @GetMapping("/financeiro/kpis")
    @Operation(
            summary = "KPIs financeiros",
            description = "Retorna vendas totais (pedidos ENTREGUE), despesas operacionais, lucro líquido e "
                    + "margem líquida (%) do período, com comparação ao período anterior de mesmo tamanho.")
    @ApiResponse(responseCode = "200", description = "KPIs do período calculados",
            content = @Content(schema = @Schema(implementation = FinanceiroKpisDto.class)))
    public ResponseEntity<FinanceiroKpisDto> kpis(
            @Parameter(description = "Data de início do período (yyyy-MM-dd)", example = "2026-12-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Data de fim do período (yyyy-MM-dd)", example = "2026-12-07")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.status(200).body(financeiroService.kpis(inicio, fim));
    }

    @GetMapping("/financeiro/metas")
    @Operation(
            summary = "Metas financeiras do mês",
            description = "Compara as metas de vendas, despesas e lucro (definidas no backend) com o "
                    + "realizado no mês informado, retornando o percentual de progresso de cada indicador.")
    @ApiResponse(responseCode = "200", description = "Comparação de metas calculada",
            content = @Content(schema = @Schema(implementation = MetaFinanceiraDto.class)))
    public ResponseEntity<MetaFinanceiraDto> metas(
            @Parameter(description = "Mês de referência (1–12)", example = "12")
            @RequestParam int mes,
            @Parameter(description = "Ano de referência (padrão: ano corrente)", example = "2026")
            @RequestParam(defaultValue = "0") int ano) {
        int anoEfetivo = ano > 0 ? ano : LocalDate.now().getYear();
        return ResponseEntity.status(200).body(financeiroService.metas(mes, anoEfetivo));
    }

    @GetMapping("/financeiro/desempenho-cardapio")
    @Operation(
            summary = "Desempenho do cardápio",
            description = "Retorna os pratos mais pedidos no período com quantidade, faturamento e "
                    + "percentual de contribuição no faturamento total.")
    @ApiResponse(responseCode = "200", description = "Desempenho do cardápio no período",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = DesempenhoCardapioItemDto.class))))
    public ResponseEntity<List<DesempenhoCardapioItemDto>> desempenhoCardapio(
            @Parameter(description = "Data de início do período (yyyy-MM-dd)", example = "2026-12-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Data de fim do período (yyyy-MM-dd)", example = "2026-12-07")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.status(200).body(financeiroService.desempenhoCardapio(inicio, fim));
    }

    @GetMapping("/financeiro/historico")
    @Operation(
            summary = "Histórico financeiro anual",
            description = "Retorna entradas (vendas) e saídas (despesas) mês a mês no ano, "
                    + "destacando os meses de maior e menor movimento.")
    @ApiResponse(responseCode = "200", description = "Histórico anual calculado",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = HistoricoMensalItemDto.class))))
    public ResponseEntity<List<HistoricoMensalItemDto>> historico(
            @Parameter(description = "Ano de referência (padrão: ano corrente)", example = "2026")
            @RequestParam(defaultValue = "0") int ano) {
        int anoEfetivo = ano > 0 ? ano : LocalDate.now().getYear();
        return ResponseEntity.status(200).body(financeiroService.historicoAnual(anoEfetivo));
    }

    @GetMapping("/financeiro/avaliacoes")
    @Operation(
            summary = "Avaliações dos clientes",
            description = "Retorna a nota média da comida e do atendimento e os comentários mais recentes. "
                    + "Dados fornecidos estaticamente pelo backend (sem tabela no banco).")
    @ApiResponse(responseCode = "200", description = "Avaliações dos clientes",
            content = @Content(schema = @Schema(implementation = AvaliacaoClienteDto.class)))
    public ResponseEntity<AvaliacaoClienteDto> avaliacoes() {
        return ResponseEntity.status(200).body(financeiroService.avaliacoes());
    }
}
