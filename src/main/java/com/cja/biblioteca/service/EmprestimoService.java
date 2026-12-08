
package com.cja.biblioteca.service;

import java.util.List;
import java.util.Objects;
import java.time.LocalDate;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cja.biblioteca.model.Emprestimo;
import com.cja.biblioteca.model.Livro;
import com.cja.biblioteca.model.Usuario;
import com.cja.biblioteca.repository.EmprestimoRepository;
import com.cja.biblioteca.repository.LivroRepository;
import com.cja.biblioteca.repository.UsuarioRepository;

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LivroRepository livroRepository,
            UsuarioRepository usuarioRepository) {

        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAll();
    }

    public Emprestimo buscarPorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empréstimo não encontrado!"));
    }

    @Transactional
    public Emprestimo salvar(Emprestimo emprestimo) {

        if (emprestimo.getUsuario() == null || emprestimo.getUsuario().getId() == null) {
            throw new RuntimeException("Selecione um usuário!");
        }

        if (emprestimo.getLivro() == null || emprestimo.getLivro().getId() == null) {
            throw new RuntimeException("Selecione um livro!");
        }

        Usuario usuario = usuarioRepository.findById(emprestimo.getUsuario().getId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        Livro novoLivro = livroRepository.findById(emprestimo.getLivro().getId())
                .orElseThrow(() -> new RuntimeException("Livro não encontrado!"));

        String novoStatus = emprestimo.getStatus();

        if (!"EMPRESTADO".equals(novoStatus) && !"DEVOLVIDO".equals(novoStatus)) {
            throw new RuntimeException("Status inválido!");
        }

        if ("DEVOLVIDO".equals(novoStatus) && emprestimo.getDataDevolucao() == null) {
            throw new RuntimeException("Informe a data da devolução!");
        }

        if ("EMPRESTADO".equals(novoStatus) && emprestimo.getDataDevolucao() != null) {
            throw new RuntimeException("Um empréstimo ativo não pode ter data de devolução!");
        }

        // NOVO EMPRÉSTIMO
        if (emprestimo.getId() == null) {

            if ("EMPRESTADO".equals(novoStatus)) {
                retirarDoEstoque(novoLivro);
            }

            emprestimo.setUsuario(usuario);
            emprestimo.setLivro(novoLivro);

            return emprestimoRepository.save(emprestimo);
        }

        // EDIÇÃO DE EMPRÉSTIMO EXISTENTE
        Emprestimo existente = buscarPorId(emprestimo.getId());

        Livro livroAnterior = existente.getLivro();

        boolean estavaEmprestado = "EMPRESTADO".equals(existente.getStatus());
        boolean continuaraEmprestado = "EMPRESTADO".equals(novoStatus);

        boolean mudouLivro = !Objects.equals(
                livroAnterior.getId(),
                novoLivro.getId()
        );

        // Devolve o exemplar anterior quando necessário.
        if (estavaEmprestado && (!continuaraEmprestado || mudouLivro)) {
            adicionarAoEstoque(livroAnterior);
        }

        // Retira um exemplar quando o empréstimo passa a ficar ativo.
        if (continuaraEmprestado && (!estavaEmprestado || mudouLivro)) {
            retirarDoEstoque(novoLivro);
        }

        existente.setUsuario(usuario);
        existente.setLivro(novoLivro);
        existente.setDataEmprestimo(emprestimo.getDataEmprestimo());
        existente.setDataPrevistaDevolucao(emprestimo.getDataPrevistaDevolucao());
        existente.setDataDevolucao(emprestimo.getDataDevolucao());
        existente.setStatus(novoStatus);

        return emprestimoRepository.save(existente);
    }

    private void retirarDoEstoque(Livro livro) {

        if (livro.getQuantidade() == null || livro.getQuantidade() <= 0) {
            throw new RuntimeException(
                    "Não existem exemplares disponíveis desse livro!"
            );
        }

        livro.setQuantidade(livro.getQuantidade() - 1);
        livroRepository.save(livro);
    }

    private void adicionarAoEstoque(Livro livro) {

        if (livro.getQuantidade() == null) {
            livro.setQuantidade(0);
        }

        livro.setQuantidade(livro.getQuantidade() + 1);
        livroRepository.save(livro);
    }

    @Transactional
    public void registrarDevolucao(Long id) {

        Emprestimo emprestimo = buscarPorId(id);

        if (!"EMPRESTADO".equals(emprestimo.getStatus())) {
        throw new RuntimeException("Este empréstimo já foi devolvido!");
    }

    emprestimo.setDataDevolucao(LocalDate.now());
    emprestimo.setStatus("DEVOLVIDO");

    adicionarAoEstoque(emprestimo.getLivro());

    emprestimoRepository.save(emprestimo);
}


    @Transactional
    public void excluir(Long id) {

        Emprestimo emprestimo = buscarPorId(id);

        if ("EMPRESTADO".equals(emprestimo.getStatus())) {
            adicionarAoEstoque(emprestimo.getLivro());
        }

        emprestimoRepository.delete(emprestimo);
    }
}