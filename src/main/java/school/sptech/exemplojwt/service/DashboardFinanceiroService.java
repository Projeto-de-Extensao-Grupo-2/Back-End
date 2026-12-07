package school.sptech.exemplojwt.service;

import org.springframework.stereotype.Service;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.dto.dashboard.*;
import school.sptech.exemplojwt.entity.ItemPedido;
import school.sptech.exemplojwt.repository.ItemPedidoRepository;
import school.sptech.exemplojwt.repository.PedidoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;
@Service
public class DashboardFinanceiroService {

    // Percentual fixo de despesas operacionais sobre a receita (definido no backend conforme spec)
    public static final double PERCENTUAL_DESPESAS = 0.40;

    // Metas mensais fixas definidas no backend (conforme spec da planilha)
    public static final double META_VENDAS_MENSAL = 20_000.00;
    public static final double META_DESPESAS_MENSAL = 8_000.00;
    public static final double META_LUCRO_MENSAL = 12_000.00;

    // Avaliações mock (conforme spec: "dados fornecidos pelo backend, não há tabela no banco")
    private static final double NOTA_COMIDA = 4.3;
    private static final double NOTA_ATENDIMENTO = 4.7;
    private static final List<String> COMENTARIOS = List.of(
            "Comida excelente e atendimento rápido!",
            "Prato bem temperado, voltarei com certeza.",
            "Ambiente agradável, mas demora um pouco no pico.",
            "Melhor frango grelhado da região!",
            "Atendente muito simpática e prestativa."
    );

    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoRepository pedidoRepository;

