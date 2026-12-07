package school.sptech.exemplojwt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import school.sptech.exemplojwt.entity.FichaTecnica;

import java.util.List;

public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Long> {

    boolean existsByIngredienteId(Long ingredienteId);

    void deleteByProdutoId(Long produtoId);

    List<FichaTecnica> findAllByOrderByProdutoNomeAscIngredienteNomeAsc();

    @Query("SELECT f FROM FichaTecnica f WHERE f.produto.id = :produtoId")
    List<FichaTecnica> findByProdutoId(@Param("produtoId") Long produtoId);
}