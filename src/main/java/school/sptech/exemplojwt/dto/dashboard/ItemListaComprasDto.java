package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Item da lista de compras com urgência de reposição")
public class ItemListaComprasDto {

    @Schema(description = "ID do ingrediente", example = "7")
    private final Long ingredienteId;

    @Schema(description = "Nome do ingrediente", example = "Azeite")
    private final String nome;

    @Schema(description = "Unidade de medida", example = "litro")
    private final String unidadeMedida;

    @Schema(description = "Quantidade necessária hoje (reposição imediata)", example = "5.0")
    private final double necessidadeHoje;

    @Schema(description = "Quantidade necessária para amanhã (compra para o dia seguinte)", example = "5.5")
    private final double necessidadeAmanha;

    @Schema(description = "Quantidade necessária para os próximos 7 dias (planejamento da semana)", example = "36.0")
    private final double necessidade7Dias;

    @Schema(description = "Urgência da reposição: IMEDIATA, DIA_SEGUINTE ou SEMANAL", example = "IMEDIATA")
    private final String urgencia;

    public ItemListaComprasDto(Long ingredienteId, String nome, String unidadeMedida,
                               double necessidadeHoje, double necessidadeAmanha,
                               double necessidade7Dias, String urgencia) {
        this.ingredienteId = ingredienteId;
        this.nome = nome;
        this.unidadeMedida = unidadeMedida;
        this.necessidadeHoje = necessidadeHoje;
        this.necessidadeAmanha = necessidadeAmanha;
        this.necessidade7Dias = necessidade7Dias;
        this.urgencia = urgencia;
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

    public double getNecessidadeHoje() {
        return necessidadeHoje;
    }

    public double getNecessidadeAmanha() {
        return necessidadeAmanha;
    }

    public double getNecessidade7Dias() {
        return necessidade7Dias;
    }

    public String getUrgencia() {
        return urgencia;
    }
}
