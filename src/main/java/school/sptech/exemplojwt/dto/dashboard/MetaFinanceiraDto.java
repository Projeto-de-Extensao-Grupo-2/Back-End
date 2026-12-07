package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Comparação entre meta e realizado do mês")
public class MetaFinanceiraDto {

    @Schema(description = "Meta de vendas do mês", example = "20000.00")
    private final double metaVendas;

    @Schema(description = "Vendas realizadas no mês", example = "15420.50")
    private final double vendasRealizadas;

    @Schema(description = "Progresso das vendas em relação à meta (%)", example = "77.10")
    private final double progressoVendasPercent;

    @Schema(description = "Meta de despesas do mês", example = "8000.00")
    private final double metaDespesas;

    @Schema(description = "Despesas realizadas no mês", example = "6168.20")
    private final double despesasRealizadas;

    @Schema(description = "Progresso das despesas em relação à meta (%)", example = "77.10")
    private final double progressoDespesasPercent;

    @Schema(description = "Meta de lucro do mês", example = "12000.00")
    private final double metaLucro;

    @Schema(description = "Lucro realizado no mês", example = "9252.30")
    private final double lucroRealizado;

    @Schema(description = "Progresso do lucro em relação à meta (%)", example = "77.10")
    private final double progressoLucroPercent;

    @Schema(description = "true = todos os indicadores estão dentro do esperado", example = "false")
    private final boolean dentroDoEsperado;

    public MetaFinanceiraDto(double metaVendas, double vendasRealizadas, double progressoVendasPercent,
                             double metaDespesas, double despesasRealizadas, double progressoDespesasPercent,
                             double metaLucro, double lucroRealizado, double progressoLucroPercent,
                             boolean dentroDoEsperado) {
        this.metaVendas = metaVendas;
        this.vendasRealizadas = vendasRealizadas;
        this.progressoVendasPercent = progressoVendasPercent;
        this.metaDespesas = metaDespesas;
        this.despesasRealizadas = despesasRealizadas;
        this.progressoDespesasPercent = progressoDespesasPercent;
        this.metaLucro = metaLucro;
        this.lucroRealizado = lucroRealizado;
        this.progressoLucroPercent = progressoLucroPercent;
        this.dentroDoEsperado = dentroDoEsperado;
    }

    public double getMetaVendas() { return metaVendas; }
    public double getVendasRealizadas() { return vendasRealizadas; }
    public double getProgressoVendasPercent() { return progressoVendasPercent; }
    public double getMetaDespesas() { return metaDespesas; }
    public double getDespesasRealizadas() { return despesasRealizadas; }
    public double getProgressoDespesasPercent() { return progressoDespesasPercent; }
    public double getMetaLucro() { return metaLucro; }
    public double getLucroRealizado() { return lucroRealizado; }
    public double getProgressoLucroPercent() { return progressoLucroPercent; }
    public boolean isDentroDoEsperado() { return dentroDoEsperado; }
}
