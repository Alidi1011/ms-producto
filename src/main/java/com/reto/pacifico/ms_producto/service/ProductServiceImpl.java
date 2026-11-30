package com.reto.pacifico.ms_producto.service;

import com.reto.pacifico.ms_producto.exception.ProductNotFoundException;
import com.reto.pacifico.ms_producto.model.Product;
import com.reto.pacifico.ms_producto.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository repository;

    public Flux<Product> listarActivos() {
        return repository.findByActivoTrue()
                .onErrorResume(ex -> {
                    System.out.println("Error listando: " + ex.getMessage());
                    return Flux.empty();
                });
    }

    public Mono<Product> buscarPorId(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .onErrorMap(DataAccessException.class, ex ->
                        new RuntimeException("Error al consultar la base de datos", ex));
    }

    public Mono<Product> crear(Product p) {
        return repository.save(p)
                .onErrorResume(DataAccessException.class, ex -> {
                    System.out.println("Fallo por conexión, reintento una vez");
                    return repository.save(p);
                });
    }

    public Mono<Product> actualizar(Long id, Product p) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .map(existente -> new Product(id, p.nombre(), p.descripcion(), p.precio(), p.stock(), existente.activo()))
                .flatMap(repository::save)
                .onErrorMap(DataAccessException.class, ex ->
                        new RuntimeException("No se pudo actualizar el producto", ex));
    }

    public Mono<Void> eliminar(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(prod -> repository.deleteById(id));
    }
}
