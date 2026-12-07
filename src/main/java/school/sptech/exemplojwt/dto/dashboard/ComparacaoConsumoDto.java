package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Comparação entre consumo real e previsto de um ingrediente")
public class ComparacaoConsumoDto {

    @Schema(description = "ID do ingrediente", example = "3")
    private final Long ingredienteId;

    @Schema(description = "Nome do ingrediente", example = "Sal")
    private final String nome;

    @Schema(description = "Unidade de medida", example = "kg")
    private final String unidadeMedida;

    @Schema(description = "Consumo real de ontem (pratos vendidos ontem × ficha técnica)", example = "8.5")
    private final double consumoRealOntem;

    @Schema(description = "O que estava previsto para ontem (base: vendas de anteontem × ficha técnica)", example = "9.0")
    private final double previstoParagOntem;

    @Schema(description = "Previsão para hoje (base: vendas de ontem × ficha técnica)", example = "8.5")
    private final double previsaoParaHoje;

    @Schema(description = "% de proximidade entre previsto e real de ontem (100 = perfeito, 0 = muito distante)", example = "94.44")
    private final double proximidadePercent;

    public ComparacaoConsumoDto(Long ingredienteId, String nome, String unidadeMedida,
                                double consumoRealOntem, double previstoParagOntem,
                                double previsaoParaHoje, double proximidadePercent) {
        this.ingredienteId = ingredienteId;
        this.nome = nome;
        this.unidadeMedida = unidadeMedida;
        this.consumoRealOntem = consumoRealOntem;
        this.previstoParagOntem = previstoParagOntem;
        this.previsaoParaHoje = previsaoParaHoje;
        this.proximidadePercent = proximidadePercent;
    }

    public Long getIngredienteId() {
        return ingredienteId;
    }

    public String getNome() {
        return nome;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public double getConsumoRealOntem() {
        return consumoRealOntem;
    }

    public double getPrevistoParagOntem() {
        return previstoParagOntem;
    }

    public double getPrevisaoParaHoje() {
        return previsaoParaHoje;
    }

    public double getProximidadePercent() {
        return proximidadePercent;
    }
}
