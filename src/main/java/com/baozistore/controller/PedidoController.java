package com.baozistore.controller;

import com.baozistore.model.Cliente;
import com.baozistore.model.Pedido;
import com.baozistore.model.Produto;
import com.baozistore.repository.ClienteRepository;
import com.baozistore.repository.PedidoRepository;
import com.baozistore.repository.ProdutoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository repository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;

    public PedidoController(
            PedidoRepository repository,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository) {

        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
    }

    public record PedidoEntrada(
            @NotNull @Positive Long clienteId,
            @NotNull @Positive Long produtoId,
            @NotNull @Positive Integer quantidade) {
    }

    public record PedidoSaida(
            Long id,
            Long clienteId,
            Long produtoId,
            Integer quantidade) {

        public static PedidoSaida de(Pedido pedido) {
            return new PedidoSaida(
                    pedido.getId(),
                    pedido.getCliente().getId(),
                    pedido.getProduto().getId(),
                    pedido.getQuantidade()
            );
        }
    }

    @PostMapping
    @Transactional
    public ResponseEntity<PedidoSaida> cadastrar(
            @Valid @RequestBody PedidoEntrada entrada) {

        Cliente cliente = clienteRepository.findById(entrada.clienteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cliente não encontrado"
                ));

        Produto produto = produtoRepository.findById(entrada.produtoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Produto não encontrado"
                ));

        if (!Boolean.TRUE.equals(produto.getEstoque())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Produto indisponível"
            );
        }

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setProduto(produto);
        pedido.setQuantidade(entrada.quantidade());

        Pedido salvo = repository.save(pedido);

        return ResponseEntity
                .created(URI.create("/pedidos/" + salvo.getId()))
                .body(PedidoSaida.de(salvo));
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<PedidoSaida> listar() {
        return repository.findAll()
                .stream()
                .map(PedidoSaida::de)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public PedidoSaida buscarPorId(@PathVariable Long id) {
        return PedidoSaida.de(encontrarPedido(id));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        Pedido pedido = encontrarPedido(id);
        repository.delete(pedido);

        return ResponseEntity.noContent().build();
    }

    private Pedido encontrarPedido(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido não encontrado"
                ));
    }
}