package ru.coursework.tvchanel.service;

import org.springframework.stereotype.Service;
import ru.coursework.tvchanel.model.Presenter;
import ru.coursework.tvchanel.repository.PresenterRepository;

import java.util.List;
import java.util.Optional;

@Service
public class PresenterService {

    private final PresenterRepository presenterRepository;

    public PresenterService(PresenterRepository presenterRepository) {
        this.presenterRepository = presenterRepository;
    }

    public List<Presenter> findAll() {
        return presenterRepository.findAll();
    }

    public Optional<Presenter> findById(Long id) {
        return presenterRepository.findById(id);
    }

    public Presenter save(Presenter presenter) {
        return presenterRepository.save(presenter);
    }

    public void delete(Long id) {
        presenterRepository.deleteById(id);
    }
}
