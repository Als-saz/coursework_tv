package ru.coursework.tvchanel.service;

import org.springframework.stereotype.Service;
import ru.coursework.tvchanel.model.Channel;
import ru.coursework.tvchanel.repository.ChannelRepository;

import java.util.List;
import java.util.Optional;

@Service
public class ChannelService {

    private final ChannelRepository channelRepository;

    public ChannelService(ChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
    }

    public List<Channel> findAll() {
        return channelRepository.findAll();
    }

    public Optional<Channel> findById(Long id) {
        return channelRepository.findById(id);
    }

    public Channel save(Channel channel) {
        return channelRepository.save(channel);
    }

    public void delete(Long id) {
        channelRepository.deleteById(id);
    }
}
