package school.sptech.exemplojwt.service;

import org.springframework.stereotype.Service;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.dto.dashboard.*;
import school.sptech.exemplojwt.entity.FichaTecnica;
import school.sptech.exemplojwt.entity.ItemPedido;
import school.sptech.exemplojwt.entity.Ingrediente;
import school.sptech.exemplojwt.repository.FichaTecnicaRepository;
import school.sptech.exemplojwt.repository.ItemPedidoRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DashboardPrevisaoService {

    // Número de semanas anteriores usadas para calcular a média do mesmo dia da semana
    private static final int SEMANAS_HISTORICO = 4;

    private final ItemPedidoRepository itemPedidoRepository;
    private final FichaTecnicaRepository fichaTecnicaRepository;

    public DashboardPrevisaoService(ItemPedidoRepository itemPedidoRepository,
                                    FichaTecnicaRepository fichaTecnicaRepository) {
        this.itemPedidoRepository = itemPedidoRepository;
        this.fichaTecnicaRepository = fichaTecnicaRepository;
    }

    // -------------------------------------------------------------------------
    // Pratos vendidos hoje
    // -------------------------------------------------------------------------

    public PrevisaoPratosVendidosDto pratosVendidosHoje() {
        LocalDate hoje = LocalDate.now();
        int totalHoje = somarQuantidadesDia(hoje);

        double soma = 0;
        int semanasCom = 0;
        for (int i = 1; i <= SEMANAS_HISTORICO; i++) {
            LocalDate mesmoDia = hoje.minusWeeks(i);
            int qtd = somarQuantidadesDia(mesmoDia);
            if (qtd > 0) {
                soma += qtd;
                semanasCom++;
            }
        }

        double media = semanasCom > 0 ? soma / semanasCom : 0.0;
        double variacao = calcularVariacaoPercent(media, totalHoje);

        return new PrevisaoPratosVendidosDto(totalHoje, arredondar(media), arredondar(variacao));
    }

    // -------------------------------------------------------------------------
    // Insumos para amanhã
    // -------------------------------------------------------------------------

    public PrevisaoInsumosResponseDto insumosParaAmanha() {
        LocalDate hoje = LocalDate.now();
        LocalDate ontem = hoje.minusDays(1);

        Map<Long, Double> necessidadeHoje = calcularNecessidadeIngredientes(hoje);
        Map<Long, Double> necessidadeOntem = calcularNecessidadeIngredientes(ontem);

        List<InsumoPrevistoDto> insumos = new ArrayList<>();
        double pesoTotal = 0;

        for (Map.Entry<Long, Double> entry : necessidadeHoje.entrySet()) {
            Long ingredienteId = entry.getKey();
            double qtdNecessaria = entry.getValue();
            double qtdReferencia = necessidadeOntem.getOrDefault(ingredienteId, 0.0);
            double variacao = calcularVariacaoPercent(qtdReferencia, qtdNecessaria);

            String nome = buscarNomeIngrediente(ingredienteId);
            String unidade = buscarUnidadeIngrediente(ingredienteId);

            insumos.add(new InsumoPrevistoDto(ingredienteId, nome, unidade,
                    arredondar(qtdNecessaria), arredondar(variacao)));
            pesoTotal += qtdNecessaria;
        }

        insumos.sort(Comparator.comparing(InsumoPrevistoDto::getNome));
        return new PrevisaoInsumosResponseDto(insumos, arredondar(pesoTotal));
    }

    // -------------------------------------------------------------------------
    // Insumos para 7 dias
    // -------------------------------------------------------------------------

    public PrevisaoInsumosResponseDto insumosParaSeteDias() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioSemanaAtual = hoje.minusDays(6);
        LocalDate inicioSemanaAnterior = inicioSemanaAtual.minusDays(7);

        Map<Long, Double> necessidadeSemanaAtual = calcularNecessidadeIntervalo(inicioSemanaAtual, hoje);
        Map<Long, Double> necessidadeSemanaAnterior = calcularNecessidadeIntervalo(inicioSemanaAnterior,
                inicioSemanaAtual.minusDays(1));

        List<InsumoPrevistoDto> insumos = new ArrayList<>();
        double pesoTotal = 0;

        for (Map.Entry<Long, Double> entry : necessidadeSemanaAtual.entrySet()) {
            Long ingredienteId = entry.getKey();
            double qtdAtual = entry.getValue();
            double qtdAnterior = necessidadeSemanaAnterior.getOrDefault(ingredienteId, 0.0);
            double variacao = calcularVariacaoPercent(qtdAnterior, qtdAtual);

            String nome = buscarNomeIngrediente(ingredienteId);
            String unidade = buscarUnidadeIngrediente(ingredienteId);

            insumos.add(new InsumoPrevistoDto(ingredienteId, nome, unidade,
                    arredondar(qtdAtual), arredondar(variacao)));
            pesoTotal += qtdAtual;
        }

        insumos.sort(Comparator.comparing(InsumoPrevistoDto::getNome));
        return new PrevisaoInsumosResponseDto(insumos, arredondar(pesoTotal));
    }

    // -------------------------------------------------------------------------
    // Pratos mais vendidos
    // -------------------------------------------------------------------------

    public List<PratoMaisVendidoDto> pratosMaisVendidos(LocalDate data, int limite) {
        LocalDate dataBase = data != null ? data : LocalDate.now();
        LocalDate semanaAnterior = dataBase.minusWeeks(1);

        Map<Long, int[]> porProduto = new LinkedHashMap<>();
        // indice 0 = hoje, 1 = semana anterior
        // acumulamos com array [qtdHoje, qtdSemanaAnterior]

        List<ItemPedido> itensHoje = buscarItensDia(dataBase);
        for (ItemPedido ip : itensHoje) {
            Long prodId = ip.getProduto().getId();
            porProduto.computeIfAbsent(prodId, k -> new int[]{0, 0})[0] += ip.getQuantidade();
        }

        List<ItemPedido> itensSemanaAnterior = buscarItensDia(semanaAnterior);
        for (ItemPedido ip : itensSemanaAnterior) {
            Long prodId = ip.getProduto().getId();
            porProduto.computeIfAbsent(prodId, k -> new int[]{0, 0})[1] += ip.getQuantidade();
        }

        List<PratoMaisVendidoDto> resultado = new ArrayList<>();
        for (Map.Entry<Long, int[]> entry : porProduto.entrySet()) {
            Long prodId = entry.getKey();
            int[] qtds = entry.getValue();

            String nome = itensHoje.stream()
                    .filter(ip -> ip.getProduto().getId().equals(prodId))
                    .map(ip -> ip.getProduto().getNome())
                    .findFirst()
                    .orElseGet(() -> itensSemanaAnterior.stream()
                            .filter(ip -> ip.getProduto().getId().equals(prodId))
                            .map(ip -> ip.getProduto().getNome())
                            .findFirst()
                            .orElse("Desconhecido"));

            double crescimento = calcularVariacaoPercent(qtds[1], qtds[0]);
            resultado.add(new PratoMaisVendidoDto(prodId, nome, qtds[0], qtds[1], arredondar(crescimento)));
        }

        resultado.sort(Comparator.comparingInt(PratoMaisVendidoDto::getQuantidadeHoje).reversed());

        int limiteEfetivo = limite > 0 ? limite : resultado.size();
        return resultado.stream().limit(limiteEfetivo).toList();
    }

    // -------------------------------------------------------------------------
    // Comparação de consumo
    // -------------------------------------------------------------------------

    public List<ComparacaoConsumoDto> comparacaoConsumo() {
        LocalDate hoje = LocalDate.now();
        LocalDate ontem = hoje.minusDays(1);
        LocalDate anteontem = hoje.minusDays(2);

        Map<Long, Double> realOntem = calcularNecessidadeIngredientes(ontem);
        Map<Long, Double> previstoParagOntem = calcularNecessidadeIngredientes(anteontem);
        Map<Long, Double> previsaoParaHoje = calcularNecessidadeIngredientes(ontem);

        // Todos os ingredientes que aparecem em qualquer um dos três dias
        Set<Long> todosIngredientes = new LinkedHashSet<>();
        todosIngredientes.addAll(realOntem.keySet());
        todosIngredientes.addAll(previstoParagOntem.keySet());

        List<ComparacaoConsumoDto> resultado = new ArrayList<>();

        for (Long ingredienteId : todosIngredientes) {
            double real = realOntem.getOrDefault(ingredienteId, 0.0);
            double previsto = previstoParagOntem.getOrDefault(ingredienteId, 0.0);
            double previsao = previsaoParaHoje.getOrDefault(ingredienteId, 0.0);

            double proximidade = calcularProximidadePercent(previsto, real);

            String nome = buscarNomeIngrediente(ingredienteId);
            String unidade = buscarUnidadeIngrediente(ingredienteId);

            resultado.add(new ComparacaoConsumoDto(
                    ingredienteId, nome, unidade,
                    arredondar(real), arredondar(previsto),
                    arredondar(previsao), arredondar(proximidade)));
        }

        resultado.sort(Comparator.comparing(ComparacaoConsumoDto::getNome));
        return resultado;
    }

    // -------------------------------------------------------------------------
    // Lista de compras
    // -------------------------------------------------------------------------

    public List<ItemListaComprasDto> listaCompras() {
        LocalDate hoje = LocalDate.now();
        LocalDate ontem = hoje.minusDays(1);
        LocalDate seteDiasAtras = hoje.minusDays(6);

        Map<Long, Double> necessidadeHoje = calcularNecessidadeIngredientes(ontem); // base: vendas de ontem
        Map<Long, Double> necessidadeAmanha = necessidadeHoje; // mesma base
        Map<Long, Double> necessidade7Dias = calcularNecessidadeIntervalo(seteDiasAtras, hoje.minusDays(1));

        Set<Long> todosIngredientes = new LinkedHashSet<>();
        todosIngredientes.addAll(necessidadeHoje.keySet());
        todosIngredientes.addAll(necessidade7Dias.keySet());

        List<ItemListaComprasDto> resultado = new ArrayList<>();

        for (Long ingredienteId : todosIngredientes) {
            double qHoje = necessidadeHoje.getOrDefault(ingredienteId, 0.0);
            double qAmanha = necessidadeAmanha.getOrDefault(ingredienteId, 0.0);
            double q7Dias = necessidade7Dias.getOrDefault(ingredienteId, 0.0);

            String urgencia = determinarUrgencia(qHoje);
            String nome = buscarNomeIngrediente(ingredienteId);
            String unidade = buscarUnidadeIngrediente(ingredienteId);

            resultado.add(new ItemListaComprasDto(
                    ingredienteId, nome, unidade,
                    arredondar(qHoje), arredondar(qAmanha),
                    arredondar(q7Dias), urgencia));
        }

        // Ordena por urgência: IMEDIATA > DIA_SEGUINTE > SEMANAL, depois por nome
        resultado.sort(Comparator
                .comparingInt((ItemListaComprasDto i) -> urgenciaOrdem(i.getUrgencia()))
                .thenComparing(ItemListaComprasDto::getNome));

        return resultado;
    }

    // -------------------------------------------------------------------------
    // Métodos auxiliares
    // -------------------------------------------------------------------------

    public int somarQuantidadesDia(LocalDate dia) {
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fim = dia.plusDays(1).atStartOfDay();
        List<ItemPedido> itens = itemPedidoRepository.findByStatusPedidoAndPeriodo(
                StatusPedido.ENTREGUE, inicio, fim);
        return itens.stream().mapToInt(ItemPedido::getQuantidade).sum();
    }

    public List<ItemPedido> buscarItensDia(LocalDate dia) {
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fim = dia.plusDays(1).atStartOfDay();
        return itemPedidoRepository.findByStatusPedidoAndPeriodo(StatusPedido.ENTREGUE, inicio, fim);
    }

    public Map<Long, Double> calcularNecessidadeIngredientes(LocalDate dia) {
        List<ItemPedido> itens = buscarItensDia(dia);
        return calcularNecessidadePorIngrediente(itens);
    }

    public Map<Long, Double> calcularNecessidadeIntervalo(LocalDate inicio, LocalDate fim) {
        LocalDateTime dtInicio = inicio.atStartOfDay();
        LocalDateTime dtFim = fim.plusDays(1).atStartOfDay();
        List<ItemPedido> itens = itemPedidoRepository.findByStatusPedidoAndPeriodo(
                StatusPedido.ENTREGUE, dtInicio, dtFim);
        return calcularNecessidadePorIngrediente(itens);
    }

    public Map<Long, Double> calcularNecessidadePorIngrediente(List<ItemPedido> itens) {
        Map<Long, Double> necessidade = new LinkedHashMap<>();

        for (ItemPedido ip : itens) {
            Long produtoId = ip.getProduto().getId();
            List<FichaTecnica> fichas = fichaTecnicaRepository.findByProdutoId(produtoId);

            for (FichaTecnica ficha : fichas) {
                Long ingredienteId = ficha.getIngrediente().getId();
                double qtd = ficha.getQuantidade_usada() * ip.getQuantidade();
                necessidade.merge(ingredienteId, qtd, Double::sum);
            }
        }

        return necessidade;
    }

    private String buscarNomeIngrediente(Long ingredienteId) {
        List<FichaTecnica> fichas = fichaTecnicaRepository.findAll();
        return fichas.stream()
                .filter(f -> f.getIngrediente().getId().equals(ingredienteId))
                .map(f -> f.getIngrediente().getNome())
                .findFirst()
                .orElse("Ingrediente " + ingredienteId);
    }

    private String buscarUnidadeIngrediente(Long ingredienteId) {
        List<FichaTecnica> fichas = fichaTecnicaRepository.findAll();
        return fichas.stream()
                .filter(f -> f.getIngrediente().getId().equals(ingredienteId))
                .map(f -> f.getIngrediente().getUnidade_medida())
                .findFirst()
                .orElse("-");
    }

    public double calcularVariacaoPercent(double referencia, double atual) {
        if (referencia == 0) {
            return atual > 0 ? 100.0 : 0.0;
        }
        return ((atual - referencia) / referencia) * 100.0;
    }

    public double calcularProximidadePercent(double previsto, double real) {
        if (previsto == 0 && real == 0) return 100.0;
        if (previsto == 0) return 0.0;
        double diferenca = Math.abs(previsto - real);
        double proximidade = (1.0 - (diferenca / previsto)) * 100.0;
        return Math.max(0.0, proximidade);
    }

    private String determinarUrgencia(double necessidadeHoje) {
        if (necessidadeHoje > 10.0) return "IMEDIATA";
        if (necessidadeHoje > 3.0) return "DIA_SEGUINTE";
        return "SEMANAL";
    }

    private int urgenciaOrdem(String urgencia) {
        return switch (urgencia) {
            case "IMEDIATA" -> 0;
            case "DIA_SEGUINTE" -> 1;
            default -> 2;
        };
    }

    private double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
