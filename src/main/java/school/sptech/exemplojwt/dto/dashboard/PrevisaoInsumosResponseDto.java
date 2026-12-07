package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Resposta da previsão de insumos com totalizador")
public class PrevisaoInsumosResponseDto {

    @Schema(description = "Lista de ingredientes com necessidade prevista")
    private final List<InsumoPrevistoDto> insumos;

    @Schema(description = "Peso total previsto (soma de todas as quantidades)", example = "87.3")
    private final double pesoTotalKg;

    public PrevisaoInsumosResponseDto(List<InsumoPrevistoDto> insumos, double pesoTotalKg) {
        this.insumos = insumos;
        this.pesoTotalKg = pesoTotalKg;
    }

    public List<InsumoPrevistoDto> getInsumos() {
        return insumos;
    }

    public double getPesoTotalKg() {
        return pesoTotalKg;
    }
}
