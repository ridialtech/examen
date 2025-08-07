package org.example.service;

import org.example.model.Immeuble;

import java.util.List;

public interface ImmeubleService {
    List<Immeuble> findAll();
    Immeuble findById(Long id);
    Immeuble save(Immeuble immeuble);
    void delete(Long id);
}
