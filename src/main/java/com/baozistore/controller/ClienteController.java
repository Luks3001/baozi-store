package com.baozistore.controller;

import com.baozistore.model.Cliente;
import com.baozistore.repository.ClienteRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.baozistore.repository.PedidoRepository;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository repository;
    private final PedidoRepository pedidoRepository;

    public ClienteController(
            ClienteRepository repository,
            PedidoRepository pedidoRepository) {

        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
    }

    @PostMapping
    public ResponseEntity<Cliente> cadastrar(
            @Valid @RequestBody Cliente cliente) {

        Cliente salvo = repository.save(cliente);

        return ResponseEntity
                .created(URI.create("/clientes/" + salvo.getId()))
                .body(salvo);
    }

    @GetMapping
    public List<Cliente> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Cliente buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente não encontrado"
                ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Cliente cliente = buscarPorId(id);

        if (pedidoRepository.existsByClienteId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Exclua os pedidos deste cliente antes de excluí-lo"
            );
        }

        repository.delete(cliente);

        return ResponseEntity.noContent().build();
    }
}