package school.sptech.exemplojwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.exemplojwt.dto.StatusPedido;
import school.sptech.exemplojwt.entity.Pedido;

import java.time.LocalDateTime;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    boolean existsByMesaId(Long mesaId);

    @Query("SELECT p FROM Pedido p WHERE p.status = :status AND p.criado_em >= :inicio AND p.criado_em < :fim")
    List<Pedido> findByStatusAndPeriodo(
            @Param("status") StatusPedido status,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);

    @Query("SELECT p FROM Pedido p WHERE p.criado_em >= :inicio AND p.criado_em < :fim")
    List<Pedido> findByPeriodo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}