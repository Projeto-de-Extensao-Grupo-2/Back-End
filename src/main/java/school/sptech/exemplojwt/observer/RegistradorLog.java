package school.sptech.exemplojwt.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.entity.Pedido;

/**
 * Observer que registra no log toda mudança de status de pedido.
 */
@Component
public class RegistradorLog implements PedidoObserver {

    private static final Logger log = LoggerFactory.getLogger(RegistradorLog.class);

    @Override
    public void aoMudarStatus(Pedido pedido, StatusPedido novoStatus) {
        log.info("Pedido #{} da mesa {} mudou para {}",
                pedido.getId(), pedido.getMesa().getNumero(), novoStatus);
    }
}
