package com.reto.pacifico.ms_producto.exception;

public class ProductNotFoundException extends RuntimeException{
    public ProductNotFoundException(Long id){
        super("No existe el producto con id: " + id);
    }
}
