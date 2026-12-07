package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Desempenho de um prato no cardápio no período")
public class DesempenhoCardapioItemDto {

    @Schema(description = "ID do produto", example = "5")
    private final Long produtoId;

    @Schema(description = "Nome do prato", example = "Risoto de Cogumelos")
    private final String nome;

    @Schema(description = "Quantidade total pedida no período", example = "78")
    private final int quantidade;

    @Schema(description = "Faturamento total deste prato no período", example = "2184.00")
    private final double faturamento;

    @Schema(description = "Contribuição percentual no faturamento total do período", example = "14.16")
    private final double contribuicaoPercent;

    public DesempenhoCardapioItemDto(Long produtoId, String nome, int quantidade,
                                     double faturamento, double contribuicaoPercent) {
        this.produtoId = produtoId;
        this.nome = nome;
        this.quantidade = quantidade;
        this.faturamento = faturamento;
        this.contribuicaoPercent = contribuicaoPercent;
    }

    public Long getProdutoId() { return produtoId; }
    public String getNome() { return nome; }
    public int getQuantidade() { return quantidade; }
    public double getFaturamento() { return faturamento; }
    public double getContribuicaoPercent() { return contribuicaoPercent; }
}
