package com.minimarket.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api")
@Tag(name = "Inicio", description = "Punto de entrada navegable de la API")
public class ApiController {

    @GetMapping
    @Operation(summary = "Descubrir recursos HATEOAS")
    public RepresentationModel<?> inicio() {
        RepresentationModel<?> modelo = new RepresentationModel<>();
        modelo.add(linkTo(methodOn(ApiController.class).inicio()).withSelfRel());
        modelo.add(linkTo(methodOn(ProductoController.class).listar(null, null, true)).withRel("productos"));
        modelo.add(linkTo(methodOn(CategoriaController.class).listar()).withRel("categorias"));
        modelo.add(linkTo(methodOn(OrdenCompraController.class).listar()).withRel("ordenes-compra"));
        return modelo;
    }
}
