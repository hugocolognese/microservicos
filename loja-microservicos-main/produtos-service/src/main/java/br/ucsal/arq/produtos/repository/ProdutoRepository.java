package br.ucsal.arq.produtos.repository;

import br.ucsal.arq.produtos.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {}
