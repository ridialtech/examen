package org.example.service.impl;

import org.example.model.Immeuble;
import org.example.repository.ImmeubleRepository;
import org.example.service.ImmeubleService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ImmeubleServiceImpl implements ImmeubleService {
    private final ImmeubleRepository repository;

    public ImmeubleServiceImpl(ImmeubleRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Immeuble> findAll() {
        return repository.findAll();
    }

    @Override
    public Page<Immeuble> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override

    public Immeuble findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Immeuble save(Immeuble immeuble) {
        return repository.save(immeuble);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
