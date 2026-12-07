package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumo financeiro de um mês do histórico anual")
public class HistoricoMensalItemDto {

    @Schema(description = "Número do mês (1 a 12)", example = "3")
    private final int mes;

    @Schema(description = "Nome do mês", example = "Março")
    private final String nomeMes;

    @Schema(description = "Total de entradas (vendas) do mês", example = "15420.50")
    private final double entradas;

    @Schema(description = "Total de saídas (despesas) do mês", example = "6168.20")
    private final double saidas;

    @Schema(description = "true se este é o mês de maior movimento de vendas no ano", example = "false")
    private final boolean maiorMovimento;

    @Schema(description = "true se este é o mês de menor movimento de vendas no ano", example = "false")
    private final boolean menorMovimento;

    public HistoricoMensalItemDto(int mes, String nomeMes, double entradas, double saidas,
                                  boolean maiorMovimento, boolean menorMovimento) {
        this.mes = mes;
        this.nomeMes = nomeMes;
        this.entradas = entradas;
        this.saidas = saidas;
        this.maiorMovimento = maiorMovimento;
        this.menorMovimento = menorMovimento;
    }

    public int getMes() { return mes; }
    public String getNomeMes() { return nomeMes; }
    public double getEntradas() { return entradas; }
    public double getSaidas() { return saidas; }
    public boolean isMaiorMovimento() { return maiorMovimento; }
    public boolean isMenorMovimento() { return menorMovimento; }
}
