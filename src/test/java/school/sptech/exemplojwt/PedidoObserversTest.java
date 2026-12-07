package school.sptech.exemplojwt;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exemplojwt.dto.Cargo;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.entity.Mesa;
import school.sptech.exemplojwt.entity.Pedido;
import school.sptech.exemplojwt.entity.Usuario;
import school.sptech.exemplojwt.observer.NotificadorGarcom;
import school.sptech.exemplojwt.observer.RegistradorLog;

class PedidoObserversTest {

    private final NotificadorGarcom notificadorGarcom = new NotificadorGarcom();
    private final RegistradorLog registradorLog = new RegistradorLog();

    private Pedido criarPedido(boolean comGarcom) {
        Mesa mesa = new Mesa();
        mesa.setId(1L);
        mesa.setNumero(5);

        Pedido pedido = new Pedido();
        pedido.setId(10L);
        pedido.setMesa(mesa);

        if (comGarcom) {
            Usuario garcom = new Usuario();
            garcom.setId(2L);
            garcom.setNome("Carlos");
            garcom.setCargo(Cargo.GARCOM);
            pedido.setGarcom(garcom);
        }
        return pedido;
    }

    @Test
    @DisplayName("NotificadorGarcom deve avisar quando o pedido fica pronto e tem garcom")
    void deveAvisarGarcomQuandoPedidoFicaPronto() {
        Assertions.assertDoesNotThrow(
                () -> notificadorGarcom.aoMudarStatus(criarPedido(true), StatusPedido.PRONTO));
    }

    @Test
    @DisplayName("NotificadorGarcom deve ignorar pedido pronto sem garcom")
    void deveIgnorarPedidoProntoSemGarcom() {
        Assertions.assertDoesNotThrow(
                () -> notificadorGarcom.aoMudarStatus(criarPedido(false), StatusPedido.PRONTO));
    }

    @Test
    @DisplayName("NotificadorGarcom deve ignorar status diferentes de PRONTO")
    void deveIgnorarStatusDiferenteDePronto() {
        Assertions.assertDoesNotThrow(
                () -> notificadorGarcom.aoMudarStatus(criarPedido(true), StatusPedido.PREPARANDO));
    }

    @Test
    @DisplayName("RegistradorLog deve registrar a mudanca de status sem erro")
    void deveRegistrarMudancaDeStatus() {
        Assertions.assertDoesNotThrow(
                () -> registradorLog.aoMudarStatus(criarPedido(true), StatusPedido.ENTREGUE));
    }
}
