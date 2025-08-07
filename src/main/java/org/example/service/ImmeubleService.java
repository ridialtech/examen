package org.example.service;

import org.example.model.Immeuble;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ImmeubleService {
    List<Immeuble> findAll();
    Page<Immeuble> findAll(Pageable pageable);

    Immeuble findById(Long id);
    Immeuble save(Immeuble immeuble);
    void delete(Long id);
}
