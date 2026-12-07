package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ranking de um prato com comparação de vendas")
public class PratoMaisVendidoDto {

    @Schema(description = "ID do produto", example = "5")
    private final Long produtoId;

    @Schema(description = "Nome do prato", example = "Frango Grelhado")
    private final String nome;

    @Schema(description = "Quantidade vendida na data consultada", example = "15")
    private final int quantidadeHoje;

    @Schema(description = "Quantidade vendida no mesmo dia da semana anterior", example = "12")
    private final int quantidadeSemanaAnterior;

    @Schema(description = "Variação percentual de crescimento em relação à semana anterior", example = "25.0")
    private final double crescimentoPercent;

    public PratoMaisVendidoDto(Long produtoId, String nome, int quantidadeHoje,
                               int quantidadeSemanaAnterior, double crescimentoPercent) {
        this.produtoId = produtoId;
        this.nome = nome;
        this.quantidadeHoje = quantidadeHoje;
        this.quantidadeSemanaAnterior = quantidadeSemanaAnterior;
        this.crescimentoPercent = crescimentoPercent;
    }

    public Long getProdutoId() {
        return produtoId;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidadeHoje() {
        return quantidadeHoje;
    }

    public int getQuantidadeSemanaAnterior() {
        return quantidadeSemanaAnterior;
    }

    public double getCrescimentoPercent() {
        return crescimentoPercent;
    }
}
