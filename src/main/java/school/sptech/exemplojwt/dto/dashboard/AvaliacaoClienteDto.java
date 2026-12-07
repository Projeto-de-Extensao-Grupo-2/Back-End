package school.sptech.exemplojwt.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Avaliações dos clientes sobre comida e atendimento")
public class AvaliacaoClienteDto {

    @Schema(description = "Nota média da comida (0.0 a 5.0)", example = "4.3")
    private final double notaMediaComida;

    @Schema(description = "Nota média do atendimento (0.0 a 5.0)", example = "4.7")
    private final double notaMediaAtendimento;

    @Schema(description = "Comentários mais recentes dos clientes")
    private final List<String> comentariosRecentes;

    public AvaliacaoClienteDto(double notaMediaComida, double notaMediaAtendimento,
                               List<String> comentariosRecentes) {
        this.notaMediaComida = notaMediaComida;
        this.notaMediaAtendimento = notaMediaAtendimento;
        this.comentariosRecentes = comentariosRecentes;
    }

    public double getNotaMediaComida() { return notaMediaComida; }
    public double getNotaMediaAtendimento() { return notaMediaAtendimento; }
    public List<String> getComentariosRecentes() { return comentariosRecentes; }
}
