
package com.cja.biblioteca.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cja.biblioteca.model.Emprestimo;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

}
