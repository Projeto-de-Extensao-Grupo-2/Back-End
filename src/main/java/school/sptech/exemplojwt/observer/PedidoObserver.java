package school.sptech.exemplojwt.observer;

import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.entity.Pedido;

/**
 * PADRÃO OBSERVER - interface do "inscrito".
 *
 * Qualquer classe que queira ser avisada quando o status de um pedido mudar
 * deve implementar esta interface e ser um @Component.
 *
 * O PedidoService não conhece nenhum observer específico: ele apenas avisa
 * todos os que existirem. Para reagir à mudança de status de uma nova forma
 * (ex.: WhatsApp, painel da cozinha), basta criar uma nova classe.
 */
public interface PedidoObserver {

    void aoMudarStatus(Pedido pedido, StatusPedido novoStatus);
}
