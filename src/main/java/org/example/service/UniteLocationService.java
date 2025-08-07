package org.example.service;

import org.example.model.UniteLocation;

import java.util.List;

public interface UniteLocationService {
    List<UniteLocation> findAll();
    UniteLocation findById(Long id);
    UniteLocation save(UniteLocation unite);
    void delete(Long id);
}
