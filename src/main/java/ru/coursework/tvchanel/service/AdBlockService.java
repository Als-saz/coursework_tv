package ru.coursework.tvchanel.service;

import org.springframework.stereotype.Service;
import ru.coursework.tvchanel.model.AdBlock;
import ru.coursework.tvchanel.repository.AdBlockRepository;

import java.util.List;
import java.util.Optional;

@Service
public class AdBlockService {

    private final AdBlockRepository adBlockRepository;

    public AdBlockService(AdBlockRepository adBlockRepository) {
        this.adBlockRepository = adBlockRepository;
    }

    public List<AdBlock> findByBroadcast(Long broadcastId) {
        return adBlockRepository.findByBroadcastId(broadcastId);
    }

    public List<AdBlock> findAll() {
        return adBlockRepository.findAll();
    }

    public Optional<AdBlock> findById(Long id) {
        return adBlockRepository.findById(id);
    }

    public AdBlock save(AdBlock adBlock) {
        return adBlockRepository.save(adBlock);
    }

    public List<AdBlock> saveAll(List<AdBlock> adBlocks) {
        return adBlockRepository.saveAll(adBlocks);
    }

    public void delete(Long id) {
        adBlockRepository.deleteById(id);
    }
}
