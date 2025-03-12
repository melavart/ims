package nl.utwente.ps.inventory.assemblers;


import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;

public abstract class BaseModelAssembler<T> implements RepresentationModelAssembler<T, EntityModel<T>> {

}