    public DashboardFinanceiroService(ItemPedidoRepository itemPedidoRepository,
                                      PedidoRepository pedidoRepository) {
        this.itemPedidoRepository = itemPedidoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    // -------------------------------------------------------------------------
    // KPIs financeiros
    // -------------------------------------------------------------------------

    public FinanceiroKpisDto kpis(LocalDate inicio, LocalDate fim) {
        LocalDateTime dtInicio = inicio.atStartOfDay();
        LocalDateTime dtFim = fim.plusDays(1).atStartOfDay();

        double vendas = calcularVendas(dtInicio, dtFim);
        double despesas = vendas * PERCENTUAL_DESPESAS;
        double lucro = vendas - despesas;
        double margemPercent = vendas > 0 ? (lucro / vendas) * 100.0 : 0.0;

        // Período anterior com mesmo número de dias
        long dias = fim.toEpochDay() - inicio.toEpochDay() + 1;
        LocalDate inicioAnterior = inicio.minusDays(dias);
        LocalDate fimAnterior = fim.minusDays(dias);
        double vendasAnterior = calcularVendas(inicioAnterior.atStartOfDay(), fimAnterior.plusDays(1).atStartOfDay());

        double variacaoVendas = calcularVariacaoPercent(vendasAnterior, vendas);

        return new FinanceiroKpisDto(
                arredondar(vendas),
                arredondar(despesas),
                arredondar(lucro),
                arredondar(margemPercent),
                arredondar(variacaoVendas),
                arredondar(vendasAnterior));
    }

    // -------------------------------------------------------------------------
    // Metas
    // -------------------------------------------------------------------------

    public MetaFinanceiraDto metas(int mes, int ano) {
        LocalDate inicio = LocalDate.of(ano, mes, 1);
        LocalDate fim = inicio.withDayOfMonth(inicio.lengthOfMonth());

        double vendas = calcularVendas(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
        double despesas = vendas * PERCENTUAL_DESPESAS;
        double lucro = vendas - despesas;

        double progVendas = META_VENDAS_MENSAL > 0 ? (vendas / META_VENDAS_MENSAL) * 100.0 : 0.0;
        double progDespesas = META_DESPESAS_MENSAL > 0 ? (despesas / META_DESPESAS_MENSAL) * 100.0 : 0.0;
        double progLucro = META_LUCRO_MENSAL > 0 ? (lucro / META_LUCRO_MENSAL) * 100.0 : 0.0;

        boolean dentroDoEsperado = progVendas >= 80.0 && progDespesas <= 100.0 && progLucro >= 80.0;

        return new MetaFinanceiraDto(
                META_VENDAS_MENSAL, arredondar(vendas), arredondar(progVendas),
                META_DESPESAS_MENSAL, arredondar(despesas), arredondar(progDespesas),
                META_LUCRO_MENSAL, arredondar(lucro), arredondar(progLucro),
                dentroDoEsperado);
    }

    // -------------------------------------------------------------------------
    // Desempenho do cardápio
    // -------------------------------------------------------------------------

    public List<DesempenhoCardapioItemDto> desempenhoCardapio(LocalDate inicio, LocalDate fim) {
        LocalDateTime dtInicio = inicio.atStartOfDay();
        LocalDateTime dtFim = fim.plusDays(1).atStartOfDay();

        List<ItemPedido> itens = itemPedidoRepository.findByStatusPedidoAndPeriodo(
                StatusPedido.ENTREGUE, dtInicio, dtFim);

        Map<Long, int[]> porProduto = new LinkedHashMap<>(); // [quantidade, faturamento*100]
        Map<Long, String> nomes = new LinkedHashMap<>();

        for (ItemPedido ip : itens) {
            Long prodId = ip.getProduto().getId();
            nomes.put(prodId, ip.getProduto().getNome());
            porProduto.computeIfAbsent(prodId, k -> new int[]{0, 0});
            porProduto.get(prodId)[0] += ip.getQuantidade();
            porProduto.get(prodId)[1] += (int) Math.round(ip.getPreco_unitario() * ip.getQuantidade() * 100);
        }

        double faturamentoTotal = porProduto.values().stream()
                .mapToDouble(v -> v[1] / 100.0)
                .sum();

        List<DesempenhoCardapioItemDto> resultado = new ArrayList<>();
        for (Map.Entry<Long, int[]> entry : porProduto.entrySet()) {
            Long prodId = entry.getKey();
            int qtd = entry.getValue()[0];
            double fat = entry.getValue()[1] / 100.0;
            double contrib = faturamentoTotal > 0 ? (fat / faturamentoTotal) * 100.0 : 0.0;
            resultado.add(new DesempenhoCardapioItemDto(prodId, nomes.get(prodId), qtd,
                    arredondar(fat), arredondar(contrib)));
        }

        resultado.sort(Comparator.comparingInt(DesempenhoCardapioItemDto::getQuantidade).reversed());
        return resultado;
    }

    // -------------------------------------------------------------------------
    // Histórico anual
    // -------------------------------------------------------------------------

    public List<HistoricoMensalItemDto> historicoAnual(int ano) {
        List<double[]> entradasPorMes = new ArrayList<>();
        for (int mes = 1; mes <= 12; mes++) {
            LocalDate inicio = LocalDate.of(ano, mes, 1);
            LocalDate fim = inicio.withDayOfMonth(inicio.lengthOfMonth());
            double vendas = calcularVendas(inicio.atStartOfDay(), fim.plusDays(1).atStartOfDay());
            entradasPorMes.add(new double[]{mes, vendas});
        }

        double maxVendas = entradasPorMes.stream().mapToDouble(e -> e[1]).max().orElse(0);
        double minVendas = entradasPorMes.stream().mapToDouble(e -> e[1]).min().orElse(0);

        List<HistoricoMensalItemDto> resultado = new ArrayList<>();
        for (double[] par : entradasPorMes) {
            int mes = (int) par[0];
            double vendas = par[1];
            double despesas = vendas * PERCENTUAL_DESPESAS;
            String nomeMes = Month.of(mes).getDisplayName(TextStyle.FULL, Locale.of("pt", "BR"));
            // Capitaliza a primeira letra
            nomeMes = nomeMes.substring(0, 1).toUpperCase() + nomeMes.substring(1);

            boolean maior = vendas == maxVendas && maxVendas > 0;
            boolean menor = vendas == minVendas && maxVendas > 0 && vendas < maxVendas;

            resultado.add(new HistoricoMensalItemDto(mes, nomeMes, arredondar(vendas),
                    arredondar(despesas), maior, menor));
        }

        return resultado;
    }

    // -------------------------------------------------------------------------
    // Avaliações (mock)
    // -------------------------------------------------------------------------

    public AvaliacaoClienteDto avaliacoes() {
        return new AvaliacaoClienteDto(NOTA_COMIDA, NOTA_ATENDIMENTO, COMENTARIOS);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public double calcularVendas(LocalDateTime inicio, LocalDateTime fim) {
        List<ItemPedido> itens = itemPedidoRepository.findByStatusPedidoAndPeriodo(
                StatusPedido.ENTREGUE, inicio, fim);
        return itens.stream()
                .mapToDouble(ip -> ip.getPreco_unitario() * ip.getQuantidade())
                .sum();
    }

    public double calcularVariacaoPercent(double referencia, double atual) {
        if (referencia == 0) {
            return atual > 0 ? 100.0 : 0.0;
        }
        return ((atual - referencia) / referencia) * 100.0;
    }

    private double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
