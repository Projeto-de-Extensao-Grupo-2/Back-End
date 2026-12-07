package school.sptech.exemplojwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.entity.ItemPedido;

import java.time.LocalDateTime;
import java.util.List;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {

    List<ItemPedido> findByPedidoId(Long pedidoId);

    void deleteByPedidoId(Long pedidoId);

    boolean existsByProdutoId(Long produtoId);

    @Query("SELECT ip FROM ItemPedido ip WHERE ip.pedido.status = :status AND ip.pedido.criado_em >= :inicio AND ip.pedido.criado_em < :fim")
    List<ItemPedido> findByStatusPedidoAndPeriodo(
            @Param("status") StatusPedido status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}