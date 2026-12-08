
package com.cja.biblioteca.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.cja.biblioteca.model.Emprestimo;
import com.cja.biblioteca.service.EmprestimoService;
import com.cja.biblioteca.service.LivroService;
import com.cja.biblioteca.service.UsuarioService;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;
    private final LivroService livroService;
    private final UsuarioService usuarioService;

    public EmprestimoController(
            EmprestimoService emprestimoService,
            LivroService livroService,
            UsuarioService usuarioService) {

        this.emprestimoService = emprestimoService;
        this.livroService = livroService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarTodos());
        return "emprestimos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("emprestimo", new Emprestimo());
        model.addAttribute("livros", livroService.listarTodos());
        model.addAttribute("usuarios", usuarioService.listarTodos());

        return "emprestimos/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@ModelAttribute Emprestimo emprestimo) {
        emprestimoService.salvar(emprestimo);
        return "redirect:/emprestimos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {

        model.addAttribute("emprestimo", emprestimoService.buscarPorId(id));
        model.addAttribute("livros", livroService.listarTodos());
        model.addAttribute("usuarios", usuarioService.listarTodos());

        return "emprestimos/formulario";
    }

    @PostMapping("/devolver/{id}")
    public String devolver(@PathVariable Long id) {
        
    emprestimoService.registrarDevolucao(id);
    return "redirect:/emprestimos";
}

}
