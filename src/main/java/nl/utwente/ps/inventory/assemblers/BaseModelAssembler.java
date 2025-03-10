package nl.utwente.ps.inventory.assemblers;


import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.hibernate.boot.jaxb.hbm.internal.RepresentationModeConverter;

public abstract class BaseModelAssembler<T> implements RepresentationModelAssembler<T, EntityModel<T>> {

}
