package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Previsão de pratos vendidos no dia")
public class PrevisaoPratosVendidosDto {

    @Schema(description = "Total de pratos vendidos hoje (pedidos ENTREGUE)", example = "42")
    private final int totalHoje;

    @Schema(description = "Média de pratos no mesmo dia da semana nas últimas semanas", example = "38.5")
    private final double mediaMesmoDiaSemana;

    @Schema(description = "Variação percentual em relação à média (positivo = acima, negativo = abaixo)", example = "9.09")
    private final double variacaoPercent;

    public PrevisaoPratosVendidosDto(int totalHoje, double mediaMesmoDiaSemana, double variacaoPercent) {
        this.totalHoje = totalHoje;
        this.mediaMesmoDiaSemana = mediaMesmoDiaSemana;
        this.variacaoPercent = variacaoPercent;
    }

    public int getTotalHoje() {
        return totalHoje;
    }

    public double getMediaMesmoDiaSemana() {
        return mediaMesmoDiaSemana;
    }

    public double getVariacaoPercent() {
        return variacaoPercent;
    }
}
