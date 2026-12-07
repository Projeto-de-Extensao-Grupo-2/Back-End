package school.sptech.exemplojwt.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.entity.Pedido;

/**
 * Observer que avisa o garçom responsável quando o pedido fica PRONTO.
 *
 * Aqui o aviso é só um log, mas é este o ponto onde se enviaria a
 * notificação real (SSE, WebSocket, push...) sem mexer no PedidoService.
 */
@Component
public class NotificadorGarcom implements PedidoObserver {

    private static final Logger log = LoggerFactory.getLogger(NotificadorGarcom.class);

    @Override
    public void aoMudarStatus(Pedido pedido, StatusPedido novoStatus) {
        if (novoStatus != StatusPedido.PRONTO || pedido.getGarcom() == null) {
            return;
        }
        log.info("Garçom {}: o pedido #{} da mesa {} está pronto para entrega!",
                pedido.getGarcom().getNome(), pedido.getId(), pedido.getMesa().getNumero());
    }
}
