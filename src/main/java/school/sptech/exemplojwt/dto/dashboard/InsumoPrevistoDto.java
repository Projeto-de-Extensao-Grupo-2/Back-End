package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Necessidade prevista de um ingrediente")
public class InsumoPrevistoDto {

    @Schema(description = "ID do ingrediente", example = "3")
    private final Long ingredienteId;

    @Schema(description = "Nome do ingrediente", example = "Farinha de trigo")
    private final String nome;

    @Schema(description = "Unidade de medida", example = "kg")
    private final String unidadeMedida;

    @Schema(description = "Quantidade necessária prevista", example = "12.5")
    private final double quantidadeNecessaria;

    @Schema(description = "Variação percentual em relação à referência anterior (positivo = mais, negativo = menos)", example = "8.70")
    private final double variacaoPercent;

    public InsumoPrevistoDto(Long ingredienteId, String nome, String unidadeMedida,
                             double quantidadeNecessaria, double variacaoPercent) {
        this.ingredienteId = ingredienteId;
        this.nome = nome;
        this.unidadeMedida = unidadeMedida;
        this.quantidadeNecessaria = quantidadeNecessaria;
        this.variacaoPercent = variacaoPercent;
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

    public double getQuantidadeNecessaria() {
        return quantidadeNecessaria;
    }

    public double getVariacaoPercent() {
        return variacaoPercent;
    }
}
