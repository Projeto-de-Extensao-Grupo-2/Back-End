package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Indicadores financeiros (KPIs) do período")
public class FinanceiroKpisDto {

    @Schema(description = "Total de vendas do período (pedidos ENTREGUE)", example = "15420.50")
    private final double vendasTotais;

    @Schema(description = "Despesas operacionais estimadas do período", example = "6168.20")
    private final double despesasOperacionais;

    @Schema(description = "Lucro líquido (vendas - despesas)", example = "9252.30")
    private final double lucroLiquido;

    @Schema(description = "Margem líquida percentual (lucro / vendas × 100)", example = "59.99")
    private final double margemLiquidaPercent;

    @Schema(description = "Variação das vendas em relação ao período anterior (%)", example = "12.5")
    private final double variacaoVendasPercent;

    @Schema(description = "Total de vendas do período anterior para comparação", example = "13707.11")
    private final double vendasPeriodoAnterior;

    public FinanceiroKpisDto(double vendasTotais, double despesasOperacionais, double lucroLiquido,
                             double margemLiquidaPercent, double variacaoVendasPercent,
                             double vendasPeriodoAnterior) {
        this.vendasTotais = vendasTotais;
        this.despesasOperacionais = despesasOperacionais;
        this.lucroLiquido = lucroLiquido;
        this.margemLiquidaPercent = margemLiquidaPercent;
        this.variacaoVendasPercent = variacaoVendasPercent;
        this.vendasPeriodoAnterior = vendasPeriodoAnterior;
    }

    public double getVendasTotais() {
        return vendasTotais;
    }

    public double getDespesasOperacionais() {
        return despesasOperacionais;
    }

    public double getLucroLiquido() {
        return lucroLiquido;
    }

    public double getMargemLiquidaPercent() {
        return margemLiquidaPercent;
    }

    public double getVariacaoVendasPercent() {
        return variacaoVendasPercent;
    }

    public double getVendasPeriodoAnterior() {
        return vendasPeriodoAnterior;
    }
}
